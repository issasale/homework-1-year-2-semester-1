package org.example.model;

public record ChatMessage(
        MessageType type,
        String sender,
        String timestamp,
        String text,
        String fileName,
        String imageData
) {
}