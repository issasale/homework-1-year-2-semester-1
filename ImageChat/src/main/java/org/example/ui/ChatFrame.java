
package org.example.ui;

import org.example.model.ChatMessage;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.nio.file.Path;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class ChatFrame extends JFrame {

    private final JTextField usernameField =
            new JTextField(12);

    private final JTextField serverField =
            new JTextField("ws://127.0.0.1:8887", 22);

    private final JButton connectButton =
            new JButton("Подключиться");

    private final JButton disconnectButton =
            new JButton("Отключиться");

    private final JLabel statusLabel =
            new JLabel("Не подключено");

    private final JPanel historyPanel =
            new JPanel();

    private final JScrollPane scrollPane =
            new JScrollPane(historyPanel);

    private final JTextField messageField =
            new JTextField();

    private final JButton sendButton =
            new JButton("Отправить");

    private final JButton imageButton =
            new JButton("Выбрать изображение");

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss")
                    .withZone(ZoneId.systemDefault());

    public ChatFrame() {

        super("ImageChat");

        setSize(800, 650);
        setMinimumSize(new Dimension(600, 450));
        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                WindowConstants.DO_NOTHING_ON_CLOSE
        );

        setLayout(new BorderLayout(10, 10));

        add(createConnectionPanel(), BorderLayout.NORTH);
        add(createHistoryPanel(), BorderLayout.CENTER);
        add(createInputPanel(), BorderLayout.SOUTH);

        setConnected(false);
    }

    private JPanel createConnectionPanel() {

        JPanel panel = new JPanel(new BorderLayout(5, 5));

        panel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 0, 10)
        );

        JPanel fields = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        fields.add(new JLabel("Имя:"));
        fields.add(usernameField);

        fields.add(new JLabel("Сервер:"));
        fields.add(serverField);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        buttons.add(connectButton);
        buttons.add(disconnectButton);
        buttons.add(statusLabel);

        panel.add(fields, BorderLayout.NORTH);
        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    private JScrollPane createHistoryPanel() {

        historyPanel.setLayout(
                new BoxLayout(historyPanel, BoxLayout.Y_AXIS)
        );

        historyPanel.setBackground(Color.WHITE);

        historyPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        scrollPane.setBorder(
                BorderFactory.createTitledBorder("История чата")
        );

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        return scrollPane;
    }

    private JPanel createInputPanel() {

        JPanel panel = new JPanel(new BorderLayout(5, 5));

        panel.setBorder(
                BorderFactory.createEmptyBorder(0, 10, 10, 10)
        );

        JPanel textPanel = new JPanel(
                new BorderLayout(5, 5)
        );

        textPanel.add(messageField, BorderLayout.CENTER);
        textPanel.add(sendButton, BorderLayout.EAST);

        panel.add(textPanel, BorderLayout.NORTH);
        panel.add(imageButton, BorderLayout.SOUTH);

        return panel;
    }

    public String getUsername() {
        return usernameField.getText().strip();
    }

    public String getServerAddress() {
        return serverField.getText().strip();
    }

    public String getMessageText() {
        return messageField.getText().strip();
    }

    public void clearMessage() {
        messageField.setText("");
    }

    public void setStatus(String status, Color color) {

        statusLabel.setText(status);
        statusLabel.setForeground(color);
    }

    public void setConnected(boolean connected) {

        connectButton.setEnabled(!connected);
        disconnectButton.setEnabled(connected);

        usernameField.setEnabled(!connected);
        serverField.setEnabled(!connected);

        messageField.setEnabled(connected);
        sendButton.setEnabled(connected);
        imageButton.setEnabled(connected);

        if (connected) {

            setStatus(
                    "Подключено",
                    new Color(0, 128, 0)
            );

        } else {

            setStatus(
                    "Не подключено",
                    Color.RED
            );
        }
    }

    public void setConnecting() {

        connectButton.setEnabled(false);
        disconnectButton.setEnabled(false);

        usernameField.setEnabled(false);
        serverField.setEnabled(false);

        messageField.setEnabled(false);
        sendButton.setEnabled(false);
        imageButton.setEnabled(false);

        setStatus(
                "Подключение...",
                Color.ORANGE.darker()
        );
    }

    public void setSending(boolean sending) {

        sendButton.setEnabled(!sending);
        imageButton.setEnabled(!sending);
        messageField.setEnabled(!sending);
    }

    public Path chooseImage() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle(
                "Выберите изображение"
        );

        chooser.setAcceptAllFileFilterUsed(false);

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "Изображения PNG и JPEG",
                        "png", "jpg", "jpeg"
                )
        );

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            return chooser.getSelectedFile().toPath();
        }

        return null;
    }

    public void addTextMessage(ChatMessage message) {

        JPanel messagePanel = createMessagePanel(message);

        JTextArea textArea = new JTextArea(message.text());

        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setColumns(35);
        textArea.setOpaque(false);

        textArea.setFont(
                new Font("SansSerif", Font.PLAIN, 15)
        );

        messagePanel.add(textArea);

        appendMessage(messagePanel);
    }

    public void addImageMessage(
            ChatMessage message,
            BufferedImage thumbnail
    ) {

        JPanel messagePanel = createMessagePanel(message);

        JLabel imageLabel = new JLabel(
                new ImageIcon(thumbnail)
        );

        imageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel fileLabel = new JLabel();

        fileLabel.putClientProperty("html.disable", true);
        fileLabel.setText(message.fileName());
        fileLabel.setForeground(Color.GRAY);

        messagePanel.add(imageLabel);
        messagePanel.add(Box.createVerticalStrut(5));
        messagePanel.add(fileLabel);

        appendMessage(messagePanel);
    }

    private JPanel createMessagePanel(ChatMessage message) {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.setBackground(
                new Color(240, 244, 248)
        );

        panel.setBorder(
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        );

        String time = TIME_FORMAT.format(
                Instant.parse(message.timestamp())
        );

        JLabel header = new JLabel();

        header.putClientProperty("html.disable", true);

        header.setText(
                message.sender() + "  |  " + time
        );

        header.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        header.setForeground(
                new Color(40, 80, 140)
        );

        panel.add(header);
        panel.add(Box.createVerticalStrut(6));

        return panel;
    }

    private void appendMessage(JPanel panel) {

        Dimension preferred = panel.getPreferredSize();

        panel.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        preferred.height
                )
        );

        historyPanel.add(panel);
        historyPanel.add(Box.createVerticalStrut(8));

        historyPanel.revalidate();
        historyPanel.repaint();

        SwingUtilities.invokeLater(() -> {

            JScrollBar bar =
                    scrollPane.getVerticalScrollBar();

            bar.setValue(bar.getMaximum());
        });
    }

    public void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Ошибка",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public void bindActions(
            Runnable connectAction,
            Runnable disconnectAction,
            Runnable sendAction,
            Runnable imageAction,
            Runnable closeAction
    ) {

        connectButton.addActionListener(
                event -> connectAction.run()
        );

        disconnectButton.addActionListener(
                event -> disconnectAction.run()
        );

        sendButton.addActionListener(
                event -> sendAction.run()
        );

        messageField.addActionListener(
                event -> {
                    if (sendButton.isEnabled()) {
                        sendAction.run();
                    }
                }
        );

        imageButton.addActionListener(
                event -> imageAction.run()
        );

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent event) {

                closeAction.run();
            }
        });
    }
}
