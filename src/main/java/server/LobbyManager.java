package server;

import java.util.ArrayList;
import java.util.List;

public class LobbyManager {

    private List<Player> waitingPlayers;
    private List<GameSession> games;
    private Leaderboard leaderboard;

    public LobbyManager(Leaderboard leaderboard) {
        this.waitingPlayers = new ArrayList<>();
        this.games = new ArrayList<>();
        this.leaderboard = leaderboard;
    }

    public synchronized void addPlayer(Player player) {
        waitingPlayers.add(player);
        leaderboard.addPlayer(player);
        matchPlayers();
    }

    private void matchPlayers() {
        while (waitingPlayers.size() >= 2) {
            Player playerX = waitingPlayers.remove(0);
            Player playerO = waitingPlayers.remove(0);

            GameSession game = new GameSession(
                    playerX, playerO, leaderboard
            );

            games.add(game);

            playerX.getClientHandler().setGame(game);
            playerO.getClientHandler().setGame(game);

            playerX.getClientHandler().sendMessage(
                    "GAME_STARTED|" + game.getGameId() + "|X"
            );

            playerO.getClientHandler().sendMessage(
                    "GAME_STARTED|" + game.getGameId() + "|O"
            );

            game.broadcast("BOARD|_|_|_|_|_|_|_|_|_");
            game.broadcast("TURN|X");
        }
    }

    public synchronized void removePlayer(Player player) {
        waitingPlayers.remove(player);
    }

    public synchronized GameSession findGame(String gameId) {
        for (GameSession game : games) {
            if (game.getGameId().equals(gameId) && game.isActive()) {
                return game;
            }
        }

        return null;
    }

    public synchronized GameSession findPlayerGame(Player player) {
        for (GameSession game : games) {
            if (game.getPlayerX() == player ||
                    game.getPlayerO() == player) {
                return game;
            }
        }

        return null;
    }

    public synchronized String getGameList() {
        StringBuilder result = new StringBuilder();

        for (GameSession game : games) {
            if (game.isActive()) {
                result.append(game.getGameId()).append(";");
            }
        }

        return result.toString();
    }
}