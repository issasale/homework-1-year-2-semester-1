
package org.example.client;

import org.example.model.ChatMessage;
import org.example.model.MessageType;
import org.example.protocol.MessageCodec;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.drafts.Draft_6455;
import org.java_websocket.handshake.ServerHandshake;
import org.java_websocket.protocols.Protocol;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class ChatClient extends WebSocketClient {

    private final String username;
    private final ConnectionListener listener;

    public ChatClient(
            URI serverUri,
            String username,
            ConnectionListener listener
    ) {
        super(
                serverUri,
                new Draft_6455(
                        List.of(),
                        List.of(new Protocol("")),
                        MessageCodec.MAX_MESSAGE_SIZE
                ),
                null,
                5000
        );

        if (username == null
                || username.isBlank()
                || username.length() > 50) {

            throw new IllegalArgumentException(
                    "Некорректное имя пользователя"
            );
        }

        this.username = username.strip();
        this.listener = Objects.requireNonNull(listener);

        setConnectionLostTimeout(30);
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        listener.onConnected();
    }

    @Override
    public void onMessage(String json) {

        try {
            ChatMessage message = MessageCodec.decode(json);

            if (message.type() == MessageType.ERROR) {
                listener.onError(message.text());
                return;
            }

            listener.onMessage(message);

        } catch (RuntimeException e) {

            listener.onError(
                    "Получено некорректное сообщение"
            );
        }
    }

    @Override
    public void onClose(
            int code,
            String reason,
            boolean remote
    ) {
        listener.onDisconnected(
                "Соединение закрыто"
        );
    }

    @Override
    public void onError(Exception exception) {

        System.err.println(
                "Ошибка клиента: " + exception.getMessage()
        );

        listener.onError(
                "Ошибка соединения с сервером"
        );
    }

    public void sendText(String text) {

        ensureConnected();

        ChatMessage message = new ChatMessage(
                MessageType.TEXT,
                username,
                Instant.now().toString(),
                text,
                null,
                null
        );

        send(MessageCodec.encode(message));
    }

    public void sendImage(
            String fileName,
            String imageData
    ) {

        ensureConnected();

        ChatMessage message = new ChatMessage(
                MessageType.IMAGE,
                username,
                Instant.now().toString(),
                null,
                fileName,
                imageData
        );

        send(MessageCodec.encode(message));
    }

    private void ensureConnected() {

        if (!isOpen()) {

            throw new IllegalStateException(
                    "Нет соединения с сервером"
            );
        }
    }

    public String getUsername() {
        return username;
    }
}
