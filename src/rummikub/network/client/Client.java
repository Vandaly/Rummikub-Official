package rummikub.network.client;

import rummikub.network.Protocol;
import rummikub.network.server.ClientHandler;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Client implements ClientProtocol,Runnable {
    private Socket socket;
    private BufferedReader in;
    private BufferedWriter out;
    private String clientName;
    private String features;

    public static void main(String[] args) {
//        Scanner scanner = new Scanner(System.in);
//        System.out.println("Welcome to Rummikub! What is your name?");
//        String name = scanner.nextLine();
//        System.out.println("What is the IP you want to connect to?");
//        String serverIP = scanner.nextLine();
//        System.out.println("At what port do you want to connect?");
//        int port = Integer.parseInt(scanner.nextLine());
        Client client = new Client("localhost",8888,"Vandaly");
        new Thread(client).start();
    }

    public Client(String serverIP,int port,String clientName) {
        try {
            this.socket = new Socket(serverIP, port);
            this.in = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
            this.out = new BufferedWriter(new OutputStreamWriter(this.socket.getOutputStream()));
            this.clientName = clientName;
            this.features = "";
            doHello(clientName,features);
        }catch (IOException e){
            System.out.println("Error connecting to server: "+e.getMessage());
            shutDown();
        }
    }
    @Override
    public void run() {
        Thread userInputThread = new Thread(() -> {
            try(BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in))){
                while (!socket.isClosed()){
                    System.out.println("Enter command:");
                    String message = consoleReader.readLine();
                    sendMessage(message);
                }
            } catch (IOException e){
                System.out.println("Failed to send message to the server "+e.getMessage());
            }
        });
        userInputThread.start();
        try {
            String message;
            while ((message = in.readLine()) != null) {
                System.out.println("Server response "+message);
                handleServerMessage(message);
            }
            System.out.println("readLine() returned null, exiting loop.");
        } catch (IOException e) {
            System.out.println("Connection to the server lost: " + e.getMessage());
        } finally {
            System.out.println("Shutting down finally");
            shutDown();
        }
    }
    private void handleServerMessage(String message) {
        String[] parts = Protocol.decodeArgs(message);

        switch (parts[0]) {
            case Protocol.SERVER_HELLO -> {
                String playerNames = parts[1];
                String features = parts.length > 2 ? parts[2] : "no extra features";
                handleHello(playerNames, features);
            }
            case Protocol.SERVER_WELCOME -> handleWelcome(parts[1]);

            case Protocol.SERVER_HAND -> {
                if (parts.length < 2) {
                    System.err.println("Invalid HAND message format: " + message);
                    return;
                }
                String handData = parts[1];
                handleHand(handData);
            }

            default -> System.out.println("Server " + message);
        }
    }

    public void sendMessage(String message){
        try {
            this.out.write(message);
            this.out.newLine();
            this.out.flush();
        }catch (IOException e){
            System.out.println("Failed to send message: "+message+"\n"+e.getMessage());
        }
    }

    /**
     * Shuts down the client connection.
     * Closes streams and the socket.
     */
    private void shutDown() {
        try {
            new Exception("Shutdown stack trace").printStackTrace();
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.err.println("Error closing client resources: " + e.getMessage());
        }
        System.out.println("Disconnected from the server.");
    }
    /**
     * Handles the hello command from the server, which include the list of players currently connect and supported features.
     * @param players List of players currently connected.
     * @param features The features supported by the client.
     */
    @Override
    public void handleHello(String players, String features) {
        if (features == null || features.isEmpty()) {
            features = "no extra features available";
        }
        System.out.println("Players currently in Game: "+players+"\nServer extra features are: "+features);
    }

    /**
     * Handles the WELCOME broadcast when a new player joins the server.
     *
     * @param playerName The name of the player who joined.
     */
    @Override
    public void handleWelcome(String playerName) {
        System.out.println(playerName+" has joined the game.");
    }

    /**
     * Handles the START broadcast when the game starts.
     */
    @Override
    public void handleStart() {

    }

    /**
     * Handles the HAND command providing the players tiles in hand.
     *
     * @param handData The tiles in the player hand as String.
     */
    @Override
    public void handleHand(String handData) {

    }

    /**
     * Handles the TURN broadcast announcing whose turn it is.
     *
     * @param playerName The name of the player whose turn it is.
     */
    @Override
    public void handleTurn(String playerName) {

    }

    /**
     * Handles the BOARD broadcast updating board state and latest player's moves.
     *
     * @param boardData    The current tiles on the board formatted as a String.
     * @param playerName   The name of the player who finished their turn.
     * @param movesHistory The moves of the player that finished their turn.
     */
    @Override
    public void handleBoard(String boardData, String playerName, String movesHistory) {

    }

    /**
     * Handles the ROUND broadcast providing player scores at the end of the round.
     *
     * @param playerScores The scores of all players as a String.
     */
    @Override
    public void handleRound(String playerScores) {

    }

    /**
     * Handles the ENDGAME broadcast announcing the winner.
     *
     * @param winner The name of the player who won the game.
     */
    @Override
    public void handleEndGame(String winner) {

    }

    /**
     * Handles the TIMEOUT command that informs the player that they timed-out.
     *
     * @param playerName The name of the player that timed-out.
     */
    @Override
    public void handleTimeOut(String playerName) {

    }

    /**
     * Handles the INVALID command received when an invalid action is sent to the server.
     *
     * @param code The code indicating the invalid action.
     */
    @Override
    public void handleInvalid(String code) {

    }

    /**
     * Handles the ERROR command received when an error occurs.
     *
     * @param code The code indicating the error.
     */
    @Override
    public void handleError(String code) {

    }

    /**
     * Handles the DISCONNECTED broadcast informing players that a player has disconnected.
     *
     * @param playerName The name of the player that disconnected.
     */
    @Override
    public void handleDisconnected(String playerName) {

    }

    /**
     * Sends the HELLO command to the server with player's name and supported features.
     *
     * @param playerName The player's name.
     * @param features   The supported features that the client supports.
     */
    @Override
    public void doHello(String playerName, String features) {
        sendMessage(Protocol.CLIENT_HELLO+Protocol.COMMAND_SEPARATOR+playerName+Protocol.COMMAND_SEPARATOR+features);
    }

    /**
     * Sends the READY command to the server that indicates that the player is ready to start the game
     */
    @Override
    public void doReady() {

    }

    /**
     * Sends the MOVES command to the server with the list of moves made by the player in their turn.
     * An empty list of moves indicate the player is drawing a tile.
     *
     * @param moveList
     */
    @Override
    public void doMoves(String moveList) {

    }

    /**
     * Sends the BOARD command to the server to request the current state of the board.
     */
    @Override
    public void doBoard() {

    }

    /**
     * Sends the HAND command to the server to request the current hand of the player.
     */
    @Override
    public void doHand() {

    }

    /**
     * Sends the PLAYAGAIN command to the server indicating if a client wants to start a new game.
     *
     * @param response "YES" to start a new game, "NO" otherwise.
     */
    @Override
    public void doPlayAgain(String response) {

    }

    /**
     * Sends the DISCONNECT command to the server to disconnect.
     */
    @Override
    public void doDisconnect() {

    }

    /**
     * When an object implementing interface {@code Runnable} is used
     * to create a thread, starting the thread causes the object's
     * {@code run} method to be called in that separately executing
     * thread.
     * <p>
     * The general contract of the method {@code run} is that it may
     * take any action whatsoever.
     *
     * @see Thread#run()
     */

}
