package client;

import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame {

    private GameClient client;
    private JTextField nameField;
    private JTextField tokenField;
    private JTextField gameIdField;
    private JLabel statusLabel;
    private JTextArea informationArea;
    private BoardPanel boardPanel;
    private JButton connectButton;
    private JButton spectateButton;
    private JButton leaderboardButton;
    private JButton reconnectButton;

    public GameWindow() {
        client = new GameClient();

        setTitle("Multiplayer Tic-Tac-Toe");
        setSize(600, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createInterface();
    }

    private void createInterface() {
        setLayout(new BorderLayout(10, 10));

        JPanel connectionPanel = new JPanel(new GridLayout(3, 2, 5, 5));

        nameField = new JTextField();
        tokenField = new JTextField();
        gameIdField = new JTextField();

        connectionPanel.add(new JLabel("Player name:"));
        connectionPanel.add(nameField);

        connectionPanel.add(new JLabel("Reconnect token:"));
        connectionPanel.add(tokenField);

        connectionPanel.add(new JLabel("Game ID:"));
        connectionPanel.add(gameIdField);

        add(connectionPanel, BorderLayout.NORTH);

        boardPanel = new BoardPanel(client);
        add(boardPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());

        statusLabel = new JLabel("Not connected");
        bottomPanel.add(statusLabel, BorderLayout.NORTH);

        informationArea = new JTextArea(8, 30);
        informationArea.setEditable(false);
        informationArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        bottomPanel.add(new JScrollPane(informationArea),
                BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 5, 5));

        connectButton = new JButton("Connect");
        reconnectButton = new JButton("Reconnect");
        spectateButton = new JButton("Spectate");
        leaderboardButton = new JButton("Leaderboard");

        connectButton.addActionListener(e -> connect());
        reconnectButton.addActionListener(e -> reconnect());
        spectateButton.addActionListener(e -> spectate());
        leaderboardButton.addActionListener(e -> leaderboard());

        buttonPanel.add(connectButton);
        buttonPanel.add(reconnectButton);
        buttonPanel.add(spectateButton);
        buttonPanel.add(leaderboardButton);

        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void connect() {
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            statusLabel.setText("Enter your name");
            return;
        }

        try {
            client.connect("localhost", 5000, this::handleMessage);
            client.sendMessage("JOIN|" + name);

            statusLabel.setText("Connecting...");
            connectButton.setEnabled(false);

        } catch (Exception e) {
            statusLabel.setText("Connection failed");
        }
    }

    private void reconnect() {
        String token = tokenField.getText().trim();

        if (token.isEmpty()) {
            statusLabel.setText("Enter reconnect token");
            return;
        }

        try {
            client.connect("localhost", 5000, this::handleMessage);
            client.sendMessage("RECONNECT|" + token);

            statusLabel.setText("Reconnecting...");
            reconnectButton.setEnabled(false);

        } catch (Exception e) {
            statusLabel.setText("Reconnect failed");
        }
    }

    private void spectate() {
        String gameId = gameIdField.getText().trim();

        if (!client.isConnected()) {
            statusLabel.setText("Connect first");
            return;
        }

        if (gameId.isEmpty()) {
            client.sendMessage("GAMES");
        } else {
            boardPanel.setActive(false);
            client.sendMessage("SPECTATE|" + gameId);
        }
    }

    private void leaderboard() {
        try {
            if (!client.isConnected()) {
                client.connect("localhost", 5000, this::handleMessage);
            }
            client.sendMessage("LEADERBOARD");
        } catch (Exception e) {
            statusLabel.setText("Connection failed");
        }
    }

    private String formatLeaderboard(String data) {
        if (data.isEmpty()) {
            return "No players yet";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-3s %-15s %3s %3s %3s\n",
                "#", "Name", "W", "L", "D"));

        int rank = 1;

        for (String entry : data.split(";")) {
            if (entry.isEmpty()) {
                continue;
            }

            String[] f = entry.split(":");

            if (f.length < 4) {
                continue;
            }

            sb.append(String.format("%-3d %-15s %3s %3s %3s\n",
                    rank++, f[0], f[1], f[2], f[3]));
        }

        return sb.toString();
    }

    private void handleMessage(String message) {
        SwingUtilities.invokeLater(() -> processMessage(message));
    }

    private void processMessage(String message) {
        String[] parts = message.split("\\|", -1);

        switch (parts[0]) {
            case "WELCOME":
                if (parts.length > 1) {
                    tokenField.setText(parts[1]);
                    statusLabel.setText("Connected. Waiting for player...");
                }
                break;

            case "RECONNECTED":
                statusLabel.setText("Reconnected successfully");
                reconnectButton.setEnabled(true);
                break;

            case "WAITING":
                statusLabel.setText("Waiting for another player...");
                break;

            case "GAME_STARTED":
                statusLabel.setText(
                        "Game started. Your symbol: " + parts[2]
                );
                boardPanel.clearBoard();
                boardPanel.setActive(true);
                break;

            case "BOARD":
                boardPanel.updateBoard(message.substring(6));
                break;

            case "TURN":
                if (parts.length > 1) {
                    statusLabel.setText("Current turn: " + parts[1]);
                }
                break;

            case "GAME_OVER":
                boardPanel.setActive(false);
                informationArea.append(message + "\n");
                statusLabel.setText("Game finished");
                break;

            case "SPECTATING":
                statusLabel.setText("Spectator mode");
                boardPanel.setActive(false);
                break;

            case "LEADERBOARD":
                informationArea.setText(
                        formatLeaderboard(parts.length > 1 ? parts[1] : "")
                );
                break;

            case "GAME_LIST":
                informationArea.setText(parts.length > 1 ? parts[1] : "");
                break;

            case "PLAYER_LEFT":
                statusLabel.setText("A player disconnected");
                break;

            case "ERROR":
                statusLabel.setText(message);
                connectButton.setEnabled(true);
                break;

            case "CONNECTION_LOST":
                statusLabel.setText("Connection lost");
                boardPanel.setActive(false);
                connectButton.setEnabled(true);
                reconnectButton.setEnabled(true);
                break;

            default:
                informationArea.append(message + "\n");
        }
    }
}