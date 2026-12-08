package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;
    private GameServer server;
    private Player player;
    private GameSession game;
    private boolean running;

    public ClientHandler(Socket socket, GameServer server) {
        this.socket = socket;
        this.server = server;
        this.running = true;

        try {
            input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            output = new PrintWriter(
                    socket.getOutputStream(), true
            );

        } catch (IOException e) {
            running = false;
        }
    }

    @Override
    public void run() {
        try {
            String message;

            while (running && (message = input.readLine()) != null) {
                handleMessage(message);
            }

        } catch (IOException e) {
            running = false;
        } finally {
            disconnect();
        }
    }

    private void handleMessage(String message) {
        String[] parts = message.split("\\|", -1);

        switch (parts[0]) {
            case "JOIN":
                if (parts.length >= 2) {
                    joinGame(parts[1]);
                }
                break;

            case "MOVE":
                if (parts.length == 3 && game != null && player != null) {
                    try {
                        int row = Integer.parseInt(parts[1]);
                        int col = Integer.parseInt(parts[2]);
                        game.makeMove(player, row, col);
                    } catch (NumberFormatException e) {
                        sendMessage("ERROR|INVALID_COORDINATES");
                    }
                }
                break;

            case "SPECTATE":
                if (parts.length == 2) {
                    spectateGame(parts[1]);
                }
                break;

            case "LEADERBOARD":
                sendMessage("LEADERBOARD|" +
                        server.getLeaderboard().getRanking());
                break;

            case "GAMES":
                sendMessage("GAME_LIST|" +
                        server.getLobbyManager().getGameList());
                break;

            case "RECONNECT":
                if (parts.length == 2) {
                    reconnectPlayer(parts[1]);
                }
                break;

            default:
                sendMessage("ERROR|UNKNOWN_MESSAGE");
        }
    }

    private void joinGame(String name) {
        if (player != null) {
            sendMessage("ERROR|ALREADY_JOINED");
            return;
        }

        if (name.isBlank() || name.contains("|")
                || name.contains(":") || name.contains(";")) {
            sendMessage("ERROR|INVALID_NAME");
            return;
        }

        player = new Player(name, this);

        sendMessage("WELCOME|" + player.getToken());

        server.getLobbyManager().addPlayer(player);

        if (game == null) {
            sendMessage("WAITING");
        }
    }

    private void spectateGame(String gameId) {
        GameSession selectedGame =
                server.getLobbyManager().findGame(gameId);

        if (selectedGame == null) {
            sendMessage("ERROR|GAME_NOT_FOUND");
            return;
        }

        selectedGame.addSpectator(this);
    }

    private void reconnectPlayer(String token) {
        Player existingPlayer =
                server.findDisconnectedPlayer(token);

        if (existingPlayer == null) {
            sendMessage("ERROR|INVALID_TOKEN");
            return;
        }

        existingPlayer.setClientHandler(this);
        player = existingPlayer;

        sendMessage("RECONNECTED|" + player.getName());

        GameSession existingGame =
                server.findPlayerGame(player);

        if (existingGame != null) {
            game = existingGame;
            game.sendBoard(this);
        }
    }

    public void setGame(GameSession game) {
        this.game = game;
    }

    public synchronized void sendMessage(String message) {
        if (output != null) {
            output.println(message);
        }
    }

    private void disconnect() {
        running = false;

        if (player != null) {
            player.setConnected(false);

            if (game != null) {
                game.playerDisconnected(player);
            } else {
                server.getLobbyManager().removePlayer(player);
            }

            server.addDisconnectedPlayer(player);
        }

        try {
            socket.close();
        } catch (IOException e) {
            running = false;
        }
    }
}