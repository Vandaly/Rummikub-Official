package rummikub.game.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the deck of tiles in a Rummikub game.
 * The deck consists of 106 tiles, including two jokers.
 */
public class Deck {
    private List<Tile> tiles;

    /**
     * Constructs a new deck with all the Rummikub tiles.
     * Each numbered tile (1-13) appears twice in each of the four colors: RED, BLUE, YELLOW, and BLACK.
     * The deck also includes two Joker tiles.
     */
    public Deck() {
        tiles = new ArrayList<>();
        String[] colors = {"RED", "BLUE", "YELLOW", "BLACK"};

        // Adding two of each tile for each color
        for (String color : colors) {
            for (int i = 1; i <= 13; i++) {
                tiles.add(new Tile(i, color));
                tiles.add(new Tile(i, color));
            }
        }

        // Adding two Joker tiles
        tiles.add(new Joker());
        tiles.add(new Joker());
    }

    /**
     * Shuffles the deck randomly.
     */
    public void shuffle() {
        Collections.shuffle(tiles);
    }

    /**
     * Draws a tile from the deck.
     * Removes and returns the top tile from the deck.
     *
     * @return The drawn {Tile}.
     * @throws IllegalStateException If the deck is empty.
     */
    public Tile drawTile() {
        if (tiles.isEmpty()) {
            throw new IllegalStateException("The deck is empty!");
        }
        return tiles.remove(0);
    }

    /**
     * Checks if the deck is empty.
     *
     * @return true if the deck has no tiles left, false otherwise.
     */
    public boolean isEmpty() {
        return tiles.isEmpty();
    }

    /**
     * Returns the number of remaining tiles in the deck.
     *
     * @return The number of tiles left in the deck.
     */
    public int size() {
        return tiles.size();
    }
}
