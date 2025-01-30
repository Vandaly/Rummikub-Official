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
            this.gameManager = null;
            this.currentPlayer = null;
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
//                            Player player = new HumanPlayer(clientName);
//                            gameManager.addPlayer(player);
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
    public void handleMoves(String moveList, ClientHandler clientHandler) {
        System.out.println("Received moveList: " + moveList);
        Player player = clientHandler.getPlayer();
        String[] moves = moveList.equals("[]") ? new String[] {"[]"}:moveList.substring(1,moveList.length()-1).split("\\],\\[");
        System.out.println(moves.toString());
        if(!validMovesFormat(moves)){
            doInvalid(Protocol.INVALID_UNKNOWN_COMMAND,clientHandler);
            return;
        }
        String response = gameManager.executeMoves(moves,player);
        if(response.equals("1")){
            doHand(clientHandler);
            doBoard(gameManager.getBoard().toProtocolFormat(),player.getName(),moveList);
            System.out.println(player.getName()+" successfully placed the tiles");
            System.out.println(gameManager.getBoard().getSets().toString());
            System.out.println(gameManager.getBoard().toProtocolFormat());
            advanceTurn();
        } else {
            System.out.println(gameManager.getBoard().toProtocolFormat());
            doInvalid(response,clientHandler);
        }
    }
    private boolean validMovesFormat(String[] moves){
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
    private boolean isValidTile(String tile){
        if((tile.length() < 2 && !tile.equals("J")) || tile.length() > 3){
            return false;
        }
        char color = tile.charAt(0);
        String value = tile.substring(1);
        if(color != 'R' && color != 'B' && color != 'Y' && color != 'b' && color != 'J'){
            return false;
        }
        if(color != 'J'){
            return isInteger(value) && Integer.parseInt(value) >= 1 && Integer.parseInt(value) <= 13;
        }
        return true;
    }
    private boolean isInteger(String number){
        try {
            Integer.parseInt(number);
            return true;
        } catch (NumberFormatException e){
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
        List<Player> players = clients.stream()
                .map(ClientHandler::getPlayer)
                .collect(Collectors.toList());
        Game game = new Game(players);
        game.setupGame();
        gameManager =  new GameManager(game, new Board(),new Deck(),players);
        readyPlayers.clear();
        readyCount.set(0);
        gameStarted = true;

        for (ClientHandler clientHandler : clients) {
            clientHandler.sendResponse(Protocol.SERVER_START);
            doHand(clientHandler);
        }
        Player firstPlayer = gameManager.getPlayers().get(gameManager.currentPlayerIndex);
        System.out.println("First turn for: " + firstPlayer.getName());
        doTurn(firstPlayer.getName());
    }

    /**
     * Sends the HAND command to provide the client with their hand of tiles.
     *
     * The tiles in the player's hand.
     */
   @Override
public void doHand(ClientHandler clientHandler) {
    clientHandler.sendResponse(Protocol.SERVER_HAND+Protocol.COMMAND_SEPARATOR+clientHandler.getPlayer().getHand().toStringProtocolFormat());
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
            if(playerName.equals(clientHandler.getClientName())){
                doHand(clientHandler);
            }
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
        if(boardData.length() == 0){
            boardData = "[]";
        }
        for(ClientHandler clientHandler:clients){
            clientHandler.sendResponse(Protocol.SERVER_BOARD+Protocol.COMMAND_SEPARATOR+boardData+Protocol.COMMAND_SEPARATOR+playerName+Protocol.COMMAND_SEPARATOR+movesHistory);
        }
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
    public void doInvalid(String code,ClientHandler handler) {
        handler.sendResponse(Protocol.SERVER_INVALID+Protocol.COMMAND_SEPARATOR+code);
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
