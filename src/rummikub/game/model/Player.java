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
    public int getScore(){return this.score;}

    /**
     * Gets the player's current score.
     *
     * @return The player's score.
     */
    /**
     * Calculates the player's score based on the remaining tiles in their hand.
     * The score is the sum of all tile values left in the player's hand.
     *
     * @return The total score based on tile values.
     */
    public int calculateScore() {
        System.out.println("Calculating score for player: " + this.getName()); // Debugging output
        System.out.println("DEBUG: " + this.getName() + "'s hand contains: " + getHand().getTiles());
        if (getHand().getTiles().isEmpty()) {
            System.out.println(this.getName() + "'s hand is EMPTY!");
            return 0;
        }
        for (Tile tile : getHand().getTiles()) {
            System.out.println("Tile: " + tile + ", Value: " + tile.getNumber());  // Debugging output
            if (tile instanceof Joker) {
                score += 30;
            } else {
                score += tile.getNumber();
            }
        }
        System.out.println("Final score for " + this.getName() + ": " + score);
        return score;
    }



    /**
     * Sets the player's score.
     *
     * @param score The new score.
     */

    public void setScore(int score) {
        System.out.println("Setting score for " + this.getName() + " to: " + score);
        this.score += score;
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
     * Calculates and updates the final scores for all players at the end of the game.
     * The winner gains points equal to the total penalties of all other players,
     * while each losing player receives a penalty based on their remaining tiles.
     * Jokers carry an additional penalty specified by the given joker penalty value.
     *
     * @param players      The list of all players participating in the game.
     * @param winner       The player who has won the game.
     * @param jokerPenalty The number of penalty points assigned to each Joker in a player's hand.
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
    public void setHand(Hand newHand) {
        this.hand = newHand;
    }

}
