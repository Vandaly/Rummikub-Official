package rummikub.game.entities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {
    private List<Tile> tiles;

    public Deck() {
        tiles = new ArrayList<>();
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
