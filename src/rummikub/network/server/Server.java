package rummikub.network.server;

import rummikub.game.controller.GameManager;
import rummikub.game.controller.PlayerController;
import rummikub.game.model.*;
import rummikub.network.Protocol;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class Server implements ServerProtocol, Runnable {
    private ServerSocket serverSocket;
    private List<ClientHandler> clients;
    private GameManager gameManager;
    private final String SERVER_FEATURES = "";
    private boolean gameStarted = false;
    private PlayerController playerController;
    private Player currentPlayer;

    /**
     * The entry point for the Rummikub server application.
     * <p>
     * This method starts the server on a specified port, creates a new {Server} instance,
     * and runs it in a separate thread. It also listens for user input, allowing the server
     * to be stopped by typing "exit".
     */
    public static void main(String[] args) {
        int port = 8888;
        System.out.println("Starting Rummikub Server...");
        Server server = new Server(port);
        new Thread(server).start();
        Scanner scanner = new Scanner(System.in);
        System.out.println("Type 'exit' to shut down the server.");
        while (true) {
            String command = scanner.nextLine();
            if ("exit".equalsIgnoreCase(command)) {
                server.stopServer();
                System.out.println("Server stopped.");
                break;
            }
        }
    }

    /**
     * Initializes a new instance of the {Server} class.
     *
     * @param port The port number on which the server will listen for client connections.
     */
    public Server(int port) {
        try {
            serverSocket = new ServerSocket(port);
            this.clients = new ArrayList<>();
            this.gameManager = null;
            this.currentPlayer = null;
            System.out.println("Server started on port: " + port);
        } catch (IOException e) {
            System.out.println("Error starting server: " + e.getMessage());
        }
    }

    /**
     * Retrieves the {GameManager} instance associated with the current game.
     *
     * @return The {GameManager} instance managing the game state.
     */
    public GameManager getGameManager() {
        return this.gameManager;
    }

    /**
     * Stops the server and disconnects all connected clients.
     * This method:
     * Closes all active client connections.
     * Shuts down the server socket to prevent new connections.
     */
    public void stopServer() {
        try {
            synchronized (clients) {
                for (ClientHandler client : clients) {
                    client.shutDown();
                }
            }
            System.out.println("All client connections have been closed.");
            serverSocket.close();
        } catch (IOException e) {
            System.err.println("Error while stopping the server: " + e.getMessage());
        }
    }

    /**
     * Listens for incoming client connections and handles authentication.
     * <p>
     * This method continuously accepts client connections and processes their handshake requests.
     * If a client successfully connects, a new {ClientHandler} is created and assigned to a
     * separate thread to manage client communication.
     */
    @Override
    public void run() {
        try {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                BufferedReader tempIn = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                BufferedWriter tempOut = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()));
                boolean clientAccepted = false;
                try {
                    String message = tempIn.readLine();
                    System.out.println("Client message: " + message);
                    if (message != null && message.startsWith(Protocol.CLIENT_HELLO)) {
                        String[] parts = Protocol.decodeArgs(message);
                        if (parts.length < 2) {
                            tempOut.write(Protocol.SERVER_INVALID + Protocol.COMMAND_SEPARATOR + Protocol.INVALID_UNKNOWN_COMMAND);
                            tempOut.newLine();
                            tempOut.flush();
                            continue;
                        }
                        String clientName = parts[1];
                        String features = parts.length > 2 ? parts[2] : "";
                        String response = handleHello(clientName, features);
                        if (response.startsWith(Protocol.SERVER_ERROR)) {
                            tempOut.write(response);
                            tempOut.newLine();
                            tempOut.flush();
                        } else {
                            tempOut.write(response);
                            tempOut.newLine();
                            tempOut.flush();
                            boolean isComputer = clientName.startsWith("AI") || clientName.toLowerCase().contains("bot");
                            ClientHandler clientHandler = new ClientHandler(clientSocket, this, clientName);
//                            Player player = new HumanPlayer(clientName);
//                            gameManager.addPlayer(player);
                            synchronized (clients) {
                                clients.add(clientHandler);
                            }
                            Thread clientThread = new Thread(clientHandler);
                            clientThread.setName(clientName);
                            System.out.println("Thread for " + clientName + " started with name: " + clientThread.getName());
                            clientThread.start();
                            doWelcome(clientName);
                            System.out.println("Client " + clientName + " connected successfully!");
                            clientAccepted = true;
                        }
                    } else {
                        tempOut.write(Protocol.SERVER_INVALID + Protocol.COMMAND_SEPARATOR + Protocol.INVALID_UNKNOWN_COMMAND);
                        tempOut.newLine();
                        tempOut.flush();
                    }
                } finally {
                    if (!clientAccepted) {
                        clientSocket.close();
                        tempIn.close();
                        tempOut.close();
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error accepting client connection: " + e.getMessage());
        }
    }

    /**
     * Removes a client from the list of connected clients.
     *
     * @param clientHandler The {ClientHandler} instance representing the client to be removed.
     */
    public void removeClient(ClientHandler clientHandler) {
        this.clients.remove(clientHandler);
    }


    /**
     * Handles the HELLO command sent by the client to start a connection
     *
     * @param playerName The name of the player trying to connect.
     * @param features   The features supported by the client.
     */
    @Override
    public String handleHello(String playerName, String features) {
        if (!Protocol.isValidName(playerName) || clients.stream().anyMatch(clientHandler -> clientHandler.getClientName().equals(playerName))) {
            return Protocol.SERVER_ERROR + Protocol.COMMAND_SEPARATOR + Protocol.ERROR_INVALID_NAME;
        }
        String playerNames = clients.stream().map(ClientHandler::getClientName).collect(Collectors.joining(Protocol.LIST_SEPARATOR));
        if (!playerNames.isEmpty()) {
            playerNames += Protocol.LIST_SEPARATOR;
        }
        playerNames += playerName;
        return doHello(playerNames, features);
    }

    /**
     * Handles the READY command sent by a client indicating they are ready to start a game.
     * Starts a game if all players are ready.
     */
    private List<Player> readyPlayers = Collections.synchronizedList(new ArrayList<>());
    ArrayList<Player> players = new ArrayList<>();
    private AtomicInteger readyCount = new AtomicInteger(0);

    /**
     * Handles the "READY" command from a client, marking them as ready for the game.
     * This method:
     * Retrieves the player's name from the current thread.
     * Checks if the player exists in the game.
     * dds the player to the list of ready players if they are not already marked as ready.
     * Increments the ready count and starts the game if all connected players are ready.
     * The game will only start if at least two players are ready.
     */
    @Override
    public void handleReady() {
        String clientName = Thread.currentThread().getName();
        System.out.println("Handling READY for: " + clientName);

        Player player = getPlayerByName(clientName);
        if (player == null) {
            System.out.println("No player found for: " + clientName);
        }

        synchronized (readyPlayers) {
            if (!readyPlayers.contains(player)) {
                readyPlayers.add(player);
                System.out.println(clientName + " marked as ready. Total ready: " + readyPlayers.size());
            } else {
                System.out.println(clientName + " is already marked as ready.");
            }
            if (readyCount.incrementAndGet() == clients.size() && clients.size() >= 2) {
                System.out.println("All clients are ready. Starting game...");
                doStart();
            } else {
                System.out.println("Ready count: " + readyCount.get() + ", Client size: " + clients.size());
            }
        }
    }

    /**
     * Checks whether the game has started.
     *
     * @return {@code true} if the game has started, otherwise {@code false}.
     */
    public boolean isGameStarted() {
        return gameStarted;
    }

    /**
     * Retrieves a {Player} object based on the player's name.
     * <p>
     * This method iterates through the list of connected clients and
     * matches the provided name with the stored client names.
     *
     * @param name The name of the player to retrieve.
     * @return The {Player} object associated with the given name, or {null} if not found.
     */
    private Player getPlayerByName(String name) {
        for (ClientHandler clientHandler : clients) {
            if (clientHandler.getClientName().equals(name)) {
                return clientHandler.getPlayer();
            }
        }
        return null;
    }

    /**
     * Handles the MOVES command sent by a client with their list of actions.
     *
     * @param moveList The list of moves made by the player in their turn.
     */
    @Override
    public synchronized void handleMoves(String moveList, ClientHandler clientHandler) {
        if(!gameStarted){
            doInvalid(Protocol.INVALID_UNKNOWN_COMMAND,clientHandler);
            return;
        }
        System.out.println("Received moveList: " + moveList);
        Player player = clientHandler.getPlayer();
        String[] moves = moveList.equals("[]") ? new String[]{"[]"} : moveList.substring(1, moveList.length() - 1).split("\\],\\[");
        System.out.println(moves.toString());
        if (!validMovesFormat(moves)) {
            doInvalid(Protocol.INVALID_UNKNOWN_COMMAND, clientHandler);
            return;
        }
        String response = gameManager.executeMoves(moves, player);
        if(response.equals("0")){

        }
        if (response.equals("1")) {
            doHand(clientHandler);
            doBoard(gameManager.getBoard().toProtocolFormat(), player.getName(), moveList);
            System.out.println(player.getName() + " successfully placed the tiles");
            System.out.println(gameManager.getBoard().getSets().toString());
            System.out.println(gameManager.getBoard().toProtocolFormat());
            advanceTurn();
        } else if(response.equals("0")){
            doHand(clientHandler);
            doBoard(gameManager.getBoard().toProtocolFormat(), player.getName(), "[]");
            System.out.println(player.getName() + " skipped turn because deck is empty");
            System.out.println(gameManager.getBoard().getSets().toString());
            System.out.println(gameManager.getBoard().toProtocolFormat());
            advanceTurn();

        }else {
            System.out.println(gameManager.getBoard().toProtocolFormat());
            doInvalid(response, clientHandler);
        }
        if (gameManager.getGame().isRoundOver()) {
            String scores = gameManager.getGame().calculateScores();
            System.out.println(scores);
            doRound(scores);
        }
    }

    /**
     * Validates the format of a series of moves received from a player.
     * Moves should follow specific formats for placement ("P") and movement ("M").
     *
     * @param moves An array of move strings, each representing an action taken by the player.
     * @return {true} if all moves are valid according to the format; {false} otherwise.
     */
    private boolean validMovesFormat(String[] moves) {
        if (moves.length == 1 && moves[0].equals("[]")) {
            return true;
        }
        for (String move : moves) {
            String[] parts = move.split(",");
            if (parts.length < 4 || (!parts[0].equals("P") && !parts[0].equals("M"))) {
                return false;
            }

            if (parts[0].equals("P")) {
                if (parts.length != 4 || !isValidTile(parts[1]) || !isInteger(parts[2]) || !isInteger(parts[3])) {
                    return false;
                }
            } else if (parts[0].equals("M")) {
                if (parts.length != 5 || !isInteger(parts[1]) || !isValidTile(parts[2]) || !isInteger(parts[3]) || !isInteger(parts[4])) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Validates if the given tile string is a properly formatted tile.
     * A valid tile consists of a color character ('R', 'B', 'Y', 'b') followed by a number (1-13) or a joker ('J').
     *
     * @param tile The tile string to validate.
     * @return {true} if the tile is correctly formatted; {false} otherwise.
     */
    private boolean isValidTile(String tile) {
        if ((tile.length() < 2 && !tile.equals("J")) || tile.length() > 3) {
            return false;
        }
        char color = tile.charAt(0);
        String value = tile.substring(1);
        if (color != 'R' && color != 'B' && color != 'Y' && color != 'b' && color != 'J') {
            return false;
        }
        if (color != 'J') {
            return isInteger(value) && Integer.parseInt(value) >= 1 && Integer.parseInt(value) <= 13;
        }
        return true;
    }

    /**
     * Checks if a given string represents a valid integer.
     *
     * @param number The string to check.
     * @return {true} if the string is an integer; {false} otherwise.
     */
    private boolean isInteger(String number) {
        try {
            Integer.parseInt(number);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Handles the BOARD command sent by a client to request the current board state.
     */
    @Override
    public String handleBoardRequest() {
        return null;
    }

    /**
     * Handles the HAND command sent by a client to request the player's current hand.
     */
    @Override
    public String handleHandRequest() {

        return null;
    }

    /**
     * Handles the PLAYAGAIN command sent by a client indicating they want start a new game or not.
     *
     * @param response The client's response ("YES" or "NO").
     */
    private final Map<String, Boolean> playAgainResponses = new HashMap<>();

    private int playAgainVotes = 0;
    private int playAgainNoVotes = 0;

    @Override
    public synchronized String handlePlayAgain(String response) {
        if (response.equalsIgnoreCase("YES")) {
            playAgainVotes++;
        } else {
            playAgainNoVotes++;
        }

        if (playAgainVotes + playAgainNoVotes == clients.size()) {
            if (playAgainVotes > playAgainNoVotes) {
                System.out.println("All players agreed, starting a new round!");
                doStart();
            } else {
                System.out.println("Players decided to stop playing.");
                for (ClientHandler client : clients) {
                    client.sendResponse(Protocol.SERVER_ENDGAME + Protocol.COMMAND_SEPARATOR + "Game Over");
                }
            }
            playAgainVotes = 0;
            playAgainNoVotes = 0;
        }
        return null;
    }


    /**
     * Handles the DISCONNECT command sent by a client to disconnect from the server.
     */
    @Override
    public String handleDisconnect() {
        return null;
    }

    /**
     * Sends the HELLO response to the client after a successful handshake.
     *
     * @param players  The names of all players currently connected to the server.
     * @param features The features that are supported by both the client and the server.
     */
    @Override
    public String doHello(String players, String features) {
        return Protocol.SERVER_HELLO + Protocol.COMMAND_SEPARATOR + players + Protocol.COMMAND_SEPARATOR + features;
    }

    /**
     * Broadcasts the WELCOME command to inform all clients about a new player that joined the server.
     *
     * @param playerName The name of the player that joined the server.
     */
    @Override
    public synchronized void doWelcome(String playerName) {
        String message = Protocol.SERVER_WELCOME + Protocol.COMMAND_SEPARATOR + playerName;
        for (ClientHandler clientHandler : clients) {
            clientHandler.sendResponse(message);
        }
    }

    /**
     * Broadcasts the START command indicating that all players are ready and the game is starting.
     */
    /**
     * Broadcasts the START command indicating that all players are ready and the game is starting.
     */
    @Override
    public void doStart() {
        System.out.println("Starting the game with " + readyPlayers.size() + " players...");

        List<Player> players = new ArrayList<>();
        for (ClientHandler clientHandler : clients) {
            HumanPlayer humanPlayer = new HumanPlayer(clientHandler.getClientName());
            players.add(humanPlayer);
            clientHandler.setPlayer(humanPlayer);
        }
        Deck deck = new Deck();
        Board board = new Board();
//        game.resetGame();
//        if (clientHandler.getPlayer().isComputerPlayer()) { //  Check Client, not ClientHandler
//            ((ComputerPlayer) player).setGameManager(gameManager);
//            System.out.println(" GameManager assigned to ComputerPlayer: " + player.getName());
//        } else {
//            System.out.println(" Skipping non-ComputerPlayer: " + player.getName());
//
//
//        players.add(player);
//    }
        gameManager = new GameManager(board, deck, players);
        gameManager.getGame().setupGame();
//        gameManager.resetAllPlayers();
        readyPlayers.clear();
        readyCount.set(0);
        gameStarted = true;
        for (ClientHandler clientHandler : clients) {
            clientHandler.sendResponse(Protocol.SERVER_START);
            doHand(clientHandler);
        }

        Player firstPlayer = gameManager.getPlayers().get(0);
        System.out.println("First turn for: " + firstPlayer.getName());
        doTurn(firstPlayer.getName());
    }


    /**
     * Sends the HAND command to provide the client with their hand of tiles.
     * <p>
     * The tiles in the player's hand.
     */
    @Override
    public void doHand(ClientHandler clientHandler) {
        clientHandler.sendResponse(Protocol.SERVER_HAND + Protocol.COMMAND_SEPARATOR + clientHandler.getPlayer().getHand().toStringProtocolFormat());
    }


    /**
     * Broadcasts the TURN command to inform all players whose turn it is now.
     *
     * @param playerName The name of the player whose turn it is.
     */
    @Override
    public synchronized void doTurn(String playerName) {
        System.out.println("Current turn for: " + playerName);

        for (ClientHandler clientHandler : clients) {
            System.out.println("Sending TURN message to: " + clientHandler.getClientName());
            if (playerName.equals(clientHandler.getClientName())) {
                doBoard(gameManager.getBoard().toProtocolFormat(),playerName,"[]");
                doHand(clientHandler);
            }
            clientHandler.sendResponse(Protocol.SERVER_TURN + Protocol.COMMAND_SEPARATOR + playerName);
        }
    }

    /**
     * Advances the turn to the next player in the game.
     * This method moves to the next player in the turn order and initiates their turn.
     * It ensures thread safety using the {synchronized} keyword to prevent race conditions.
     */
    public synchronized void advanceTurn() {
        gameManager.moveToNextPlayer();
        Player nextPlayer = gameManager.getPlayers().get(gameManager.currentPlayerIndex);
        if(!gameManager.getGame().isGameOver()) {
            doTurn(nextPlayer.getName());
        }
    }

    /**
     * Broadcasts the BOARD command to inform all players about the current board's state.
     *
     * @param boardData    The list of tiles on the board.
     * @param playerName   The name of the player that finished their turn.
     * @param movesHistory The moves made by the player that finished their turn.
     */
    @Override
    public void doBoard(String boardData, String playerName, String movesHistory) {
        if (boardData.length() == 0) {
            boardData = "[]";
        }
        for (ClientHandler clientHandler : clients) {
            clientHandler.sendResponse(Protocol.SERVER_BOARD + Protocol.COMMAND_SEPARATOR + boardData + Protocol.COMMAND_SEPARATOR + playerName + Protocol.COMMAND_SEPARATOR + movesHistory);
        }
    }

    /**
     * Broadcasts the ROUND command to inform all players with the scores after a round ends.
     *
     * @param playerScores The scores of all players in the game.
     */
    @Override
    public void doRound(String playerScores) {
        gameManager.getGame().incrementRoundCount();
        gameManager.getGame().endRound();
        gameManager.resetAllPlayers();
        System.out.println("Round ended, starting new round.");

        String message = Protocol.SERVER_ROUND + Protocol.COMMAND_SEPARATOR + playerScores;
        for (ClientHandler clientHandler : clients) {
            clientHandler.sendResponse(message);
        }
        if(gameManager.getGame().isGameOver()) {
            doEndGame(gameManager.getGame().getGameWinner());

        } else {
            doTurn(gameManager.getPlayers().get(gameManager.currentPlayerIndex).getName());
        }
    }


    /**
     * Broadcasts the ENDGAME command to inform all players of the winner when the game ends.
     *
     * @param winner The name of the player who won.
     */
    @Override
    public void doEndGame(String winner) {
        gameStarted = false;
        for(ClientHandler clientHandler:clients){
            clientHandler.sendResponse(Protocol.SERVER_ENDGAME+Protocol.COMMAND_SEPARATOR+winner);
        }
    }


    /**
     * Sends the TimeOut command to inform players about a player who timed-out.
     *
     * @param playerName The name of the player that timed-out.
     */
    @Override
    public String doTimeOut(String playerName) {
        return null;
    }

    /**
     * Sends the INVALID command to inform a client about an invalid move or action.
     *
     * @param code The invalid command error code.
     */
    @Override
    public void doInvalid(String code, ClientHandler handler) {
        handler.sendResponse(Protocol.SERVER_INVALID + Protocol.COMMAND_SEPARATOR + code);
    }

    /**
     * Sends the ERROR command to inform a client about an error.
     *
     * @param code The error code.
     */
    @Override
    public String doError(String code) {
        return null;
    }

    /**
     * Broadcasts the DISCONNECTED command to inform all players about a player that disconnected.
     *
     * @param playerName The name of the player that disconnected.
     */
    @Override
    public void doDisconnected(String playerName) {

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
    public List<ClientHandler> getClients() {
        return clients;
    }

}
