package rummikub.client;

/**
 * Defines the client-side protocol for communication with the server
 * in the Rummikub game.
 */
public interface ClientProtocol {

    /**
     * Sends a HELLO message to the server.
     *
     * @param name     The name of the client.
     * @param features The features supported by the client.
     */
    void hello(String name, String features);

    /**
     * Indicates that the client is ready to start the game.
     */
    void ready();

    /**
     * Sends the list of moves made during the turn to the server.
     *
     * @param moveList The serialized list of moves and actions.
     */
    void moves(String moveList);

    /**
     * Requests the current state of the board.
     */
    void requestBoard();

    /**
     * Requests the player's current hand.
     */
    void requestHand();

    /**
     * Sends a play-again response to the server.
     *
     * @param response The client's response (e.g., "YES" or "NO").
     */
    void playAgain(String response);

    /**
     * Sends a message to voluntarily disconnect from the server.
     */
    void disconnect();

    // Optional Commands for Enhanced Features

    /**
     * Sends a chat message to another player or broadcasts it.
     *
     * @param receiver The name of the recipient player or '*' for broadcast.
     * @param message  The message content.
     */
    void chat(String receiver, String message);

    /**
     * Requests the list of lobbies available on the server.
     */
    void getLobby();

    /**
     * Creates a new lobby on the server.
     *
     * @param lobbyName  The name of the lobby to create.
     * @param maxPlayers The maximum number of players allowed in the lobby.
     * @param twist      Whether the lobby uses a twist game mode.
     */
    void createLobby(String lobbyName, int maxPlayers, boolean twist);

    /**
     * Joins an existing lobby on the server.
     *
     * @param lobbyName The name of the lobby to join.
     */
    void joinLobby(String lobbyName);

    /**
     * Leaves the current lobby the client is part of.
     */
    void leaveLobby();

    /**
     * Starts the game for players in the lobby.
     */
    void lobbyStart();
}
