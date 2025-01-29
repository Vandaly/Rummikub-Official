package rummikub.game.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    public void addTileToHand(Tile tile) {
        if (tile != null) {
            hand.addTile(tile);
        }
    }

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

    public boolean isComputerPlayer() {
        return false;
    }

    public boolean hasWon() {
        return hand.isEmpty();
    }

    public abstract boolean playSet(Set set, Board board);

    /**
     * Replaces a Joker on the board with a tile from the player's rack.
     * @param joker The Joker to replace on the board.
     * @param replacementTile The tile from the player's rack to replace the Joker.
     * @param board The game board where the replacement takes place.
     * @return true if the replacement was successful, false otherwise.
     */


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return Objects.equals(name, player.name); // Compare names for equality
    }

    @Override
    public int hashCode() {
        return Objects.hash(name); // Generate hash based on the name
    }

}
