package rummikub.client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Client implements ClientProtocol {
    private final String host;
    private final int port;
    char MAIN_SPLITTER = '~';
    char CHILD_SPLITTER = ';';

    public Client(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void start() {
        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            System.out.println("Connected to server at " + host + ":" + port);

            out.println("Client" + Math.random() * 100);

            new Thread(() -> {
                String serverMessage;
                try {
                    while ((serverMessage = in.readLine()) != null) {
                        System.out.println(serverMessage);
                    }
                } catch (IOException e) {
                    System.out.println("Disconnected from server.");
                }
            }).start();

            Scanner scanner = new Scanner(System.in);
            while (scanner.hasNextLine()) {
                String message = scanner.nextLine();
                out.println(message);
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
