package rummikub.game.model;

import java.util.ArrayList;
import java.util.List;

public abstract class Player {
    protected Hand hand;
    protected final String name;
    private int score;

    public Player(String name) {
        this.name = name;
        this.hand = new Hand(new ArrayList<>());
        this.score = 0;
    }

    public String getName() {
        return name;
    }

    public Hand getHand() {
        return hand;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    /**
     * Adds a tile to the player's hand.
     * @param tile The tile to be added.
     */
    public void drawTile(Tile tile){
        if (tile != null) {
            hand.addTile(tile);
        }
    }

    /**
     * Calculates the player's score based on the rules of Rummikub.
     * @param players The list of all players in the game.
     * @param winner The player who called "Rummikub!" or has the lowest rack value if no one can play.
     * @param jokerPenalty The penalty value for each joker left on a player's rack.
     */
    public void calculateScore(List<Player> players, Player winner, int jokerPenalty) {
        int totalScore = 0;

        for (Player player : players) {
            if (player != winner) {
                int penalty = player.hand.getTiles().stream()
                        .mapToInt(tile -> tile.isJoker() ? jokerPenalty : tile.getNumber())
                        .sum();
                player.score = score - penalty;
                totalScore = totalScore + penalty;
            }
        }

        winner.score += totalScore;
    }
    /**
     * Determines if the player is a computer-controlled player.
     * @return false by default; override in subclasses if necessary.
     */
    public boolean isComputerPlayer() {
        return false;
    }

    /**
     * Checks if the player has won by verifying if their hand is empty.
     * @return true if the hand is empty, false otherwise.
     */
    public boolean hasWon() {
        return hand.isEmpty();
    }

    /**
     * Attempts to play a tile on the board.
     * @param tile The tile to be played.
     * @param board The board on which the tile is to be played.
     * @return true if the tile was successfully played, false otherwise.
     */
    public abstract boolean playTile(Tile tile, Board board);
}
