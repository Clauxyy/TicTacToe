package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.function.Consumer;

public class GameClient {

    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;
    private Consumer<String> messageListener;
    private boolean connected;

    public void connect(String host, int port,
                        Consumer<String> listener) throws IOException {

        if (connected) {
            messageListener = listener;
            return;
        }

        socket = new Socket(host, port);

        input = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
        );

        output = new PrintWriter(
                socket.getOutputStream(), true
        );

        messageListener = listener;
        connected = true;

        Thread listenerThread = new Thread(this::receiveMessages);
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    private void receiveMessages() {
        try {
            String message;

            while (connected && (message = input.readLine()) != null) {
                if (messageListener != null) {
                    messageListener.accept(message);
                }
            }

        } catch (IOException e) {
            // handled below
        }

        if (connected) {
            connected = false;

            if (messageListener != null) {
                messageListener.accept("CONNECTION_LOST");
            }
        }
    }

    public void sendMessage(String message) {
        if (connected && output != null) {
            output.println(message);
        }
    }

    public boolean isConnected() {
        return connected;
    }

    public void disconnect() {
        connected = false;

        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            connected = false;
        }
    }
}