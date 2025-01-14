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
        for (String color : colors) {
            for (int i = 1; i <= 13; i++) {
                tiles.add(new Tile(i, color));
                tiles.add(new Tile(i, color));
            }
        }

        tiles.add(new Joker());
        tiles.add(new Joker());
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
