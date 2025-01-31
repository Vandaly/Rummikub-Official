package rummikub.game.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents the game board, which consists of multiple sets of tiles.
 */
public class Board {
    private List<Set> sets;

    /**
     * Constructs a new Board with an empty list of sets.
     */
    public Board() {
        this.sets = new ArrayList<>();
    }

    /**
     * Gets the current sets on the board.
     *
     * @return a list of sets on the board.
     */
    public List<Set> getSets() {
        return sets;
    }

    /**
     * Checks if the initial meld is valid by ensuring all sets are valid
     * and the sum of tile values in the sets is at least 30.
     *
     * @param sets the sets to validate as an initial meld.
     * @return true if the initial meld is valid, false otherwise.
     */
    public boolean isValidInitialMeld(List<Set> sets) {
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

    /**
     * Sets the sets on the board.
     *
     * @param sets the list of sets to place on the board.
     */
    public void setSets(List<Set> sets) {
        this.sets = new ArrayList<>(sets);
    }

    /**
     * Checks if all sets on the board are valid.
     *
     * @return true if all sets are valid, false otherwise.
     */
    public boolean isValid() {
        return sets.stream().allMatch(Set::isValid);
    }

    /**
     * Adds a list of new sets to the board. If the set is a run, it will be sorted.
     *
     * @param newSets the sets to be added.
     */
    public void addSets(List<Set> newSets) {
        for (Set set : newSets) {
            if (set.isRun(set.getTiles())) {
                set.getTiles().sort(Comparator.comparingInt(Tile::getNumber));
            }
            sets.add(set);
        }
    }

    /**
     * Attempts to add new sets to the board. If the player has not played an initial meld,
     * it checks if the initial meld is valid.
     *
     * @param newSets the sets to add.
     * @param player  the player making the move.
     * @return true if the sets were successfully added, false otherwise.
     */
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

    /**
     * Merges two sets of tiles from the list of sets at the specified indices,
     * if the resulting merged set is valid according to the set's validation rules.
     * The method attempts to merge the sets in two possible orders:
     * - The first set followed by the second set.
     * - The second set followed by the first set.
     * If either merge results in a valid set, the sets are removed from the list
     * and replaced by the newly merged set.
     *
     * @param firstSetIndex  the index of the first set to merge.
     * @param secondSetIndex the index of the second set to merge.
     * @return true if the sets were successfully merged, false otherwise.
     */
    public boolean mergeSets(int firstSetIndex, int secondSetIndex) {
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

    /**
     * Converts the board into a protocol format string.
     *
     * @return a string representation of the board in protocol format.
     */
    public String toProtocolFormat() {
        return sets.stream().map(Set::toProtocolFormat).collect(Collectors.joining(","));
    }

    /**
     * Removes a specified set from the board.
     *
     * @param set the set to remove.
     */
    public void removeSet(Set set) {
        sets.remove(set);
    }

    public void clearBoard() {
        sets.clear(); // Assuming 'sets' is the list storing tile groups on the board
        System.out.println("Board has been cleared.");
    }

}
