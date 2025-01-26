package rummikub.network.client;

/**
 * Defines the client-side protocol for communication with the server
 * in the Rummikub game.
 */
public interface ClientProtocol {

    /**
     * Handles the hello command from the server, which include the list of players currently connect and supported features.
     * @param players List of players currently connected.
     * @param features The features supported by the client.
     */
    void handleHello(String players, String features);

    /**
     * Handles the WELCOME broadcast when a new player joins the server.
     * @param playerName The name of the player who joined.
     */
    void handleWelcome(String playerName);

    /**
     * Handles the START broadcast when the game starts.
     */
    void handleStart();

    /**
     * Handles the HAND command providing the players tiles in hand.
     * @param handData The tiles in the player hand as String.
     */
    void handleHand(String handData);

    /**
     * Handles the TURN broadcast announcing whose turn it is.
     * @param playerName The name of the player whose turn it is.
     */
    void handleTurn(String playerName);

    /**
     * Handles the BOARD broadcast updating board state and latest player's moves.
     * @param boardData The current tiles on the board formatted as a String.
     * @param playerName The name of the player who finished their turn.
     * @param movesHistory The moves of the player that finished their turn.
     */
    void handleBoard(String boardData,String playerName,String movesHistory);

    /**
     * Handles the ROUND broadcast providing player scores at the end of the round.
     * @param playerScores The scores of all players as a String.
     */
    void handleRound(String playerScores);

    /**
     * Handles the ENDGAME broadcast announcing the winner.
     * @param winner The name of the player who won the game.
     */
    void handleEndGame(String winner);

    /**
     * Handles the TIMEOUT command that informs the player that they timed-out.
     * @param playerName The name of the player that timed-out.
     */
    void handleTimeOut(String playerName);

    /**
     * Handles the INVALID command received when an invalid action is sent to the server.
     * @param code The code indicating the invalid action.
     */
    void handleInvalid(String code);

    /**
     * Handles the ERROR command received when an error occurs.
     * @param code The code indicating the error.
     */
    void handleError(String code);

    /**
     * Handles the DISCONNECTED broadcast informing players that a player has disconnected.
     * @param playerName The name of the player that disconnected.
     */
    void handleDisconnected(String playerName);

    /**
     * Sends the HELLO command to the server with player's name and supported features.
     * @param playerName The player's name.
     * @param features The supported features that the client supports.
     */
    void doHello(String playerName, String features);

    /**
     * Sends the READY command to the server that indicates that the player is ready to start the game
     */
    void doReady();

    /**
     * Sends the MOVES command to the server with the list of moves made by the player in their turn.
     * An empty list of moves indicate the player is drawing a tile.
     * @param moveList
     */
    void doMoves(String moveList);

    /**
     * Sends the BOARD command to the server to request the current state of the board.
     */
    void doBoard();

    /**
     * Sends the HAND command to the server to request the current hand of the player.
     */
    void doHand();

    /**
     * Sends the PLAYAGAIN command to the server indicating if a client wants to start a new game.
     * @param response "YES" to start a new game, "NO" otherwise.
     */
    void doPlayAgain(String response);

    /**
     * Sends the DISCONNECT command to the server to disconnect.
     */
    void doDisconnect();

//    /**
//     * Indicates that the client is ready to start the game.
//     */
//    void ready();
//
//    /**
//     * Sends the list of moves made during the turn to the server.
//     *
//     * @param moveList The serialized list of moves and actions.
//     */
//    void moves(String moveList);
//
//    /**
//     * Requests the current state of the board.
//     */
//    void requestBoard();
//
//    /**
//     * Requests the player's current hand.
//     */
//    void requestHand();
//
//    /**
//     * Sends a play-again response to the server.
//     *
//     * @param response The client's response (e.g., "YES" or "NO").
//     */
//    void playAgain(String response);
//
//    /**
//     * Sends a message to voluntarily disconnect from the server.
//     */
//    void disconnect();
//
//    // Optional Commands for Enhanced Features
//
//    /**
//     * Sends a chat message to another player or broadcasts it.
//     *
//     * @param receiver The name of the recipient player or '*' for broadcast.
//     * @param message  The message content.
//     */
//    void chat(String receiver, String message);
//
//    /**
//     * Requests the list of lobbies available on the server.
//     */
//    void getLobby();
//
//    /**
//     * Creates a new lobby on the server.
//     *
//     * @param lobbyName  The name of the lobby to create.
//     * @param maxPlayers The maximum number of players allowed in the lobby.
//     * @param twist      Whether the lobby uses a twist game mode.
//     */
//    void createLobby(String lobbyName, int maxPlayers, boolean twist);
//
//    /**
//     * Joins an existing lobby on the server.
//     *
//     * @param lobbyName The name of the lobby to join.
//     */
//    void joinLobby(String lobbyName);
//
//    /**
//     * Leaves the current lobby the client is part of.
//     */
//    void leaveLobby();
//
//    /**
//     * Starts the game for players in the lobby.
//     */
//    void lobbyStart();
}
