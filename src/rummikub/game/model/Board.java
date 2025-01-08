package rummikub.game.model;

import java.util.ArrayList;
import java.util.List;

public class Board {

    public boolean isValid() {
        return sets.stream().allMatch(Set::isValid);
    }

    private List<Set> sets;

    public Board() {
        this.sets = new ArrayList<>();
    }
    public List<Set> getSets() {
        return sets;
    }
    public void setSets(List<Set> sets) {
        this.sets = sets;
    }
    public List<Tile> removeTiles(List<Tile> tilesToRemove) {
        List<Tile> removedTiles = new ArrayList<>();

        for (Set set : sets) {
            List<Tile> tilesInSet = set.getTiles();

            for (Tile tile : tilesToRemove) {
                if (tilesInSet.contains(tile)) {
                    removedTiles.add(tile);
                    tilesInSet.remove(tile);
                }
            }
        }
        sets.removeIf(set -> set.getTiles().isEmpty());

        return removedTiles;
    }

    public boolean addNewSet(List<Tile> tiles) {
        Set newSet = new Set(tiles);

        if (!newSet.isValid()) {
            System.out.println("Invalid set: " + tiles);
            return false;
        }

        sets.add(newSet);
        return true;
    }

}
