package rummikub.network.server;

import java.util.List;

/**
 * Defines the server-side protocol for communication with the clients
 * in the Rummikub game.
 */
public interface ServerProtocol {
    /**
     * Handles the HELLO command sent by the client to start a connection
     * @param playerName The name of the player trying to connect.
     * @param features The features supported by the client.
     */
    String handleHello(String playerName,String features);

    /**
     * Handles the READY command sent by a client indicating they are ready to start a game.
     * Starts a game if all players are ready.
     */
    String handleReady();
    /**
     * Handles the MOVES command sent by a client with their list of actions.
     * @param moveList The list of moves made by the player in their turn.
     */
    String handleMoves(String moveList);

    /**
     * Handles the BOARD command sent by a client to request the current board state.
     */
    String handleBoardRequest();

    /**
     * Handles the HAND command sent by a client to request the player's current hand.
     */
    String handleHandRequest();

    /**
     * Handles the PLAYAGAIN command sent by a client indicating they want start a new game or not.
     * @param response The client's response ("YES" or "NO").
     */
    String handlePlayAgain(String response);

    /**
     * Handles the DISCONNECT command sent by a client to disconnect from the server.
     */
    String handleDisconnect();

    /**
     * Sends the HELLO response to the client after a successful handshake.
     * @param players The names of all players currently connected to the server.
     * @param features The features that are supported by both the client and the server.
     */
    String doHello(String players,String features);

    /**
     * Broadcasts the WELCOME command to inform all clients about a new player that joined the server.
     * @param playerName The name of the player that joined the server.
     */
   void doWelcome(String playerName);

    /**
     * Broadcasts the START command indicating that all players are ready and the game is starting.
     */
    void doStart();

    /**
     * Sends the HAND command to provide the client with their hand of tiles.
     * @param handData The tiles in the player's hand.
     */
    String doHand(String handData);

    /**
     * Broadcasts the TURN command to inform all players whose turn it is now.
     * @param playerName The name of the player whose turn it is.
     */
    void doTurn(String playerName);

    /**
     * Broadcasts the BOARD command to inform all players about the current board's state.
     * @param boardData The list of tiles on the board.
     * @param playerName The name of the player that finished their turn.
     * @param movesHistory The moves made by the player that finished their turn.
     */
    void doBoard(String boardData,String playerName,String movesHistory);

    /**
     * Broadcasts the ROUND command to inform all players with the scores after a round ends.
     * @param playerScores The scores of all players in the game.
     */
    void doRound(String playerScores);

    /**
     * Broadcasts the ENDGAME command to inform all players of the winner when the game ends.
     * @param winner The name of the player who won.
     */
    void doEndGame(String winner);

    /**
     * Sends the TimeOut command to inform players about a player who timed-out.
     * @param playerName The name of the player that timed-out.
     */
    String doTimeOut(String playerName);

    /**
     * Sends the INVALID command to inform a client about an invalid move or action.
     * @param code The invalid command error code.
     */
    String doInvalid(String code);

    /**
     * Sends the ERROR command to inform a client about an error.
     * @param code The error code.
     */
    String doError(String code);

    /**
     * Broadcasts the DISCONNECTED command to inform all players about a player that disconnected.
     * @param playerName The name of the player that disconnected.
     */
    void doDisconnected(String playerName);


//    /**
//     * Sends a HELLO message to the client.
//     *
//     * @param players  The names of all players currently connected to the server.
//     * @param features The features available on the server.
//     */
//    void hello(String players, String features);
//
//    /**
//     * Sends a WELCOME message to all clients when a new player joins.
//     *
//     * @param player The name of the newly joined player.
//     */
//    void welcome(String player);
//
//    /**
//     * Broadcasts that the game is starting.
//     */
//    void start();
//
//    /**
//     * Sends the initial hand of tiles to the client.
//     *
//     * @param handData The list of tiles in the player's hand.
//     */
//    void hand(List<String> handData);
//
//    /**
//     * Broadcasts the player whose turn it is.
//     *
//     * @param player The name of the player taking their turn.
//     */
//    void turn(String player);
//
//    /**
//     * Broadcasts the current state of the board.
//     *
//     * @param boardData The serialized board state.
//     * @param name      The name of the player who just finished their turn.
//     * @param history   The list of moves made during the turn.
//     */
//    void board(String boardData, String name, String history);
//
//    /**
//     * Broadcasts the scores of all players after a round ends.
//     *
//     * @param playerScores The list of players and their respective scores.
//     */
//    void round(List<String> playerScores);
//
//    /**
//     * Broadcasts the winner of the game.
//     *
//     * @param winner The name of the winning player.
//     */
//    void endGame(String winner);
//
//    /**
//     * Notifies all clients of a timeout for a specific player.
//     *
//     * @param player The name of the player who timed out.
//     */
//    void timeout(String player);
//
//    /**
//     * Sends an invalid command error to the client.
//     *
//     * @param code The error code.
//     */
//    void invalid(int code);
//
//    /**
//     * Sends a general error message to the client.
//     *
//     * @param code The error code.
//     */
//    void error(int code);
//
//    /**
//     * Notifies all clients that a player has disconnected.
//     *
//     * @param playerName The name of the disconnected player.
//     */
//    void disconnected(String playerName);
//
//    // Optional Commands for Enhanced Features
//
//    /**
//     * Sends a chat message from one player to another or broadcasts it.
//     *
//     * @param sender  The name of the sender.
//     * @param message The message content.
//     */
//    void chat(String sender, String message);
//
//    /**
//     * Sends a list of all lobbies on the server to the client.
//     */
//    void lobbyInfo();
//
//    /**
//     * Notifies players in the lobby about a join or leave event.
//     *
//     * @param username The name of the player who joined or left.
//     * @param action   The action taken ("JOIN" or "LEAVE").
//     */
//    void lobbyNotify(String username, String action);
}
