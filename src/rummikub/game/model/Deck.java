package rummikub.game.model;

import rummikub.game.model.Tile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {
    private List<Tile> tiles;

    public Deck() {
        tiles = new ArrayList<>();
        String[] colors = {"RED", "BLUE", "YELLOW", "BLACK"};

        // Add 2 sets of tiles numbered 1 to 13 in each color
        for (String color : colors) {
            for (int i = 1; i <= 13; i++) {
                tiles.add(new Tile(i, color, false)); // First set
                tiles.add(new Tile(i, color, false)); // Second set
            }
        }

        // Add 2 jokers
        tiles.add(new Tile(0, "JOKER", true)); // Joker 1
        tiles.add(new Tile(0, "JOKER", true)); // Joker 2
    }

    public void shuffle() {
        Collections.shuffle(tiles);
    }

    public Tile drawTile() {
        if (tiles.isEmpty()) {
            throw new IllegalStateException("The deck is empty!");
        }
        return tiles.remove(0);
    }

    public boolean isEmpty() {
        return tiles.isEmpty();
    }

    public int size() {
        return tiles.size();
    }
}
