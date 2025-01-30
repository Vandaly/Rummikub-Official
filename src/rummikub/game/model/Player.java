package rummikub.game.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a player in the Rummikub game.
 * This class is an abstract base for both human and computer players.
 */
public abstract class Player {
    protected Hand hand;
    protected final String name;
    private int score;
    private boolean hasPlayedInitialMeld;

    /**
     * Constructs a player with a given name.
     *
     * @param name The name of the player.
     */
    public Player(String name) {
        this.name = name;
        this.hand = new Hand(new ArrayList<>());
        this.score = 0;
        this.hasPlayedInitialMeld = false;
    }

    /**
     * Gets the name of the player.
     *
     * @return The player's name.
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the player's hand.
     *
     * @return The player's hand.
     */
    public Hand getHand() {
        return hand;
    }

    /**
     * Gets the player's current score.
     *
     * @return The player's score.
     */
    public int getScore() {
        return score;
    }

    /**
     * Sets the player's score.
     *
     * @param score The new score.
     */
    public void setScore(int score) {
        this.score = score;
    }

    /**
     * Checks if the player has played their initial meld.
     *
     * @return {@code true} if the player has played their initial meld, {@code false} otherwise.
     */
    public boolean hasPlayedInitialMeld() {
        return hasPlayedInitialMeld;
    }

    /**
     * Sets whether the player has played their initial meld.
     *
     * @param hasPlayed {@code true} if the player has played their initial meld, {@code false} otherwise.
     */
    public void setPlayedInitialMeld(boolean hasPlayed) {
        this.hasPlayedInitialMeld = hasPlayed;
    }

    /**
     * Draws a tile and adds it to the player's hand.
     *
     * @param tile The tile to be drawn.
     */
    public void drawTile(Tile tile) {
        if (tile != null) {
            hand.addTile(tile);
        }
    }

    /**
     * Checks if the player has a specific tile in their hand.
     *
     * @param tile The tile to check.
     * @return {@code true} if the player has the tile, {@code false} otherwise.
     */
    public boolean hasTile(Tile tile) {
        return hand.contains(tile);
    }

    /**
     * Removes a tile from the player's hand.
     *
     * @param tile The tile to remove.
     * @return {@code true} if the tile was removed, {@code false} otherwise.
     */
    public boolean removeTileFromRack(Tile tile) {
        return hand.removeTile(tile);
    }

    /**
     * Uses (removes) a tile from the player's hand if they have it.
     *
     * @param tile The tile to use.
     */
    public void useTileFromRack(Tile tile) {
        if (hasTile(tile)) {
            removeTileFromRack(tile);
        }
    }

    /**
     * Adds a tile to the player's hand.
     *
     * @param tile The tile to add.
     */
    public void addTileToHand(Tile tile) {
        if (tile != null) {
            hand.addTile(tile);
        }
    }

    /**
     * Calculates and updates the score for all players at the end of the game.
     *
     * @param players      The list of players in the game.
     * @param winner       The winning player.
     * @param jokerPenalty The penalty points for Jokers.
     */
    public void calculateScore(List<Player> players, Player winner, int jokerPenalty) {
        int totalScore = 0;

        for (Player player : players) {
            if (player != winner) {
                int penalty = player.hand.jokerCount() * jokerPenalty;
                penalty += player.hand.tileCount();
                player.score -= penalty;
                totalScore += penalty;
            }
        }

        winner.score += totalScore;
    }

    /**
     * Checks if the player is a computer-controlled player.
     * This method should be overridden by subclasses.
     *
     * @return {@code true} if the player is a computer, {@code false} otherwise.
     */
    public boolean isComputerPlayer() {
        return false;
    }

    /**
     * Checks if the player has won the game by emptying their hand.
     *
     * @return {@code true} if the player has no tiles left, {@code false} otherwise.
     */
    public boolean hasWon() {
        return hand.isEmpty();
    }

    /**
     * Plays a set of tiles onto the board.
     * This method must be implemented by subclasses.
     *
     * @param set   The set of tiles to play.
     * @param board The game board.
     * @return {@code true} if the set was played successfully, {@code false} otherwise.
     */
    public abstract boolean playSet(Set set, Board board);

    /**
     * Replaces a Joker on the board with a tile from the player's hand.
     *
     * @param joker          The Joker to replace.
     * @param replacementTile The tile to use as a replacement.
     * @param board          The game board.
     * @return {@code true} if the replacement was successful, {@code false} otherwise.
     */

    /**
     * Checks if this player is equal to another object.
     * Players are considered equal if they have the same name.
     *
     * @param o The object to compare with.
     * @return {@code true} if the objects are equal, {@code false} otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return Objects.equals(name, player.name);
    }

    /**
     * Generates a hash code for the player based on their name.
     *
     * @return The hash code of the player.
     */
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
