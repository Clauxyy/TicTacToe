package server;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GameSession {

    private String gameId;
    private Player playerX;
    private Player playerO;
    private List<ClientHandler> spectators;
    private GameBoard board;
    private char currentTurn;
    private boolean active;
    private Leaderboard leaderboard;

    public GameSession(Player playerX, Player playerO,
                       Leaderboard leaderboard) {

        this.gameId = UUID.randomUUID().toString();
        this.playerX = playerX;
        this.playerO = playerO;
        this.leaderboard = leaderboard;
        this.spectators = new ArrayList<>();
        this.board = new GameBoard();
        this.currentTurn = 'X';
        this.active = true;

        playerX.setSymbol('X');
        playerO.setSymbol('O');
    }

    public String getGameId() {
        return gameId;
    }

    public Player getPlayerX() {
        return playerX;
    }

    public Player getPlayerO() {
        return playerO;
    }

    public boolean isActive() {
        return active;
    }

    public synchronized void addSpectator(ClientHandler client) {
        spectators.add(client);
        client.sendMessage("SPECTATING|" + gameId);
        sendBoard(client);
    }

    public synchronized void makeMove(Player player, int row, int col) {
        if (!active) {
            return;
        }

        if (player != playerX && player != playerO) {
            return;
        }

        if (!player.isConnected()) {
            return;
        }

        if (player.getSymbol() != currentTurn) {
            player.getClientHandler().sendMessage("ERROR|NOT_YOUR_TURN");
            return;
        }

        if (!board.makeMove(row, col, currentTurn)) {
            player.getClientHandler().sendMessage("ERROR|INVALID_MOVE");
            return;
        }

        char winner = board.checkWinner();

        if (winner != ' ') {
            finishGame(winner);
            return;
        }

        if (board.isFull()) {
            finishDraw();
            return;
        }

        currentTurn = currentTurn == 'X' ? 'O' : 'X';

        broadcast("BOARD|" + board.getBoardData());
        broadcast("TURN|" + currentTurn);
    }

    private void finishGame(char winner) {
        active = false;

        Player winnerPlayer = winner == 'X' ? playerX : playerO;
        Player loserPlayer = winner == 'X' ? playerO : playerX;

        winnerPlayer.addWin();
        loserPlayer.addLoss();

        broadcast("BOARD|" + board.getBoardData());
        broadcast("GAME_OVER|WINNER|" + winner);

        leaderboard.addPlayer(winnerPlayer);
        leaderboard.addPlayer(loserPlayer);
    }

    private void finishDraw() {
        active = false;

        playerX.addDraw();
        playerO.addDraw();

        broadcast("BOARD|" + board.getBoardData());
        broadcast("GAME_OVER|DRAW");
    }

    public synchronized void sendBoard(ClientHandler client) {
        client.sendMessage("BOARD|" + board.getBoardData());
        client.sendMessage("TURN|" + currentTurn);
    }

    public synchronized void broadcast(String message) {
        if (playerX.isConnected()) {
            playerX.getClientHandler().sendMessage(message);
        }

        if (playerO.isConnected()) {
            playerO.getClientHandler().sendMessage(message);
        }

        for (ClientHandler spectator : spectators) {
            spectator.sendMessage(message);
        }
    }

    public synchronized void playerDisconnected(Player player) {
        if (!active) {
            return;
        }

        broadcast("PLAYER_LEFT|" + player.getName());
    }
}