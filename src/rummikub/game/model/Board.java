package rummikub.game.model;

import java.util.ArrayList;
import java.util.Collections;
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
        boolean validMelds = sets.stream().allMatch(Set::isValid);
        for(Set set:sets){
            for(Tile tile:set.getTiles()) {
                sum += !(tile instanceof Joker) ? tile.getNumber() : ((Joker) tile).getPlaceHolders().get(0).getNumber();
            }
        }
        if (sum < 30){
            System.out.println("Invalid set: Initial meld needs to have a total of 30");
            return false;
        }
        return validMelds;
    }

    public void setSets(List<Set> sets) {
        this.sets = new ArrayList<>(sets);
    }

    public boolean isValid() {
        return sets.stream().allMatch(Set::isValid);
    }

    public void addSets(List<Set> newSets) {
        for (Set set : newSets) {
            if (set.isRun(set.getTiles())) {
                set.getTiles().sort(Comparator.comparingInt(Tile::getNumber));
            }
            sets.add(set);
        }
    }
    public boolean addNewSet(List<Set> newSets, Player player) {
        if (!player.hasPlayedInitialMeld()){
            if (!isValidInitialMeld(newSets)){
                return false;
            }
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
    public boolean mergeSets(int firstSetIndex,int secondSetIndex){
        List<Tile> rightMergedTiles = new ArrayList<>(sets.get(firstSetIndex).getTiles());
        rightMergedTiles.addAll(sets.get(secondSetIndex).getTiles());
        Set rightMerge = new Set(rightMergedTiles);
        if(rightMerge.isValid()){
            sets.remove(secondSetIndex);
            sets.remove(firstSetIndex);
            sets.add(rightMerge);
            return true;
        }
        List<Tile> leftMergedTiles = new ArrayList<>(sets.get(firstSetIndex).getTiles());
        leftMergedTiles.addAll(0,sets.get(secondSetIndex).getTiles());
        Set leftMerge = new Set(leftMergedTiles);
        if(leftMerge.isValid()){
            sets.remove(firstSetIndex);
            sets.remove(secondSetIndex);
            sets.add(leftMerge);
            return true;
        }
        return false;
    }
    public String toProtocolFormat(){
        return sets.stream().map(Set::toProtocolFormat).collect(Collectors.joining(","));
    }
    public void removeSet(Set set){
        sets.remove(set);
    }




}
