package server;

import java.util.UUID;

public class Player {

    private String name;
    private String token;
    private char symbol;
    private ClientHandler clientHandler;
    private int wins;
    private int losses;
    private int draws;
    private boolean connected;

    public Player(String name, ClientHandler clientHandler) {
        this.name = name;
        this.clientHandler = clientHandler;
        this.token = UUID.randomUUID().toString();
        this.connected = true;
    }

    public String getName() {
        return name;
    }

    public String getToken() {
        return token;
    }

    public char getSymbol() {
        return symbol;
    }

    public void setSymbol(char symbol) {
        this.symbol = symbol;
    }

    public ClientHandler getClientHandler() {
        return clientHandler;
    }

    public void setClientHandler(ClientHandler clientHandler) {
        this.clientHandler = clientHandler;
        this.connected = true;
    }

    public boolean isConnected() {
        return connected;
    }

    public void setConnected(boolean connected) {
        this.connected = connected;
    }

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public int getDraws() {
        return draws;
    }

    public void addWin() {
        wins++;
    }

    public void addLoss() {
        losses++;
    }

    public void addDraw() {
        draws++;
    }
}