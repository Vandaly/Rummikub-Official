package rummikub.game.model;

import java.util.ArrayList;

/**
 * Represents a human player in the Rummikub game.
 * A human player has a hand containing tiles and can attempt to play sets on the board.
 */
public class HumanPlayer extends Player {
    private Hand hand;
    private ArrayList<Tile> tiles;

    /**
     * Constructs a new HumanPlayer with a given name.
     * Initializes an empty hand for the player.
     *
     * @param name The name of the player.
     */
    public HumanPlayer(String name) {
        super(name);
        this.tiles = new ArrayList<>();
        this.hand = new Hand(tiles);
    }

    /**
     * Gets the player's hand containing their tiles.
     *
     * @return The hand of the player.
     */
    public Hand getHand() {
        return hand;
    }

    /**
     * Attempts to play a set on the board.
     * This method should be implemented with the logic for playing a valid set.
     *
     * @param set   The set of tiles the player wants to play.
     * @param board The game board where the set will be placed.
     * @return false because player is a human player.
     */
    @Override
    public boolean playSet(Set set, Board board) {
        return false;
    }
}
