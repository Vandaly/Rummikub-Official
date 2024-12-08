package rummikub.game.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {
    private List<Tile> tiles;

    public Deck() {
        this.tiles = new ArrayList<Tile>();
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
}
