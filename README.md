Multiplayer Tic-Tac-Toe over TCP

A multiplayer Tic-Tac-Toe game developed in Java using TCP socket programming and Swing GUI.

Features
Two-player matchmaking through a server lobby
Multiple concurrent game sessions
Server-authoritative game logic
Graphical interface built with Java Swing
Spectator mode
Player leaderboard (wins, losses, draws)
Reconnection using a unique player token
TCP communication using a custom text-based protocol
Technologies
Java
TCP Sockets
Java Swing
Multithreading
Git
Project Structure
text
src/
├── client/
│   ├── BoardPanel.java
│   ├── ClientMain.java
│   ├── GameClient.java
│   └── GameWindow.java
├── common/
│   ├── Message.java
│   └── MessageType.java
└── server/
├── ClientHandler.java
├── GameBoard.java
├── GameServer.java
├── GameSession.java
├── Leaderboard.java
├── LobbyManager.java
├── Player.java
└── ServerMain.java

How to Run
Open the project in a Java IDE.
Run server.ServerMain.
Run client.ClientMain twice to start two players.
Enter a player name in each client.
Click Connect to join the game.

The server listens on TCP port 5000.

The default server address in the client is localhost.

Communication Protocol

The application uses text-based TCP messages separated by the | character.

Examples:

JOIN|playerName
MOVE|row|column
SPECTATE|gameId
LEADERBOARD
RECONNECT|token
Testing

The application can be tested using two or more client instances. Network communication can be inspected with Wireshark using the display filter:

text
tcp.port == 5000

Limitations
Player statistics are stored in memory and are not persistent.
Communication is not encrypted.
The server must remain running for clients to play.
Author

Java Networking Project – Multiplayer Tic-Tac-Toe.