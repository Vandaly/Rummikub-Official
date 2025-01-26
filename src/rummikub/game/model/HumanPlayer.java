package rummikub.game.model;

import java.util.ArrayList;

public class HumanPlayer extends Player {
    private Hand hand;
    private ArrayList<Tile> tiles;

    public HumanPlayer(String name) {
        super(name);
        this.tiles = new ArrayList<>();
        this.hand = new Hand(tiles);
    }

    public Hand getHand() {
        return hand;
    }

    @Override
    public boolean playSet(Set set, Board board) {
        return false;
    }
}
