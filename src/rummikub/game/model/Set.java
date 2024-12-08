package rummikub.game.model;

import java.util.ArrayList;
import java.util.List;

public class Set {
    private List<Tile> tiles;

    public Set(ArrayList<Tile> tiles) {
        this.tiles = tiles;
    }

    public boolean isValidSet() {
        return false;
    }

    public void addTile(Tile tile) {
        tiles.add(tile);
    }
    public void removeTile(Tile tile){}
}
