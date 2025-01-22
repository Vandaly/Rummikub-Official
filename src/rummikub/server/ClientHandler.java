package rummikub.server;

import java.io.*;
import java.net.Socket;
import java.util.List;



public class ClientHandler implements Runnable, ServerProtocol {
    private final Socket socket;
    private final Server server;
    private BufferedReader in;
    private PrintWriter out;
    private String clientName;

    public ClientHandler(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            String helloMessage = in.readLine();
            if (helloMessage.startsWith("HELLO~")) {
                String[] parts = helloMessage.split("~");
                clientName = parts[1];
                System.out.println(clientName + " joined the server.");
                server.broadcast(clientName + " joined the server.");
            } else {
                System.out.println("Invalid HELLO message.");
                disconnect();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        String message;
        try {
            while ((message = in.readLine()) != null) {
                System.out.println(clientName + ": " + message);
                server.broadcast(clientName + ": " + message);
            }
        } catch (IOException e) {
            System.out.println("Error communicating with " + clientName);
        } finally {
            disconnect();
        }
    }


    public void sendMessage(String message) {
        out.println(message);
        out.flush();
    }

    @Override
    public void hello(String players, String features) {

    }

    @Override
    public void welcome(String player) {

    }

    @Override
    public void start() {

    }

    @Override
    public void hand(List<String> handData) {

    }

    @Override
    public void turn(String player) {

    }

    @Override
    public void board(String boardData, String name, String history) {

    }

    @Override
    public void round(List<String> playerScores) {

    }

    @Override
    public void endGame(String winner) {

    }

    @Override
    public void timeout(String player) {

    }

    @Override
    public void invalid(int code) {

    }

    @Override
    public void error(int code) {

    }

    @Override
    public void disconnected(String playerName) {
        server.broadcast("DISCONNECTED~" + playerName);
        out.println("Notified all clients that " + playerName + " has disconnected.");
    }


    public void disconnect() {
        try {
            out.println(clientName + " disconnected.");
            server.broadcast(clientName + " has left the server.");
            server.removeClient(this);
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            out.println("Error disconnecting client " + clientName + ": " + e.getMessage());
        }
    }


    @Override
    public void chat(String sender, String message) {
        String broadcastMessage = "CHAT~" + sender + "~" + message;
        server.broadcast(broadcastMessage);
    }

    @Override
    public void lobbyInfo() {

    }

    @Override
    public void lobbyNotify(String username, String action) {

    }

    private void sendError(int errorCode, String message) {
        String response = "ERROR~" + errorCode + "~" + message;
        sendMessage(response);
    }

    private void processCommand(String message) {
        String[] parts = message.split("~");
        String command = parts[0].toUpperCase();

        switch (command) {
            case "CHAT":
                if (parts.length >= 3) {
                    String sender = parts[1];
                    String chatMessage = parts[2];
                    chat(sender, chatMessage);
                } else {
                    sendError(400, "Invalid CHAT format");
                }
                break;
        }
    }


    public String getClientName() {
        return clientName;
    }
}
