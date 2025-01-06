package rummikub.game.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {
    private List<Tile> tiles;

    public Deck() {
        this.tiles = new ArrayList<Tile>();
    }

    public void initialize() {
        String[] colors = {"RED", "BLUE", "YELLOW", "BLACK"};

        // Add regular tiles (1 to 13, in all colors, two copies each)
        for (String color : colors) {
            for (int number = 1; number <= 13; number++) {
                tiles.add(new Tile(number, color)); // First copy
                tiles.add(new Tile(number, color)); // Second copy
            }
        }

        // Add two joker tiles
        tiles.add(new Tile()); // Joker 1
        tiles.add(new Tile()); // Joker 2

        // Shuffle the deck
        shuffle();
    }

    public void shuffle() {
        Collections.shuffle(tiles);
    }

    public Tile drawTile() {
        return tiles.isEmpty() ? null : tiles.remove(0);
    }

    public boolean isEmpty() {
        return tiles.isEmpty();
    }

    @Override
    public String toString() {
        return "Deck contains " + tiles.size() + " tiles.";
    }
}
