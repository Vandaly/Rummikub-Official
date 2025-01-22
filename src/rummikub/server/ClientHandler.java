package rummikub.server;

import java.io.*;
import java.net.Socket;
import java.util.List;

import static java.nio.file.Files.move;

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
            clientName = in.readLine();
            System.out.println(clientName + " joined the server.");
            server.broadcast(clientName + " joined the server.");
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
        System.out.println("Notified all clients that " + playerName + " has disconnected.");
    }


    public void disconnect() {
        try {
            System.out.println(clientName + " disconnected.");
            server.broadcast(clientName + " has left the server.");
            server.removeClient(this);
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.out.println("Error disconnecting client " + clientName + ": " + e.getMessage());
        }
    }


    @Override
    public void chat(String sender, String message) {
        String chatMessage = "CHAT~" + sender + "~" + message;
        server.broadcast(chatMessage);
        System.out.println(sender + " says: " + message);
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
        if (parts.length == 0) {
            sendError(400, "Malformed command");
            return;
        }

        String commandName = parts[0];
        String[] parameters = parts.length > 1 ? parts[1].split(";") : new String[0];

        switch (commandName.toUpperCase()) {
            case "HELLO":
                if (parameters.length < 2) {
                    sendError(400, "Missing parameters for HELLO command");
                } else {
                    hello(parameters[0], parameters[1]);
                }
                break;

            case "MOVE":
                break;

            case "REQUESTBOARD":

                break;
            case "READY":
                break;

            case "DISCONECT":
                disconnect();
                break;

            default:
                sendError(400, "Unknown command: " + commandName);
        }
    }


    public String getClientName() {
        return clientName;
    }
}
