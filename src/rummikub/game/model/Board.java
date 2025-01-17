package rummikub.game.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Board {
    private List<Set> sets;

    public Board() {
        this.sets = new ArrayList<>();
    }

    public List<Set> getSets() {
        return new ArrayList<>(sets);
    }

    public void setSets(List<Set> sets) {
        this.sets = new ArrayList<>(sets);
    }

    public boolean isValid() {
        return sets.stream().allMatch(Set::isValid);
    }


    public boolean addNewSet(List<Tile> tiles) {
        Set newSet = new Set(tiles);

        if (!newSet.isValid()) {
            System.out.println("Invalid set: " + tiles);
            return false;
        }

        // No more placeholder logic here - GameManager handles it
        sets.add(newSet);
        return true;
    }




}
