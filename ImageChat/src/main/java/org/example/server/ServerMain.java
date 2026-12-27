
package org.example.server;

public class ServerMain {

    public static void main(String[] args) {

        ChatServer server = new ChatServer(8887);

        Runtime.getRuntime().addShutdownHook(
                new Thread(() -> {

                    try {
                        server.stop(1000);

                        System.out.println(
                                "Сервер остановлен"
                        );

                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                })
        );

        server.start();
    }
}
