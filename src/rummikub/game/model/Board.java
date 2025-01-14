package rummikub.game.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Board {
    private List<Set> sets;

    public Board() {
        this.sets = new ArrayList<>();
    }

    public List<Set> getSets() {
        return new ArrayList<>(sets);
    }

    public void setSets(List<Set> sets) {
        this.sets = new ArrayList<>(sets);
    }

    public boolean isValid() {
        return sets.stream().allMatch(Set::isValid);
    }

    public boolean replaceJoker(Joker joker, Tile replacementTile) {
    for (Set set : sets) {
        List<Tile> tiles = set.getTiles();
        int jokerIndex = tiles.indexOf(joker);
        if (jokerIndex != -1) {
            // Temporarily replace the Joker with the replacement tile
            tiles.set(jokerIndex, replacementTile);

            // Validate the set
            if (set.isValid()) {
                // Update the Joker's placeholder
                joker.clearPlaceHolder();
                System.out.println("Joker replaced successfully with " + replacementTile);
                return true;
            } else {
                // Revert if the replacement is invalid
                tiles.set(jokerIndex, joker);
                System.out.println("Replacement not valid, reverting changes.");
            }
            break;
        }
    }

    // Advanced logic: attempt to find another valid placement
    for (Set set : sets) {
        List<Tile> tiles = set.getTiles();
        if (!tiles.contains(joker)) {
            continue;
        }

        // Try replacing Joker in different positions within the set
        tiles.remove(joker);
        for (int i = 0; i <= tiles.size(); i++) {
            tiles.add(i, replacementTile);
            if (set.isValid()) {
                joker.clearPlaceHolder();
                System.out.println("Joker replaced successfully in a different position with " + replacementTile);
                return true;
            }
            tiles.remove(i);
        }
        tiles.add(joker); // Restore Joker to its original position
    }

    System.out.println("Failed to replace Joker.");
    return false;
}



    public List<Tile> removeTiles(List<Tile> tilesToRemove) {
        List<Tile> removedTiles = new ArrayList<>();
        for (Set set : new ArrayList<>(sets)) {
            List<Tile> tilesInSet = set.getTiles();
            if (tilesInSet.containsAll(tilesToRemove)) {
                tilesInSet.removeAll(tilesToRemove);
                removedTiles.addAll(tilesToRemove);
                if (tilesInSet.isEmpty()) {
                    sets.remove(set);
                }
            }
        }
        return removedTiles;
    }

    public boolean addNewSet(List<Tile> tiles) {
    Set newSet = new Set(tiles);
    for (Tile tile : tiles) {
        if (tile instanceof Joker) {
            Joker joker = (Joker) tile;
            Tile placeholder = determinePlaceholder(tiles); // Logic to determine placeholder
            joker.setPlaceHolder(placeholder);
            System.out.println("Assigned placeholder to Joker: " + joker.getPlaceHolder());
        }
    }
    if (!newSet.isValid()) {
        System.out.println("Invalid set: " + tiles);
        return false;
    }
    sets.add(newSet); // Use 'sets' directly instead of 'board.getSets()'
    return true;
}


    private Tile determinePlaceholder(List<Tile> tiles) {
        // Separate Jokers from non-Jokers
        List<Tile> nonJokers = new ArrayList<>();
        int jokerCount = 0;

        for (Tile tile : tiles) {
            if (tile instanceof Joker) {
                jokerCount++;
            } else {
                nonJokers.add(tile);
            }
        }

        if (jokerCount == 0) {
            throw new IllegalArgumentException("No Joker found in the set.");
        }

        // Detect if it's a run or group
        boolean isRun = nonJokers.stream().allMatch(tile -> tile.getColor().equals(nonJokers.get(0).getColor()));

        if (isRun) {
            // Handle runs: Sort by number and find the gap
            nonJokers.sort(Comparator.comparingInt(Tile::getNumber));
            for (int i = 0; i < nonJokers.size() - 1; i++) {
                Tile current = nonJokers.get(i);
                Tile next = nonJokers.get(i + 1);
                int gap = next.getNumber() - current.getNumber();

                if (gap > 1) {
                    return new Tile(current.getNumber() + 1, current.getColor());
                }
            }

            // Handle Joker at the start or end
            Tile firstTile = nonJokers.get(0);
            return new Tile(firstTile.getNumber() - 1, firstTile.getColor());
        } else {
            // Handle groups: Find missing color
            java.util.Set<String> colors = new java.util.HashSet<>();
            int number = nonJokers.get(0).getNumber();

            for (Tile tile : nonJokers) {
                if (tile.getNumber() != number) {
                    throw new IllegalArgumentException("Invalid group: Numbers do not match.");
                }
                colors.add(tile.getColor());
            }

            // Identify the missing color
            for (String color : List.of("RED", "BLUE", "YELLOW", "BLACK")) {
                if (!colors.contains(color)) {
                    return new Tile(number, color);
                }
            }
        }

        // Default case (should not occur in a valid scenario)
        throw new IllegalStateException("No valid placeholder found.");
    }


}
