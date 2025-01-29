package rummikub.network.server;

import rummikub.game.controller.GameManager;
import rummikub.game.controller.PlayerController;
import rummikub.game.model.*;
import rummikub.network.Protocol;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class Server implements ServerProtocol,Runnable{
    private ServerSocket serverSocket;
    private List<ClientHandler> clients;
    private GameManager gameManager;
    private final String SERVER_FEATURES = "";
    private boolean gameStarted = false;
    private PlayerController playerController;
    private Player currentPlayer;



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
    public Server(int port) {
        try {
            serverSocket = new ServerSocket(port);
            this.clients = new ArrayList<>();
            List<Player> players = clients.stream()
                    .map(ClientHandler::getPlayer)
                    .collect(Collectors.toList());
            this.gameManager = new GameManager(new Game(players), new Board(),new Deck(),players);
            System.out.println("Server started on port: "+port);
        }catch (IOException e){
            System.out.println("Error starting server: " + e.getMessage());
        }
    }
    public GameManager getGameManager() {
        return this.gameManager;
    }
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
                    System.out.println("Client message: "+message);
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
                            ClientHandler clientHandler = new ClientHandler(clientSocket, this, clientName);
                            Player player = new HumanPlayer(clientName);
                            gameManager.addPlayer(player);
                            synchronized (clients){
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
                }finally {
                    if(!clientAccepted) {
                        clientSocket.close();
                        tempIn.close();
                        tempOut.close();
                    }
                }
            }
        }catch (IOException e){
            System.out.println("Error accepting client connection: " +e.getMessage());
        }
    }
    public void removeClient(ClientHandler clientHandler){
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
        if(!Protocol.isValidName(playerName) || clients.stream().anyMatch(clientHandler -> clientHandler.getClientName().equals(playerName))) {
            return Protocol.SERVER_ERROR + Protocol.COMMAND_SEPARATOR + Protocol.ERROR_INVALID_NAME;
        }
        String playerNames = clients.stream().map(ClientHandler::getClientName).collect(Collectors.joining(Protocol.LIST_SEPARATOR));
        if(!playerNames.isEmpty()){
            playerNames+=Protocol.LIST_SEPARATOR;
        }
        playerNames+=playerName;
        return doHello(playerNames,features);
    }

    /**
     * Handles the READY command sent by a client indicating they are ready to start a game.
     * Starts a game if all players are ready.
     */
    private List<Player> readyPlayers = Collections.synchronizedList(new ArrayList<>());
    ArrayList<Player> players = new ArrayList<>();
    private AtomicInteger readyCount = new AtomicInteger(0);



    @Override
    public String handleReady() {
        String clientName = Thread.currentThread().getName();
        System.out.println("Handling READY for: " + clientName);

        Player player = getPlayerByName(clientName);
        if (player == null) {
            System.out.println("No player found for: " + clientName);
            return null;
        }

        synchronized (readyPlayers) {
            if (!readyPlayers.contains(player)) {
                readyPlayers.add(player);
                System.out.println(clientName + " marked as ready. Total ready: " + readyPlayers.size());
            } else {
                System.out.println(clientName + " is already marked as ready.");
            }
            if (readyCount.incrementAndGet() == clients.size()) {
                System.out.println("All clients are ready. Starting game...");
                doStart();
            } else {
                System.out.println("Ready count: " + readyCount.get() + ", Client size: " + clients.size());
            }
        }
        return null;
    }

    public boolean isGameStarted() {
        return gameStarted;
    }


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
    public String handleMoves(String moveList) {
        System.out.println("Received moveList: " + moveList);

        if (moveList.equals("[]")) {
            Player currentPlayer = gameManager.getPlayers().get(gameManager.currentPlayerIndex);
            System.out.println(currentPlayer.getName() + " is drawing a tile.");
            gameManager.getPlayerController().drawTile(currentPlayer,getGameManager().getGame.getDeck());
        }
        return Protocol.SERVER_HAND + Protocol.COMMAND_SEPARATOR + currentPlayer.getHand().toString();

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
    @Override
    public String handlePlayAgain(String response) {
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
        return Protocol.SERVER_HELLO+Protocol.COMMAND_SEPARATOR+players+Protocol.COMMAND_SEPARATOR+features;
    }

    /**
     * Broadcasts the WELCOME command to inform all clients about a new player that joined the server.
     *
     * @param playerName The name of the player that joined the server.
     */
    @Override
    public synchronized void doWelcome(String playerName) {
        String message = Protocol.SERVER_WELCOME+Protocol.COMMAND_SEPARATOR+playerName;
        for(ClientHandler clientHandler:clients) {
            clientHandler.sendResponse(message);
        }
    }

    /**
     * Broadcasts the START command indicating that all players are ready and the game is starting.
     */
    @Override
    public void doStart() {
        System.out.println("Starting the game with " + readyPlayers.size() + " players...");
        gameManager.getGame.setupGame();
        readyPlayers.clear();
        readyCount.set(0);
        gameStarted = true;

        for (ClientHandler clientHandler : clients) {
            clientHandler.sendResponse(Protocol.SERVER_START);
        }
        Player firstPlayer = gameManager.getPlayers().get(gameManager.currentPlayerIndex);
        System.out.println("First turn for: " + firstPlayer.getName());
        doTurn(firstPlayer.getName());
    }

    /**
     * Sends the HAND command to provide the client with their hand of tiles.
     *
     * @param handData The tiles in the player's hand.
     */
   @Override
public String doHand(String handData) {
    return handData;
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
            clientHandler.sendResponse(Protocol.SERVER_TURN + Protocol.COMMAND_SEPARATOR + playerName);
        }
    }

    public synchronized void advanceTurn() {
        gameManager.moveToNextPlayer();
        Player nextPlayer = gameManager.getPlayers().get(gameManager.currentPlayerIndex);
        doTurn(nextPlayer.getName());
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

    }

    /**
     * Broadcasts the ROUND command to inform all players with the scores after a round ends.
     *
     * @param playerScores The scores of all players in the game.
     */
    @Override
    public void doRound(String playerScores) {

    }

    /**
     * Broadcasts the ENDGAME command to inform all players of the winner when the game ends.
     *
     * @param winner The name of the player who won.
     */
    @Override
    public void doEndGame(String winner) {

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
    public String doInvalid(String code) {
        return null;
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
