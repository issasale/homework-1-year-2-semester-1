
package org.example.ui;

import org.example.client.ChatClient;
import org.example.client.ConnectionListener;
import org.example.model.ChatMessage;
import org.example.model.MessageType;
import org.example.util.ImageUtils;

import javax.swing.SwingUtilities;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.nio.file.Path;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.RejectedExecutionException;

public class ChatController {

    private final ChatFrame frame;

    private final ExecutorService executor =
            new ThreadPoolExecutor(
                    1,
                    1,
                    0L,
                    TimeUnit.MILLISECONDS,
                    new ArrayBlockingQueue<>(32)
            );

    private ChatClient client;

    private boolean connected = false;
    private boolean sending = false;
    private boolean closed = false;

    private long connectionId = 0;

    public ChatController(ChatFrame frame) {

        this.frame = frame;

        frame.bindActions(
                this::connect,
                this::disconnect,
                this::sendText,
                this::sendImage,
                this::close
        );
    }

    private void connect() {

        if (closed || client != null) {
            return;
        }

        String username = frame.getUsername();
        String address = frame.getServerAddress();

        if (username.isBlank()) {

            frame.showError(
                    "Введите имя пользователя"
            );

            return;
        }

        if (username.length() > 50) {

            frame.showError(
                    "Имя слишком длинное"
            );

            return;
        }

        if (address.isBlank()) {

            frame.showError(
                    "Введите адрес сервера"
            );

            return;
        }

        try {

            URI uri = URI.create(address);

            if (!"ws".equalsIgnoreCase(uri.getScheme())
                    && !"wss".equalsIgnoreCase(uri.getScheme())) {

                throw new IllegalArgumentException(
                        "Используйте ws:// или wss://"
                );
            }

            if (uri.getHost() == null) {

                throw new IllegalArgumentException(
                        "Некорректный адрес сервера"
                );
            }

            long id = ++connectionId;

            ConnectionListener listener =
                    createListener(id);

            client = new ChatClient(
                    uri,
                    username,
                    listener
            );

            frame.setConnecting();

            client.connect();

        } catch (Exception e) {

            disconnect();

            frame.showError(
                    "Ошибка подключения: " + e.getMessage()
            );
        }
    }

    private ConnectionListener createListener(long id) {

        return new ConnectionListener() {

            @Override
            public void onConnected() {

                SwingUtilities.invokeLater(() -> {

                    if (!isCurrent(id)) {
                        return;
                    }

                    connected = true;

                    frame.setConnected(true);
                });
            }

            @Override
            public void onDisconnected(String reason) {

                SwingUtilities.invokeLater(() -> {

                    if (!isCurrent(id)) {
                        return;
                    }

                    connected = false;
                    sending = false;
                    client = null;

                    frame.setConnected(false);

                    frame.setStatus(
                            reason,
                            Color.RED
                    );
                });
            }

            @Override
            public void onMessage(ChatMessage message) {

                receiveMessage(message, id);
            }

            @Override
            public void onError(String message) {

                SwingUtilities.invokeLater(() -> {

                    if (!isCurrent(id)) {
                        return;
                    }

                    if (client != null && !client.isOpen()) {
                        disconnect();
                    }

                    frame.showError(message);
                });
            }
        };
    }

    private boolean isCurrent(long id) {

        return !closed && connectionId == id;
    }

    private void receiveMessage(
            ChatMessage message,
            long id
    ) {

        try {

            executor.execute(() -> {

                try {

                    if (message.type() == MessageType.TEXT) {

                        SwingUtilities.invokeLater(() -> {

                            if (isCurrent(id)) {

                                frame.addTextMessage(message);
                            }
                        });

                    } else if (
                            message.type() == MessageType.IMAGE
                    ) {

                        BufferedImage image =
                                ImageUtils.decodeImage(
                                        message.imageData()
                                );

                        BufferedImage thumbnail =
                                ImageUtils.createThumbnail(image);

                        SwingUtilities.invokeLater(() -> {

                            if (isCurrent(id)) {

                                frame.addImageMessage(
                                        message,
                                        thumbnail
                                );
                            }
                        });
                    }

                } catch (Exception e) {

                    SwingUtilities.invokeLater(() -> {

                        if (isCurrent(id)) {

                            frame.showError(
                                    "Ошибка обработки сообщения: "
                                            + e.getMessage()
                            );
                        }
                    });
                }
            });

        } catch (RejectedExecutionException e) {

            SwingUtilities.invokeLater(() -> {

                if (isCurrent(id)) {

                    frame.setStatus(
                            "Очередь сообщений переполнена",
                            Color.RED
                    );
                }
            });
        }
    }

    private void sendText() {

        if (!connected || client == null || sending) {
            return;
        }

        String text = frame.getMessageText();

        if (text.isBlank()) {

            frame.showError(
                    "Нельзя отправить пустое сообщение"
            );

            return;
        }

        if (text.length() > 4000) {

            frame.showError(
                    "Сообщение слишком длинное"
            );

            return;
        }

        ChatClient currentClient = client;

        runSendTask(
                () -> currentClient.sendText(text),
                true
        );
    }

    private void sendImage() {

        if (!connected || client == null || sending) {
            return;
        }

        Path path = frame.chooseImage();

        if (path == null) {
            return;
        }

        if (!connected || client == null || sending) {
            return;
        }

        ChatClient currentClient = client;

        runSendTask(() -> {

            String imageData =
                    ImageUtils.encodeFile(path);

            currentClient.sendImage(
                    path.getFileName().toString(),
                    imageData
            );

        }, false);
    }

    private void runSendTask(
            SendTask task,
            boolean clearText
    ) {

        sending = true;

        frame.setSending(true);

        long id = connectionId;

        try {

            executor.execute(() -> {

                try {

                    task.run();

                    SwingUtilities.invokeLater(() -> {

                        if (isCurrent(id)
                                && connected
                                && clearText) {

                            frame.clearMessage();
                        }
                    });

                } catch (Exception e) {

                    SwingUtilities.invokeLater(() -> {

                        if (isCurrent(id)) {

                            frame.showError(
                                    "Ошибка отправки: "
                                            + e.getMessage()
                            );
                        }
                    });

                } finally {

                    SwingUtilities.invokeLater(() -> {

                        if (!isCurrent(id)) {
                            return;
                        }

                        sending = false;

                        if (connected) {

                            frame.setSending(false);
                        }
                    });
                }
            });

        } catch (RejectedExecutionException e) {

            sending = false;

            if (connected) {

                frame.setSending(false);
            }

            frame.showError(
                    "Очередь задач переполнена"
            );
        }
    }

    private void disconnect() {

        connectionId++;

        ChatClient oldClient = client;

        client = null;
        connected = false;
        sending = false;

        frame.setConnected(false);

        if (oldClient != null) {

            Thread closeThread = new Thread(
                    oldClient::close,
                    "websocket-close"
            );

            closeThread.start();
        }
    }

    private void close() {

        if (closed) {
            return;
        }

        closed = true;

        disconnect();

        executor.shutdownNow();

        frame.dispose();
    }

    @FunctionalInterface
    private interface SendTask {

        void run() throws Exception;
    }
}
