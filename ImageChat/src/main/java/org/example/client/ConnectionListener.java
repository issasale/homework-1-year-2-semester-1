package org.example.client;

import org.example.model.ChatMessage;

public interface ConnectionListener {

    void onConnected();

    void onDisconnected(String reason);

    void onMessage(ChatMessage message);

    void onError(String message);
}