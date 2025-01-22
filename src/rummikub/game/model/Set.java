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
            return true;
        }
        boolean validGroup = isGroup(tiles);
        if (validGroup) {
            System.out.println("Set is a valid group.");
            return true;
        }
        System.out.println("Set is invalid: Not a run or group.");
        return false;
    }
    public boolean isRun(List<Tile> tiles) {
        List<Tile> nonJokers = tiles.stream().filter(tile -> !(tile instanceof Joker)).toList();
        int jokerCount = (int) tiles.stream().filter(tile -> tile instanceof Joker).count();
        if (nonJokers.stream().anyMatch(tile -> !tile.getColor().equals(nonJokers.get(0).getColor()))) {
            System.out.println("Invalid run: Mixed colors.");
            return false;
        }
        for (int i = 0; i < nonJokers.size() - 1; i++) {
            int diff = nonJokers.get(i + 1).getNumber() - nonJokers.get(i).getNumber() - 1;
            if (diff > jokerCount) {
                System.out.println("Invalid run: not a sequence of numbers");
                return false;
            }
            jokerCount -= diff;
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
