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
        if (tiles.size() < 3) {
            System.out.println("Invalid run: Less than 3 tiles.");
            return false;
        }

        List<Tile> nonJokers = new ArrayList<>();
        int jokerCount = 0;

        for (Tile tile : tiles) {
            if (tile instanceof Joker) {
                jokerCount++;
            } else {
                nonJokers.add(tile);
            }
        }

        if (jokerCount > 1) {
            System.out.println("Invalid run: More than one Joker.");
            return false;
        }

        if (nonJokers.isEmpty()) {
            System.out.println("Invalid run: All tiles are Jokers.");
            return false;
        }

        String color = nonJokers.get(0).getColor();
        if (nonJokers.stream().anyMatch(tile -> !tile.getColor().equals(color))) {
            System.out.println("Invalid run: Mixed colors.");
            return false;
        }

        nonJokers.sort(Comparator.comparingInt(Tile::getNumber));

        int requiredJokers = 0;
        for (int i = 0; i < nonJokers.size() - 1; i++) {
            int currentNumber = nonJokers.get(i).getNumber();
            int nextNumber = nonJokers.get(i + 1).getNumber();
            int gap = nextNumber - currentNumber - 1;

            if (gap > 0) {
                requiredJokers += gap;
            }
        }

        System.out.println("Non-Jokers: " + nonJokers);
        System.out.println("Required Jokers: " + requiredJokers + ", Available Jokers: " + jokerCount);

        return requiredJokers <= jokerCount;
    }


    public boolean isGroup(List<Tile> tiles) {
        if (tiles.size() < 3) {
            System.out.println("Invalid group: Less than 3 tiles.");
            return false;
        }

        List<Tile> nonJokers = new ArrayList<>();
        int jokerCount = 0;

        for (Tile tile : tiles) {
            if (tile instanceof Joker) {
                jokerCount++;
            } else {
                nonJokers.add(tile);
            }
        }

        if (jokerCount > 1) {
            System.out.println("Invalid group: More than one Joker.");
            return false;
        }

        if (nonJokers.isEmpty()) {
            System.out.println("Invalid group: All tiles are Jokers.");
            return false;
        }

        int number = nonJokers.get(0).getNumber();
        if (nonJokers.stream().anyMatch(tile -> tile.getNumber() != number)) {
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

        if (jokerCount == 0) {
            System.out.println("Valid group with no Jokers.");
            return true;
        }

        int uniqueColors = colors.size();
        if (uniqueColors + jokerCount <= 4) {
            System.out.println("Valid group with Joker completing the missing colors.");
            return true;
        }

        System.out.println("Invalid group: Jokers cannot complete the missing colors.");
        return false;
    }

    public boolean canAddTile(Tile tile) {
        if (tiles.isEmpty()) {
            return true; // Any tile can start a set.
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
