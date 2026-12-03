package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class GameServer {

    private int port;
    private ServerSocket serverSocket;
    private boolean running;
    private LobbyManager lobbyManager;
    private Leaderboard leaderboard;
    private List<Player> disconnectedPlayers;

    public GameServer(int port) {
        this.port = port;
        this.leaderboard = new Leaderboard();
        this.lobbyManager = new LobbyManager(leaderboard);
        this.disconnectedPlayers = new ArrayList<>();
    }

    public void start() {
        running = true;

        try {
            serverSocket = new ServerSocket(port);

            System.out.println("Server started on port " + port);

            while (running) {
                Socket socket = serverSocket.accept();

                ClientHandler handler =
                        new ClientHandler(socket, this);

                Thread clientThread = new Thread(handler);
                clientThread.start();
            }

        } catch (IOException e) {
            if (running) {
                System.out.println("Server error: " + e.getMessage());
            }
        }
    }

    public LobbyManager getLobbyManager() {
        return lobbyManager;
    }

    public Leaderboard getLeaderboard() {
        return leaderboard;
    }

    public synchronized void addDisconnectedPlayer(Player player) {
        disconnectedPlayers.remove(player);
        disconnectedPlayers.add(player);
    }

    public synchronized Player findDisconnectedPlayer(String token) {
        for (Player player : disconnectedPlayers) {
            if (player.getToken().equals(token)
                    && !player.isConnected()) {
                disconnectedPlayers.remove(player);
                return player;
            }
        }

        return null;
    }

    public synchronized GameSession findPlayerGame(Player player) {
        return lobbyManager.findPlayerGame(player);
    }

    public void stop() {
        running = false;

        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.out.println("Server shutdown error.");
        }
    }
}