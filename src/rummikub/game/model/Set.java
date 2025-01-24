package rummikub.game.model;

import java.util.*;

public class Set {
    private List<Tile> tiles;

    public Set() {
        this.tiles = new ArrayList<>();
    }

    public Set(List<Tile> initialTiles) {
        this.tiles = new ArrayList<>(initialTiles);
    }

    public List<Tile> getTiles() {
        return tiles;
    }

    public boolean isValid() {
        if (tiles.size() < 3) {
            System.out.println("Set is invalid: Less than 3 tiles.");
            return false;
        }
        boolean validRun = isRun(tiles);
        if (validRun) {
            System.out.println("Set is a valid run.");
            System.out.println(tiles);
            return true;
        }
        boolean validGroup = isGroup(tiles);
        if (validGroup) {
            System.out.println("Set is a valid group.");
            System.out.println(tiles);
            return true;
        }
        System.out.println("Set is invalid: Not a run or group.");
        return false;
    }

  public boolean isRun(List<Tile> tiles) {
    List<Tile> nonJokers = tiles.stream().filter(tile -> !(tile instanceof Joker)).toList();
    int jokerCount = (int) tiles.stream().filter(tile -> tile instanceof Joker).count();

    if (nonJokers.isEmpty()) {
        System.out.println("Invalid run: Only Jokers present.");
        return false;
    }

    String firstColor = nonJokers.get(0).getColor();
    if (nonJokers.stream().anyMatch(tile -> !tile.getColor().equals(firstColor))) {
        System.out.println("Invalid run: Mixed colors.");
        return false;
    }

    List<Tile> sortedNonJokers = new ArrayList<>(nonJokers);
    sortedNonJokers.sort(Comparator.comparingInt(Tile::getNumber));

    for (int i = 0; i < sortedNonJokers.size() - 1; i++) {
        int currentNumber = sortedNonJokers.get(i).getNumber();
        int nextNumber = sortedNonJokers.get(i + 1).getNumber();

        if (currentNumber == nextNumber) {
            System.out.println("Invalid run: Duplicate numbers detected.");
            return false;
        }

        int gap = nextNumber - currentNumber - 1;
        if (gap > jokerCount) {
            System.out.println("Invalid run: Sequence gap cannot be filled by Jokers.");
            return false;
        }
        jokerCount -= gap;
    }


    return true;
}





    public boolean isGroup(List<Tile> tiles) {
        if (tiles.size() > 4){
            System.out.println("Invalid group: A group cannot have more than 4 tiles");
            return false;
        }
        List<Tile> nonJokers = tiles.stream().filter(tile -> !(tile instanceof Joker)).toList();
        if(nonJokers.stream().anyMatch(tile -> tile.getNumber() != nonJokers.get(0).getNumber())){
            System.out.println("Invalid group: Numbers do not match.");
            return false;
        }
        java.util.Set<String> colors = new java.util.HashSet<>();
        for (Tile tile : nonJokers) {
            if (!colors.add(tile.getColor())) {
                System.out.println("Invalid group: Duplicate color detected - " + tile.getColor());
                return false;
            }
        }
        return true;
    }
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

    public void addTile(Tile tile) {
        if (canAddTile(tile)) {
            tiles.add(tile);

            tiles.sort(Comparator.comparingInt(Tile::getNumber));
        } else {
            throw new IllegalArgumentException("Tile cannot be added to this set.");
        }
    }

    private boolean canAddToGroup(Tile tile) {
        if (tiles.stream().anyMatch(t -> t.getColor().equals(tile.getColor()))) {
            return false;
        }
        return tile.getNumber() == tiles.get(0).getNumber();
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

    @Override
    public String toString() {
        return "Set: " + tiles.toString();
    }
}
