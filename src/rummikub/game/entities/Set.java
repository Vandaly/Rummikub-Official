package rummikub.game.entities;

import java.util.ArrayList;
import java.util.List;

public class Set {
    private List<Tile> tiles;

    public Set() {
        tiles = new ArrayList<>();
    }

    public boolean isValid() {
        return false;
    }

    public void addTile(Tile tile) {
        tiles.add(tile);
    }
}
