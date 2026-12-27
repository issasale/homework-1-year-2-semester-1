
package org.example.server;

import org.example.model.ChatMessage;
import org.example.model.MessageType;
import org.example.protocol.MessageCodec;
import org.example.util.ImageUtils;

import org.java_websocket.WebSocket;
import org.java_websocket.drafts.Draft_6455;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.util.List;

public class ChatServer extends WebSocketServer {

    public ChatServer(int port) {
        super(
                new InetSocketAddress("127.0.0.1", port),
                List.of(new Draft_6455(
                        List.of(),
                        List.of(new org.java_websocket.protocols.Protocol("")),
                        MessageCodec.MAX_MESSAGE_SIZE
                ))
        );

        setConnectionLostTimeout(30);
    }

    @Override
    public void onOpen(
            WebSocket connection,
            ClientHandshake handshake
    ) {
        System.out.println(
                "Клиент подключён: "
                        + connection.getRemoteSocketAddress()
        );
    }

    @Override
    public void onMessage(
            WebSocket connection,
            String json
    ) {
        try {
            ChatMessage message = MessageCodec.decode(json);

            if (message.type() == MessageType.ERROR) {
                sendError(connection,
                        "Недопустимый тип сообщения");
                return;
            }

            if (message.type() == MessageType.IMAGE) {
                ImageUtils.decodeImage(message.imageData());
            }

            ChatMessage outgoing = new ChatMessage(
                    message.type(),
                    message.sender().strip(),
                    Instant.now().toString(),
                    message.text(),
                    message.fileName(),
                    message.imageData()
            );

            String response = MessageCodec.encode(outgoing);

            broadcast(response);

            System.out.println(
                    "Сообщение: " + message.type()
                            + ", автор: " + message.sender()
            );

        } catch (Exception e) {
            sendError(connection,
                    "Некорректное сообщение или изображение");

            System.err.println(
                    "Ошибка обработки: " + e.getMessage()
            );
        }
    }

    @Override
    public void onMessage(
            WebSocket connection,
            ByteBuffer message
    ) {
        sendError(connection,
                "Бинарные сообщения не поддерживаются");
    }

    private void sendError(
            WebSocket connection,
            String text
    ) {
        if (connection == null || !connection.isOpen()) {
            return;
        }

        ChatMessage error = new ChatMessage(
                MessageType.ERROR,
                "Server",
                Instant.now().toString(),
                text,
                null,
                null
        );

        connection.send(MessageCodec.encode(error));
    }

    @Override
    public void onClose(
            WebSocket connection,
            int code,
            String reason,
            boolean remote
    ) {
        System.out.println(
                "Клиент отключён: "
                        + connection.getRemoteSocketAddress()
        );
    }

    @Override
    public void onError(
            WebSocket connection,
            Exception exception
    ) {
        System.err.println(
                "Ошибка сервера: "
                        + exception.getMessage()
        );
    }

    @Override
    public void onStart() {
        System.out.println(
                "Сервер запущен на порту " + getPort()
        );

        System.out.println(
                "Адрес: ws://localhost:" + getPort()
        );
    }
}
