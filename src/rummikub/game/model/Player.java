package rummikub.game.model;

public abstract class Player {
    protected String name;
    protected Hand hand;

    public Player(String name) {
        this.name = name;
        this.hand = new Hand();
    }

    public Hand getHand() {
        return hand;
    }

    public String getName() {
        return name;
    }

    public boolean hasWon() {
        // Winning condition: hand is empty
        return hand.isEmpty();
    }

    public abstract void takeTurn(Board board);
}
