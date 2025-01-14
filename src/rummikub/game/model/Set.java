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

    public void addTile(Tile tile) {
        tiles.add(tile);
    }

    public void removeTile(Tile tile) {
        tiles.remove(tile);
    }

    public List<Tile> getTiles() {
        return tiles;
    }

    public boolean isValid() {
        if (tiles.size() < 3) {
            System.out.println("Set is invalid: Less than 3 tiles.");
            return false;
        }

        // Evaluate as a run first
        boolean validRun = isRun(tiles);
        if (validRun) {
            System.out.println("Set is a valid run.");
            return true;
        }

        // If not a run, evaluate as a group
        boolean validGroup = isGroup(tiles);
        if (validGroup) {
            System.out.println("Set is a valid group.");
            return true;
        }

        // Log a single invalid message if both fail
        System.out.println("Set is invalid: Not a run or group.");
        return false;
    }



    // Check if the set is a valid run (e.g., RED 3, RED 4, RED 5)
    private boolean isRun(List<Tile> tiles) {
    if (tiles.size() < 3) {
        System.out.println("Invalid run: Less than 3 tiles.");
        return false; // Runs must have at least 3 tiles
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
        return false; // Only one Joker is allowed in a run
    }

    if (nonJokers.isEmpty()) {
        System.out.println("Invalid run: All tiles are Jokers.");
        return false; // A run cannot consist entirely of Jokers
    }

    // Ensure all non-Jokers have the same color
    String color = nonJokers.get(0).getColor();
    if (nonJokers.stream().anyMatch(tile -> !tile.getColor().equals(color))) {
        System.out.println("Invalid run: Mixed colors.");
        return false; // All tiles in a run must have the same color
    }

    // Sort non-Jokers by their numbers
    nonJokers.sort(Comparator.comparingInt(Tile::getNumber));

    int requiredJokers = 0;
    for (int i = 0; i < nonJokers.size() - 1; i++) {
        int currentNumber = nonJokers.get(i).getNumber();
        int nextNumber = nonJokers.get(i + 1).getNumber();
        int gap = nextNumber - currentNumber - 1;

        if (gap > 0) {
            requiredJokers += gap; // Count gaps between numbers
        }
    }

    System.out.println("Non-Jokers: " + nonJokers);
    System.out.println("Required Jokers: " + requiredJokers + ", Available Jokers: " + jokerCount);

    return requiredJokers <= jokerCount; // Check if Jokers can fill the gaps
}




    // Check if the set is a valid group (e.g., RED 3, BLUE 3, GREEN 3)
   private boolean isGroup(List<Tile> tiles) {
    if (tiles.size() < 3) {
        System.out.println("Invalid group: Less than 3 tiles.");
        return false; // Groups must have at least 3 tiles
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
        return false; // Only one Joker is allowed in a group
    }

    if (nonJokers.isEmpty()) {
        System.out.println("Invalid group: All tiles are Jokers.");
        return false; // A group cannot consist entirely of Jokers
    }

    // Validate that all non-Jokers have the same number
    int number = nonJokers.get(0).getNumber();
    if (nonJokers.stream().anyMatch(tile -> tile.getNumber() != number)) {
        System.out.println("Invalid group: Numbers do not match.");
        return false; // All tiles in a group must have the same number
    }

    // Ensure all non-Jokers have unique colors
    java.util.Set<String> colors = new java.util.HashSet<>();
    for (Tile tile : nonJokers) {
        if (!colors.add(tile.getColor())) { // Duplicate color detected
            System.out.println("Invalid group: Duplicate color detected - " + tile.getColor());
            return false; // Groups must have unique colors
        }
    }

    // If no Jokers are present, the group is valid if conditions are met
    if (jokerCount == 0) {
        System.out.println("Valid group with no Jokers.");
        return true;
    }

    // With one Joker, validate if it can complete the group
    int uniqueColors = colors.size();
    if (uniqueColors + jokerCount <= 4) {
        System.out.println("Valid group with Joker completing the missing colors.");
        return true;
    }

    System.out.println("Invalid group: Jokers cannot complete the missing colors.");
    return false;
}





    @Override
    public String toString() {
        return "Set: " + tiles.toString();
    }
}
