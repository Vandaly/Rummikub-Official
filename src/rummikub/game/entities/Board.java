package rummikub.game.entities;

import java.util.ArrayList;
import java.util.List;

public class Board {
    private List<Set> sets;

    public Board() {
        sets = new ArrayList<>();
    }

    public void addSet(Set set) {
    }

    public List<Set> getSets() {
        return sets;
    }
}
