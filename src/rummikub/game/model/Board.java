package rummikub.game.model;

import java.util.ArrayList;
import java.util.List;

public class Board {
    private List<Set> sets;

    public Board() {
        sets = new ArrayList<>();
    }

    public void addSet(Set set) {
        sets.add(set);
    }

    public List<Set> getSets() {
        return sets;
    }
    public void addTileToSet(Tile tile, Set set) {
    }
    public void removeTileFromSet(Tile tile, Set set) {
    }
    public boolean validBoardSets(){
        return false;
    }

}
