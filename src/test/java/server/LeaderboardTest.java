package server;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LeaderboardTest {

    @Test
    void rankingIsSortedByWinsThenFewerLosses() {
        Leaderboard leaderboard = new Leaderboard();

        Player ana = new Player("Ana", null);
        Player bob = new Player("Bob", null);
        Player cora = new Player("Cora", null);

        ana.addWin();
        ana.addWin();
        bob.addWin();
        bob.addLoss();
        cora.addWin();

        leaderboard.addPlayer(bob);
        leaderboard.addPlayer(cora);
        leaderboard.addPlayer(ana);

        assertEquals("Ana:2:0:0;Cora:1:0:0;Bob:1:1:0;",
                leaderboard.getRanking());
    }

    @Test
    void samePlayerIsListedOnlyOnce() {
        Leaderboard leaderboard = new Leaderboard();
        Player ana = new Player("Ana", null);

        leaderboard.addPlayer(ana);
        leaderboard.addPlayer(ana);

        assertEquals("Ana:0:0:0;", leaderboard.getRanking());
    }
}