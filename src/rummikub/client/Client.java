package rummikub.client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Client implements ClientProtocol {
    private final String host;
    private final int port;
    private String clientName;
    private final char MAIN_SPLITTER = '~';
    private final char CHILD_SPLITTER = ';';

    public Client(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void start() {
        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            Scanner scanner = new Scanner(System.in);
            System.out.print("Enter your name: ");
            clientName = scanner.nextLine();

            out.println("HELLO~" + clientName + "~CHAT");

            System.out.println("Connected to server at " + host + ":" + port);

            new Thread(() -> {
                String serverMessage;
                try {
                    while ((serverMessage = in.readLine()) != null) {
                        if (serverMessage.startsWith("CHAT~")) {
                            String[] parts = serverMessage.split("~", 3);
                            if (parts.length == 3) {
                                String sender = parts[1];
                                String chatMessage = parts[2];
                                System.out.println(sender + ": " + chatMessage);
                            }
                        } else if (serverMessage.startsWith("HELLO~")) {
                            System.out.println(serverMessage);
                        } else {
                            System.out.println("Received: " + serverMessage);
                        }
                    }
                } catch (IOException e) {
                    System.out.println("Disconnected from server.");
                }
            }).start();

            while (scanner.hasNextLine()) {
                String input = scanner.nextLine();

                if (input.startsWith("/")) {
                    if (input.startsWith("/chat ")) {
                        String message = input.substring(6);
                        out.println("CHAT~" + clientName + "~" + message);
                    } else {
                        System.out.println("Unknown command: " + input);
                    }
                } else {
                    out.println("CHAT~" + clientName + "~" + input);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public static void main(String[] args) {
        new Client("localhost", 5000).start();
    }

    @Override
    public void hello(String name, String features) {
    }

    @Override
    public void ready() {
    }

    @Override
    public void moves(String moveList) {
    }

    @Override
    public void requestBoard() {
    }

    @Override
    public void requestHand() {
    }

    @Override
    public void playAgain(String response) {
    }

    @Override
    public void disconnect() {
    }

    @Override
    public void chat(String sender, String message) {
    }

    @Override
    public void getLobby() {
    }

    @Override
    public void createLobby(String lobbyName, int maxPlayers, boolean twist) {
    }

    @Override
    public void joinLobby(String lobbyName) {
    }

    @Override
    public void leaveLobby() {
    }

    @Override
    public void lobbyStart() {
    }
}
