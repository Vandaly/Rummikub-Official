package rummikub.game.model;

import java.util.ArrayList;

public abstract class Player {
    protected Hand hand;
    protected String name;
    private int score;

    public Player(String name) {
        this.name = name;
        this.hand = new Hand(new ArrayList<Tile>());
        this.score = 0;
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

    public String getName() {
        return name;
    }
    public void drawTile(Tile tile){}
    public void calculateScore(){}
    public boolean isComputerPlayer(){return false;}

    public boolean hasWon() {
        // Winning condition: hand is empty
        return hand.isEmpty();
    }

    public abstract boolean playTile(Tile tile, Board board);
}
