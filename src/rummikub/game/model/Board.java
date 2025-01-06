package rummikub.game.model;

import java.util.ArrayList;
import java.util.List;

public class Board {
    public Board() {
        this.sets = new ArrayList<>(); // Initialize sets with an empty ArrayList
    }
    private List<Set> sets;

    public List<Set> getSets() {
        return sets;
    }

    public void setSets(List<Set> sets) {
        this.sets = sets;
    }

    public boolean isValid() {
        return sets.stream().allMatch(Set::isValid); // Validate all sets on the board
    }
}
