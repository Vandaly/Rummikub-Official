package rummikub.game.model;

import java.util.ArrayList;
import java.util.List;

public abstract class Player {
    protected Hand hand;
    protected final String name;
    private int score;
    private boolean hasPlayedInitialMeld;

    public Player(String name) {
        this.name = name;
        this.hand = new Hand(new ArrayList<>());
        this.score = 0;
        this.hasPlayedInitialMeld = false;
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

    public boolean hasPlayedInitialMeld() {
        return hasPlayedInitialMeld;
    }

    public void setPlayedInitialMeld(boolean hasPlayed) {
        this.hasPlayedInitialMeld = hasPlayed;
    }

    public void drawTile(Tile tile) {
        if (tile != null) {
            hand.addTile(tile);
        }
    }

    public boolean hasTile(Tile tile) {
        return hand.contains(tile);
    }

    public boolean removeTileFromRack(Tile tile) {
        return hand.removeTile(tile);
    }

    public void useTileFromRack(Tile tile) {
        if (hasTile(tile)) {
            removeTileFromRack(tile);
        }
    }

    public void calculateScore(List<Player> players, Player winner, int jokerPenalty) {
        int totalScore = 0;

        for (Player player : players) {
            if (player != winner) {
                int penalty = player.hand.jokerCount() * jokerPenalty;  // Assume jokerCount() returns the number of Jokers
                penalty += player.hand.tileCount();  // Assume tileCount() returns the sum of all tile values
                player.score -= penalty;
                totalScore += penalty;
            }
        }

        winner.score += totalScore;
    }

    public boolean isComputerPlayer() {
        return false;
    }

    public boolean hasWon() {
        return hand.isEmpty();
    }

    public abstract boolean playTile(Tile tile, Board board);

    /**
     * Replaces a Joker on the board with a tile from the player's rack.
     * @param joker The Joker to replace on the board.
     * @param replacementTile The tile from the player's rack to replace the Joker.
     * @param board The game board where the replacement takes place.
     * @return true if the replacement was successful, false otherwise.
     */
    public boolean replaceJoker(Joker joker, Tile replacementTile, Board board) {
        if (hasTile(replacementTile) && board.replaceJoker(joker, replacementTile)) {
            useTileFromRack(replacementTile);
            return true;
        }
        return false;
    }
}
