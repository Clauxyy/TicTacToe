package server;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Leaderboard {

    private List<Player> players;

    public Leaderboard() {
        players = new ArrayList<>();
    }

    public synchronized void addPlayer(Player player) {
        if (!players.contains(player)) {
            players.add(player);
        }
    }

    public synchronized String getRanking() {
        players.sort(
                Comparator.comparingInt(Player::getWins).reversed()
                        .thenComparingInt(Player::getLosses)
        );

        StringBuilder result = new StringBuilder();

        for (Player player : players) {
            result.append(player.getName())
                    .append(":")
                    .append(player.getWins())
                    .append(":")
                    .append(player.getLosses())
                    .append(":")
                    .append(player.getDraws())
                    .append(";");
        }

        return result.toString();
    }
}