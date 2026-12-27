
package org.example.protocol;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.Strictness;
import org.example.model.ChatMessage;

import java.time.Instant;

public final class MessageCodec {

    public static final int MAX_FILE_SIZE = 2 * 1024 * 1024;

    public static final int MAX_BASE64_SIZE =
            4 * ((MAX_FILE_SIZE + 2) / 3);

    public static final int MAX_MESSAGE_SIZE =
            MAX_BASE64_SIZE + 8192;

    private static final Gson GSON = new GsonBuilder()
            .setStrictness(Strictness.STRICT)
            .create();

    private MessageCodec() {
    }

    public static String encode(ChatMessage message) {
        validate(message);
        return GSON.toJson(message);
    }

    public static ChatMessage decode(String json) {

        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException(
                    "Пустое сообщение");
        }

        if (json.length() > MAX_MESSAGE_SIZE) {
            throw new IllegalArgumentException(
                    "Сообщение слишком большое");
        }

        ChatMessage message;

        try {
            message = GSON.fromJson(json, ChatMessage.class);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(
                    "Некорректный JSON", e);
        }

        validate(message);

        return message;
    }

    public static void validate(ChatMessage message) {

        if (message == null || message.type() == null) {
            throw new IllegalArgumentException(
                    "Неизвестный тип сообщения");
        }

        if (message.sender() == null
                || message.sender().isBlank()
                || message.sender().length() > 50) {

            throw new IllegalArgumentException(
                    "Некорректное имя пользователя");
        }

        try {
            Instant.parse(message.timestamp());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(
                    "Некорректное время сообщения", e);
        }

        switch (message.type()) {

            case TEXT, ERROR -> {
                if (message.text() == null
                        || message.text().isBlank()
                        || message.text().length() > 4000) {

                    throw new IllegalArgumentException(
                            "Некорректный текст сообщения");
                }
            }

            case IMAGE -> {
                if (message.fileName() == null
                        || message.fileName().isBlank()
                        || message.fileName().length() > 255) {

                    throw new IllegalArgumentException(
                            "Некорректное имя файла");
                }

                if (message.imageData() == null
                        || message.imageData().isBlank()
                        || message.imageData().length()
                        > MAX_BASE64_SIZE) {

                    throw new IllegalArgumentException(
                            "Некорректные данные изображения");
                }
            }
        }
    }
}
