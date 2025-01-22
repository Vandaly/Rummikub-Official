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
    public boolean isValidInitialMeld(List<Set> sets){
        int sum = 0;
        for(Set set:sets){
            for(Tile tile:set.getTiles()) {
                sum += !(tile instanceof Joker) ? tile.getNumber() : ((Joker) tile).getPlaceHolders().get(0).getNumber();
            }
        }
        if (sum < 30){
            System.out.println("Invalid set: Initial meld needs to have a total of 30");
            return false;
        }
        return sets.stream().allMatch(Set::isValid);
    }

    public void setSets(List<Set> sets) {
        this.sets = new ArrayList<>(sets);
    }

    public boolean isValid() {
        return sets.stream().allMatch(Set::isValid);
    }


    public boolean addNewSet(List<Set> newSets, Player player) {
        if (!player.hasPlayedInitialMeld()){
            if (!isValidInitialMeld(newSets)){
                return false;
            }
            player.setPlayedInitialMeld(true);
        }
        for(Set set:newSets) {
            if (!set.isValid()) {
                System.out.println("Invalid set: " + set.getTiles());
                return false;
            }
            sets.add(set);
        }
        return true;
    }




}
