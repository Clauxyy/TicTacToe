package server;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class ProtocolIntegrationTest {

    private static final AtomicInteger NEXT_PORT = new AtomicInteger(5100);

    private int port;
    private GameServer server;

    private class TestClient implements AutoCloseable {

        private final Socket socket;
        private final BufferedReader input;
        private final PrintWriter output;

        TestClient() throws IOException {
            socket = new Socket("localhost", port);
            socket.setSoTimeout(5000);
            input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            output = new PrintWriter(socket.getOutputStream(), true);
        }

        void send(String message) {
            output.println(message);
        }

        String readUntil(String prefix) throws IOException {
            String line;

            while ((line = input.readLine()) != null) {
                if (line.startsWith(prefix)) {
                    return line;
                }
            }

            fail("Connection closed while waiting for " + prefix);
            return null;
        }

        @Override
        public void close() throws IOException {
            socket.close();
        }
    }

    @BeforeEach
    void startServer() throws Exception {
        port = NEXT_PORT.getAndIncrement();
        server = new GameServer(port);

        Thread thread = new Thread(server::start);
        thread.setDaemon(true);
        thread.start();

        Thread.sleep(300);
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    private String join(TestClient client, String name) throws IOException {
        client.send("JOIN|" + name);
        return client.readUntil("WELCOME");
    }

    private void startGame(TestClient a, TestClient b) throws IOException {
        join(a, "Ana");
        join(b, "Bob");
        a.readUntil("TURN|X");
        b.readUntil("TURN|X");
    }

    @Test
    void joinReturnsWelcomeAndWaiting() throws Exception {
        try (TestClient client = new TestClient()) {
            String welcome = join(client, "Ana");

            assertTrue(welcome.startsWith("WELCOME|"));
            assertEquals("WAITING", client.readUntil("WAITING"));
        }
    }

    @Test
    void twoPlayersAreMatchedAndGetSymbols() throws Exception {
        try (TestClient a = new TestClient(); TestClient b = new TestClient()) {
            join(a, "Ana");
            join(b, "Bob");

            assertTrue(a.readUntil("GAME_STARTED").endsWith("|X"));
            assertTrue(b.readUntil("GAME_STARTED").endsWith("|O"));
            assertEquals("TURN|X", a.readUntil("TURN"));
        }
    }

    @Test
    void winnerIsAnnounced() throws Exception {
        try (TestClient a = new TestClient(); TestClient b = new TestClient()) {
            startGame(a, b);

            a.send("MOVE|0|0");
            b.readUntil("TURN|O");
            b.send("MOVE|1|0");
            a.readUntil("TURN|X");
            a.send("MOVE|0|1");
            b.readUntil("TURN|O");
            b.send("MOVE|1|1");
            a.readUntil("TURN|X");
            a.send("MOVE|0|2");

            assertEquals("GAME_OVER|WINNER|X", a.readUntil("GAME_OVER"));
            assertEquals("GAME_OVER|WINNER|X", b.readUntil("GAME_OVER"));
        }
    }

    @Test
    void invalidMovesAreRejected() throws Exception {
        try (TestClient a = new TestClient(); TestClient b = new TestClient()) {
            startGame(a, b);

            b.send("MOVE|0|0");
            assertEquals("ERROR|NOT_YOUR_TURN", b.readUntil("ERROR"));

            a.send("MOVE|5|5");
            assertEquals("ERROR|INVALID_MOVE", a.readUntil("ERROR"));

            a.send("MOVE|a|b");
            assertEquals("ERROR|INVALID_COORDINATES", a.readUntil("ERROR"));
        }
    }

    @Test
    void occupiedCellIsRejected() throws Exception {
        try (TestClient a = new TestClient(); TestClient b = new TestClient()) {
            startGame(a, b);

            a.send("MOVE|1|1");
            b.readUntil("TURN|O");
            b.send("MOVE|1|1");

            assertEquals("ERROR|INVALID_MOVE", b.readUntil("ERROR"));
        }
    }

    @Test
    void invalidNameAndUnknownMessageAreRejected() throws Exception {
        try (TestClient client = new TestClient()) {
            client.send("JOIN|a:b");
            assertEquals("ERROR|INVALID_NAME", client.readUntil("ERROR"));

            client.send("HELLO");
            assertEquals("ERROR|UNKNOWN_MESSAGE", client.readUntil("ERROR"));
        }
    }

    @Test
    void leaderboardWorksWithoutJoin() throws Exception {
        try (TestClient client = new TestClient()) {
            client.send("LEADERBOARD");

            assertEquals("LEADERBOARD|", client.readUntil("LEADERBOARD"));
        }
    }

    @Test
    void spectatorReceivesBoardOfActiveGame() throws Exception {
        try (TestClient a = new TestClient();
             TestClient b = new TestClient();
             TestClient c = new TestClient()) {
            startGame(a, b);

            c.send("GAMES");
            String list = c.readUntil("GAME_LIST");
            String gameId = list.split("\\|")[1].replace(";", "");

            c.send("SPECTATE|" + gameId);

            assertTrue(c.readUntil("SPECTATING").startsWith("SPECTATING|"));
            assertTrue(c.readUntil("BOARD").startsWith("BOARD|"));
        }
    }

    @Test
    void playerCanReconnectWithToken() throws Exception {
        String token;

        try (TestClient b = new TestClient()) {
            try (TestClient a = new TestClient()) {
                token = join(a, "Ana").split("\\|")[1];
                join(b, "Bob");
                a.readUntil("TURN|X");
                b.readUntil("TURN|X");
            }

            b.readUntil("PLAYER_LEFT");
            Thread.sleep(300);

            try (TestClient again = new TestClient()) {
                again.send("RECONNECT|" + token);

                assertEquals("RECONNECTED|Ana", again.readUntil("RECONNECTED"));
                assertTrue(again.readUntil("BOARD").startsWith("BOARD|"));
            }
        }
    }

    @Test
    void invalidTokenIsRejected() throws Exception {
        try (TestClient client = new TestClient()) {
            client.send("RECONNECT|abc");

            assertEquals("ERROR|INVALID_TOKEN", client.readUntil("ERROR"));
        }
    }
}