
package org.example.client;

import org.example.ui.ChatController;
import org.example.ui.ChatFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class ClientMain {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );

            } catch (Exception e) {

                System.err.println(
                        "Не удалось изменить внешний вид"
                );
            }

            ChatFrame frame = new ChatFrame();

            new ChatController(frame);

            frame.setVisible(true);
        });
    }
}
