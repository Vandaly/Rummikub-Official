package rummikub.game.model;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents a set of tiles in the Rummikub game.
 * A set can either be a valid run (same color, consecutive numbers) or a valid group (same number, different colors).
 */
public class Set {
    private List<Tile> tiles;

    /**
     * Creates an empty set.
     */
    public Set() {
        this.tiles = new ArrayList<>();
    }

    /**
     * Creates a set with an initial list of tiles.
     *
     * @param initialTiles The initial tiles for the set.
     */
    public Set(List<Tile> initialTiles) {
        this.tiles = new ArrayList<>(initialTiles);
    }

    /**
     * Returns the tiles in the set.
     *
     * @return The list of tiles in this set.
     */
    public List<Tile> getTiles() {
        return tiles;
    }

    /**
     * Checks if the set is valid (either a valid run or a valid group).
     *
     * @return {@code true} if the set is valid, {@code false} otherwise.
     */
    public boolean isValid() {
//        System.out.println("The tiles being tested are: "+tiles);
        if (tiles.size() < 3) {
//            System.out.println("Set is invalid: Less than 3 tiles.");
//            System.out.println("Invalid less than 3: "+tiles);
            return false;
        }
        if(tiles.size() == 3 && tiles.stream().filter(tile -> tile instanceof Joker).count() == 2){
            return true;
        }
        this.assignJokerPlaceHolders();
//        System.out.println(this.getTiles().get(0).getColor()+ " "+this.getTiles().get(0).getNumber()+"\n"+this.getTiles().get(3).getColor()+" "+this.getTiles().get(3).getNumber());
        boolean validRun = isRun(tiles);
        if (validRun) {
//            System.out.println("Set is a valid run.");
//            System.out.println(tiles);
            return true;
        }
        boolean validGroup = isGroup(tiles);
        if (validGroup) {
//            System.out.println("Set is a valid group.");
//            System.out.println(tiles);
            return true;
        }
//        System.out.println("Set is invalid: Not a run or group.");
//        System.out.println("Invalid: "+tiles);
        return false;
    }

    /**
     * Checks if a set of tiles forms a valid run.
     *
     * @param tiles The list of tiles to check.
     * @return {@code true} if the tiles form a valid run, {@code false} otherwise.
     */
    public boolean isRun(List<Tile> tiles) {
        if(tiles.size() > 13){
            return false;
        }
        if (tiles.stream().anyMatch(tile -> !tile.getColor().equals(tiles.get(0).getColor()))) {
//            System.out.println("Invalid run: Mixed colors.");
            return false;
        }
        for (int i = 0; i < tiles.size() - 1; i++) {
            int diff = tiles.get(i + 1).getNumber() - tiles.get(i).getNumber() - 1;
            if (diff != 0) {
//                System.out.println("Invalid run: not a sequence of numbers");
                return false;
            }
        }
        return true;
    }

    /**
     * Checks if a set of tiles forms a valid group.
     *
     * @param tiles The list of tiles to check.
     * @return {@code true} if the tiles form a valid group, {@code false} otherwise.
     */
    public boolean isGroup(List<Tile> tiles) {
        if (tiles.size() > 4){
//            System.out.println("Invalid group: A group cannot have more than 4 tiles");
            return false;
        }
        List<Tile> nonJokers = tiles.stream().filter(tile -> !(tile instanceof Joker)).toList();
        if(tiles.stream().anyMatch(tile -> tile.getNumber() != tiles.get(0).getNumber())){
//            System.out.println("Invalid group: Numbers do not match.");
            return false;
        }
        java.util.Set<String> colors = new java.util.HashSet<>();
        for (Tile tile : tiles) {
            if (!colors.add(tile.getColor())) {
//                System.out.println("Invalid group: Duplicate color detected - " + tile.getColor());
                return false;
            }
        }
        return true;
    }

    /**
     * Splits the set into two sets at the given tile.
     *
     * @param tile The tile at which to split the set.
     * @return A list containing the two resulting sets.
     */
    public List<Set> splitSet(Tile tile){
        List<Tile> originalTiles = this.getTiles();
        int splitIndex = originalTiles.indexOf(tile);
        if(splitIndex == -1){
            System.out.println("Tile "+tile+" not found in the set");
            return List.of(this);
        }
        List<Tile> firstPart = originalTiles.subList(0,splitIndex);
        List<Tile> secondPart = originalTiles.subList(splitIndex,originalTiles.size());
        Set firstSet = new Set(firstPart);
        Set secondSet = new Set(secondPart);
        return List.of(firstSet,secondSet);
    }

    /**
     * Checks if a tile can be added to this set.
     *
     * @param tile The tile to check.
     * @return {@code true} if the tile can be added, {@code false} otherwise.
     */
    public boolean canAddTile(Tile tile) {
        if (tiles.isEmpty()) {
            return true;
        }

        if (isGroup(tiles)) {
            return canAddToGroup(tile);
        } else if (isRun(tiles)) {
            return canAddToRun(tile);
        }

        return false;
    }

    /**
     * Adds a tile to this set if valid.
     *
     * @param tile The tile to add.
     * @throws IllegalArgumentException if the tile cannot be added.
     */
    public void addTile(Tile tile) {
        if (canAddTile(tile)) {
            tiles.add(tile);

            tiles.sort(Comparator.comparingInt(Tile::getNumber));
        } else {
            throw new IllegalArgumentException("Tile cannot be added to this set.");
        }
    }

    /**
     * Checks if a tile can be added to a group set.
     *
     * @param tile The tile to check.
     * @return {@code true} if the tile can be added to the group, {@code false} otherwise.
     */
    private boolean canAddToGroup(Tile tile) {
        if (tiles.stream().anyMatch(t -> t.getColor().equals(tile.getColor()))) {
            return false;
        }
        return tile.getNumber() == tiles.get(0).getNumber();
    }

    /**
     * Assigns placeholder values for Joker tiles in the set.
     */
    public void assignJokerPlaceHolders(){
        for(int i = 0; i < this.tiles.size();i++){
            Tile currentTile = this.tiles.get(i);
            if(currentTile instanceof Joker){
                Joker joker = (Joker) currentTile;
                joker.clearPlaceHolders();
                joker.setPlaceHolders(determinePlaceHolder(i));
            }
        }
    }

    /**
     * Determines the placeholder tile(s) for a Joker at the given index within a set.
     * The placeholder is chosen based on the set type (group or run) and existing tiles.
     *
     * Preconditions:
     * - The set must contain at least one non-Joker tile.
     * - The jokerIndex must be a valid index within the set.
     *
     * Postconditions:
     * - Returns a list of placeholder tiles representing the Joker's value.
     * - If the set is too small to determine a placeholder, an empty list is returned.
     *
     * @param jokerIndex The index of the Joker in the set.
     * @return A list of placeholder tiles representing the Joker’s assigned value.
     */
    public List<Tile> determinePlaceHolder(int jokerIndex){
        List<Integer> nonJokerNumbers = this.tiles.stream().filter(tile -> !(tile instanceof Joker)).map(Tile::getNumber).toList();
        List<String> nonJokerColors = this.tiles.stream().filter(tile -> !(tile instanceof Joker)).map(Tile::getColor).toList();
        boolean isGroup = nonJokerNumbers.stream().allMatch(number -> number.equals(nonJokerNumbers.get(0)));
        List<String> availableColors = new ArrayList<>(List.of("RED","BLUE","YELLOW","BLACK").stream().filter(color -> !nonJokerColors.contains(color)).toList());
        if(availableColors.isEmpty()){
            availableColors.add("RED");
        }
        int setSize = this.tiles.size();
        List<Tile> tiles = switch (setSize){
            case 1,2 -> new ArrayList<>();
            default -> {
                Tile previousTile = jokerIndex > 0 ? this.tiles.get(jokerIndex-1):null;
                Tile nextTile = jokerIndex < this.tiles.size()-1 ? this.tiles.get(jokerIndex+1):null;
                List<Tile> placeHolders = new ArrayList<>();
                Tile placeHolder;
                if(previousTile != null){
                    placeHolder = isGroup ? new Tile(previousTile.getNumber(),availableColors.get(0)):new Tile(previousTile.getNumber()+1,previousTile.getColor());
                    placeHolders.add(placeHolder);
                } else{
                    if(nextTile instanceof Joker){
                        nextTile = this.tiles.get(jokerIndex+2);
                        placeHolder = isGroup ? new Tile(nextTile.getNumber(),availableColors.get(0)):new Tile(nextTile.getNumber()-2, nextTile.getColor());
                    } else {
                        placeHolder = isGroup ? new Tile(nextTile.getNumber(),availableColors.get(0)):new Tile(nextTile.getNumber()-1, nextTile.getColor());
                    }

                    placeHolders.add(placeHolder);
                }
                yield placeHolders;
            }
        };
        return tiles;
    }

    /**
     * Checks if the tile can be added to a run.
     */
    private boolean canAddToRun(Tile tile) {
        String color = tiles.get(0).getColor();
        if (!tile.getColor().equals(color)) {
            return false;
        }

        int min = tiles.get(0).getNumber();
        int max = tiles.get(tiles.size() - 1).getNumber();

        return tile.getNumber() == min - 1 || tile.getNumber() == max + 1;
    }
    public String toProtocolFormat(){
        return "["+tiles.stream().map(Tile::toProtocolFormat).collect(Collectors.joining(","))+"]";
    }

    @Override
    public String toString() {
        return "Set: " + tiles.toString();
    }
}
