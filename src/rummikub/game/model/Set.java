package rummikub.game.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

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
            System.out.println("Set is invalid: less than 3 tiles.");
            return false;
        }
        if (isRun(tiles)) {
            System.out.println("Set is a valid run.");
            return true;
        }
        if (isGroup(tiles)) {
            System.out.println("Set is a valid group.");
            return true;
        }
        System.out.println("Set is invalid: not a run or group.");
        return false;
    }


    // valid run RED 3, RED 4, RED 5
    private boolean isRun(List<Tile> tiles) {
        if (tiles.size() < 3) {
            return false;
        }

        List<Tile> nonJokers = new ArrayList<>();
        int jokerCount = 0;

        for (Tile tile : tiles) {
            if (tile.isJoker()) {
                jokerCount++;
            } else {
                nonJokers.add(tile);
            }
        }

        String color = nonJokers.get(0).getColor();
        if (nonJokers.stream().anyMatch(tile -> !tile.getColor().equals(color))) {
            return false;
        }

        Collections.sort(nonJokers, Comparator.comparingInt(Tile::getNumber));

        for (int i = 0; i < nonJokers.size() - 1; i++) {
            int currentNumber = nonJokers.get(i).getNumber();
            int nextNumber = nonJokers.get(i + 1).getNumber();
            int gap = nextNumber - currentNumber - 1;

            if (gap > 0) {
                if (jokerCount >= gap) {
                    jokerCount -= gap;
                } else {
                    return false;
                }
            }
        }

        return true;
    }


    // valid group RED 3, BLUE 3, GREEN 3
    private boolean isGroup(List<Tile> tiles) {
        if (tiles.size() < 3) {
            return false;
        }

        List<Tile> nonJokers = new ArrayList<>();
        int jokerCount = 0;

        for (Tile tile : tiles) {
            if (tile.isJoker()) {
                jokerCount++;
            } else {
                nonJokers.add(tile);
            }
        }

        int number = nonJokers.get(0).getNumber();
        if (nonJokers.stream().anyMatch(tile -> tile.getNumber() != number)) {
            return false;
        }

        List<String> colors = new ArrayList<>();
        for (Tile tile : nonJokers) {
            if (colors.contains(tile.getColor())) {
                if (jokerCount > 0) {
                    jokerCount--;
                } else {
                    return false;
                }
            } else {
                colors.add(tile.getColor());
            }
        }

        int missingColors = 3 - colors.size();
        return jokerCount >= missingColors;
    }


    @Override
    public String toString() {
        return "Set: " + tiles.toString();
    }
}
