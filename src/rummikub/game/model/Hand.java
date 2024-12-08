package rummikub.game.model;

import java.util.ArrayList;
import java.util.List;

public class Hand {
    private List<Tile> tiles;

    public Hand() {
        tiles = new ArrayList<>();
    }

    public void addTile(Tile tile) {
        tiles.add(tile);
    }

    public void removeTile(Tile tile) {
        tiles.remove(tile);
    }

    public List<Tile> getTiles() {
        return tiles;
    }

    public boolean isEmpty() {
        return tiles.isEmpty();
    }
}
