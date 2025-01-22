package rummikub.server;

import java.util.List;

/**
 * Defines the server-side protocol for communication with the clients
 * in the Rummikub game.
 */
public interface ServerProtocol {

    /**
     * Sends a HELLO message to the client.
     *
     * @param players  The names of all players currently connected to the server.
     * @param features The features available on the server.
     */
    void hello(String players, String features);

    /**
     * Sends a WELCOME message to all clients when a new player joins.
     *
     * @param player The name of the newly joined player.
     */
    void welcome(String player);

    /**
     * Broadcasts that the game is starting.
     */
    void start();

    /**
     * Sends the initial hand of tiles to the client.
     *
     * @param handData The list of tiles in the player's hand.
     */
    void hand(List<String> handData);

    /**
     * Broadcasts the player whose turn it is.
     *
     * @param player The name of the player taking their turn.
     */
    void turn(String player);

    /**
     * Broadcasts the current state of the board.
     *
     * @param boardData The serialized board state.
     * @param name      The name of the player who just finished their turn.
     * @param history   The list of moves made during the turn.
     */
    void board(String boardData, String name, String history);

    /**
     * Broadcasts the scores of all players after a round ends.
     *
     * @param playerScores The list of players and their respective scores.
     */
    void round(List<String> playerScores);

    /**
     * Broadcasts the winner of the game.
     *
     * @param winner The name of the winning player.
     */
    void endGame(String winner);

    /**
     * Notifies all clients of a timeout for a specific player.
     *
     * @param player The name of the player who timed out.
     */
    void timeout(String player);

    /**
     * Sends an invalid command error to the client.
     *
     * @param code The error code.
     */
    void invalid(int code);

    /**
     * Sends a general error message to the client.
     *
     * @param code The error code.
     */
    void error(int code);

    /**
     * Notifies all clients that a player has disconnected.
     *
     * @param playerName The name of the disconnected player.
     */
    void disconnected(String playerName);

    // Optional Commands for Enhanced Features

    /**
     * Sends a chat message from one player to another or broadcasts it.
     *
     * @param sender  The name of the sender.
     * @param message The message content.
     */
    void chat(String sender, String message);

    /**
     * Sends a list of all lobbies on the server to the client.
     */
    void lobbyInfo();

    /**
     * Notifies players in the lobby about a join or leave event.
     *
     * @param username The name of the player who joined or left.
     * @param action   The action taken ("JOIN" or "LEAVE").
     */
    void lobbyNotify(String username, String action);
}
