package rummikub.network.client;

import rummikub.game.model.ComputerPlayer;
import rummikub.network.Protocol;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Client implements ClientProtocol,Runnable {
    private Socket socket;
    private BufferedReader in;
    private BufferedWriter out;
    private String clientName;
    private String features;
    private ClientTUI view;
    private boolean isComputerPlayer;
    private ComputerPlayer computerPlayer;

    /**
     * The main method to start the Rummikub client.
     * It prompts the user for their name, whether they want to play as a computer,
     * the server IP, and the port to connect to.
     * Then, it initializes the client and starts a new thread for it.
     *
     * @param args Command-line arguments (not used).
     */
    public static void main(String[] args) {
//        Scanner scanner = new Scanner(System.in);
//        System.out.println("Welcome to Rummikub! What is your name?");
//        String name = scanner.nextLine();
//        System.out.println("Do you want to play as a Computer? (yes/no)");
//        boolean isComputer = scanner.nextLine().trim().equalsIgnoreCase("yes");
//        System.out.println("What is the IP you want to connect to?");
//        String serverIP = scanner.nextLine();
//        System.out.println("At what port do you want to connect?");
//        int port = Integer.parseInt(scanner.nextLine());
//        Client client = new Client(serverIP,port,name,isComputer);
        Client client = new Client("localhost",8888,"Yousef",true);
        new Thread(client).start();
    }

    /**
     * Constructs a Client instance and establishes a connection to the specified server.
     * Initializes input and output streams and sets up the client name and type.
     *
     * @param serverIP          The IP address of the server to connect to.
     * @param port              The port number for the connection.
     * @param clientName        The name of the client.
     * @param isComputerPlayer  A boolean indicating if the client is a computer player.
     */
    public Client(String serverIP,int port,String clientName, boolean isComputerPlayer) {
        try {
            this.socket = new Socket(serverIP, port);
            this.in = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
            this.out = new BufferedWriter(new OutputStreamWriter(this.socket.getOutputStream()));
            this.clientName = clientName;
            this.features = "";
            this.view = new ClientTUI();
            this.isComputerPlayer = isComputerPlayer;
            if(this.isComputerPlayer){
                this.computerPlayer = new ComputerPlayer(clientName);
            }
            doHello(clientName,features);
        }catch (IOException e){
            System.out.println("Error connecting to server: "+e.getMessage());
            shutDown();
        }
    }

    /**
     * Runs the client to handle communication with the server.
     * A separate thread is started to handle user input, and server messages are processed in a loop.
     */
    @Override
    public void run() {
        Thread userInputThread = new Thread(() -> {
            if(!isComputerPlayer){
            try(BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in))){
                while (!socket.isClosed()){
                    System.out.println("Enter command:");
                    String input = consoleReader.readLine();
                    handleUserInput(input);
                }
            } catch (IOException e){
                System.out.println("Failed to send message to the server "+e.getMessage());
            }
        }});
        userInputThread.start();
        try {
            if(isComputerPlayer){
                doReady();
            }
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

    /**
     * Processes user input commands and executes the corresponding actions.
     *
     * @param input The command input by the user.
     */
    private void handleUserInput(String input){
        try {
            String[] parts = input.trim().split(" ",2);
            String command = parts[0].toUpperCase();
            String arguments = parts.length > 1 ? parts[1]:"";
            switch (command){
                case Protocol.CLIENT_READY -> doReady();
                case Protocol.CLIENT_MOVES -> {
                    if(arguments.isEmpty()){
                        view.showMessage("Use like this \nMoves [P,R11,1,0],[P,R12,2,1],[M,0,R11,1,0] or [] to draw");
                    } else {
                        doMoves(arguments);
                    }
                }
                case Protocol.CLIENT_BOARD -> doBoard();
                case Protocol.CLIENT_HAND -> doHand();
                case Protocol.CLIENT_PLAYAGAIN -> {
                    if(!arguments.equalsIgnoreCase("YES") && !arguments.equalsIgnoreCase("NO")){
                        view.showMessage("Type for example:\nPLAYAGAIN YES or NO");
                    } else {
                        doPlayAgain(arguments.toUpperCase());
                    }
                }
                case Protocol.CLIENT_DISCONNECT -> doDisconnect();
                case "HELP" -> view.printMenu();
                default -> view.showMessage("Unknown command. Type to HELP to see available commands.");
            }
        } catch (Exception e){
            view.showMessage("Error process input: "+e.getMessage());
        }
    }

    /**
     * Processes and handles messages received from the server.
     *
     * @param message The message received from the server.
     */
    private void handleServerMessage(String message){
        String [] parts = Protocol.decodeArgs(message);
        switch (parts[0]){
            case Protocol.SERVER_HELLO -> {
                String playerNames = parts[1];
                String features = parts.length>2 ? parts[2]:"no extra features";
                handleHello(playerNames,features);
            }
            case Protocol.SERVER_WELCOME -> handleWelcome(parts[1]);
            case Protocol.SERVER_START -> handleStart();
            case Protocol.SERVER_HAND -> handleHand(parts[1]);
            case Protocol.SERVER_TURN -> {
                System.out.println("Handling TURN for: " + parts[1]); // Debugging
                handleTurn(parts[1]);
            }
            case Protocol.SERVER_BOARD -> handleBoard(parts[1],parts[2],parts[3]);
            case Protocol.SERVER_ROUND -> handleRound(parts[1]);
            case Protocol.SERVER_ENDGAME -> handleEndGame(parts[1]);
            case Protocol.SERVER_TIMEOUT -> handleTimeOut(parts[1]);
            case Protocol.SERVER_INVALID -> handleInvalid(parts[1]);
            case Protocol.SERVER_ERROR -> handleError(parts[1]);
            case Protocol.SERVER_DISCONNECTED -> handleDisconnected(parts[1]);
            default -> view.showMessage("Unknown server message "+message);
        }
    }

    /**
     * Sends a message to the server.
     *
     * @param message The message to be sent.
     */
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
        view.displayHello(players,features);
    }

    /**
     * Handles the WELCOME broadcast when a new player joins the server.
     *
     * @param playerName The name of the player who joined.
     */
    @Override
    public void handleWelcome(String playerName) {
       view.announceNewPlayer(playerName);
    }

    /**
     * Handles the START broadcast when the game starts.
     */
    @Override
    public void handleStart() {
        view.announceGameStart();
    }

    /**
     * Handles the HAND command providing the players tiles in hand.
     *
     * @param handData The tiles in the player hand as String.
     */
    @Override
    public void handleHand(String handData) {
        view.displayHand(handData);
        if(isComputerPlayer){
            view.showMessage("Updating computer player hand!");
            computerPlayer.updateHand(handData);
        }
    }

    /**
     * Handles the TURN broadcast announcing whose turn it is.
     *
     * @param playerName The name of the player whose turn it is.
     */
    @Override
    public void handleTurn(String playerName) {
        String announcement = playerName.equals(clientName) ? "YOUR":playerName;
        view.announceTurn(announcement);
        if(isComputerPlayer && clientName.equals(playerName)){
            view.showMessage(clientName + " is making a move...");
            String moveList = computerPlayer.makeAutomatedMove();
            view.showMessage("Computer played: "+moveList);
            doMoves(moveList);
        }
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
        view.displayBoardUpdate(boardData,playerName,movesHistory);
        if(isComputerPlayer){
            view.showMessage("updating computer player board!");
            computerPlayer.updateBoard(boardData);
        }
    }

    /**
     * Handles the ROUND broadcast providing player scores at the end of the round.
     *
     * @param playerScores The scores of all players as a String.
     */
    @Override
    public void handleRound(String playerScores) {
        view.announceRoundEnd(playerScores);
        if(isComputerPlayer){
            computerPlayer.setPlayedInitialMeld(false);
        }
    }

    /**
     * Handles the ENDGAME broadcast announcing the winner.
     *
     * @param winner The name of the player who won the game.
     */
    @Override
    public void handleEndGame(String winner) {
        view.announceGameEnd(winner);
        System.out.println("Do you want to play another round? (YES/NO)");
        Scanner scanner = new Scanner(System.in);
        String response = scanner.nextLine().trim().toUpperCase();
        doPlayAgain(response);
    }

    /**
     * Handles the TIMEOUT command that informs the player that they timed-out.
     *
     * @param playerName The name of the player that timed-out.
     */
    @Override
    public void handleTimeOut(String playerName) {
        view.announceTimeOut(playerName);
    }

    /**
     * Handles the INVALID command received when an invalid action is sent to the server.
     *
     * @param code The code indicating the invalid action.
     */
    @Override
    public void handleInvalid(String code) {
        String announcement = switch (code){
            case Protocol.INVALID_UNKNOWN_COMMAND -> "You have sent an unknown request";
            case Protocol.INVALID_ILLEGAL_ACTION -> "It is not possible to play this tile or it is not turn";
            case Protocol.INVALID_TILE_NOT_OWNED -> "You do not have the tile in hand";
            case Protocol.INVALID_TILE_ALREADY_EXISTS -> "There is already a tile there";
            case Protocol.INVALID_INSUFFICIENT_POINTS -> "The initial meld needs to at least have a total of 30";
            default -> "Unknown invalid code";
        };
        view.showMessage(announcement);
    }

    /**
     * Handles the ERROR command received when an error occurs.
     *
     * @param code The code indicating the error.
     */
    @Override
    public void handleError(String code) {
        String announcement = switch (code){
            case Protocol.ERROR_PLAYER_UNKNOWN -> "Player not known to server or not in the lobby";
            case Protocol.ERROR_INVALID_NAME -> "Player name invalid or already taken";
            case Protocol.ERROR_UNSUPPORTED_FLAG -> "One or more of the player flags are unavailable";
            default -> "Unknown error code";
        };
        view.showMessage(announcement);
    }

    /**
     * Handles the DISCONNECTED broadcast informing players that a player has disconnected.
     *
     * @param playerName The name of the player that disconnected.
     */
    @Override
    public void handleDisconnected(String playerName) {
        view.announceDisconnected(playerName);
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
        sendMessage(Protocol.CLIENT_READY);
        view.showMessage("You are now ready to start, waiting for other players!");
    }

    /**
     * Sends the MOVES command to the server with the list of moves made by the player in their turn.
     * An empty list of moves indicate the player is drawing a tile.
     *
     * @param moveList
     */
    @Override
    public void doMoves(String moveList) {
        if (moveList.equals("[]")) {
            System.out.println("You chose to draw a tile.");
        }
        sendMessage(Protocol.CLIENT_MOVES+Protocol.COMMAND_SEPARATOR+moveList);
    }

    /**
     * Sends the BOARD command to the server to request the current state of the board.
     */
    @Override
    public void doBoard() {
        sendMessage(Protocol.CLIENT_BOARD);
        view.showMessage("Requested board from server.");
    }

    /**
     * Sends the HAND command to the server to request the current hand of the player.
     */
    @Override
    public void doHand() {
        sendMessage(Protocol.CLIENT_HAND);
        view.showMessage("Requested hand from server");
    }

    /**
     * Sends the PLAYAGAIN command to the server indicating if a client wants to start a new game.
     *
     * @param response "YES" to start a new game, "NO" otherwise.
     */
    @Override
    public void doPlayAgain(String response) {
        response = response.trim().toUpperCase(); // Ensure consistency
        if(isComputerPlayer){
            computerPlayer.resetComputerPlayer();
        }
        System.out.println("Sending PLAYAGAIN response: " + response); // Debugging
        sendMessage(Protocol.CLIENT_PLAYAGAIN + Protocol.COMMAND_SEPARATOR + response);
    }



    /**
     * Sends the DISCONNECT command to the server to disconnect.
     */
    @Override
    public void doDisconnect() {
        sendMessage(Protocol.CLIENT_DISCONNECT);
        view.showMessage("Disconnected from the server");
        System.exit(0);
    }
}
