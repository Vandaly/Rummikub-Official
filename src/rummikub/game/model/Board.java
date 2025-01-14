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
                tiles.set(jokerIndex, replacementTile);

                if (set.isValid()) {
                    joker.clearPlaceHolder();
                    System.out.println("Joker replaced successfully with " + replacementTile);
                    return true;
                } else {
                    tiles.set(jokerIndex, joker);
                    System.out.println("Replacement not valid, reverting changes.");
                }
                break;
            }
        }
        for (Set set : sets) {
            List<Tile> tiles = set.getTiles();
            if (!tiles.contains(joker)) {
                continue;
            }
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
            tiles.add(joker);
        }
        System.out.println("Failed to replace Joker.");
        return false;
    }


    public boolean addNewSet(List<Tile> tiles) {
        Set newSet = new Set(tiles);
        for (Tile tile : tiles) {
            if (tile instanceof Joker) {
                Joker joker = (Joker) tile;
                Tile placeholder = determinePlaceholder(tiles);
                joker.setPlaceHolder(placeholder);
                System.out.println("Assigned placeholder to Joker: " + joker.getPlaceHolder());
            }
        }
        if (!newSet.isValid()) {
            System.out.println("Invalid set: " + tiles);
            return false;
        }
        sets.add(newSet);
        return true;
    }


    private Tile determinePlaceholder(List<Tile> tiles) {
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
        boolean isRun = nonJokers.stream().allMatch(tile -> tile.getColor().equals(nonJokers.get(0).getColor()));

        if (isRun) {
            nonJokers.sort(Comparator.comparingInt(Tile::getNumber));
            for (int i = 0; i < nonJokers.size() - 1; i++) {
                Tile current = nonJokers.get(i);
                Tile next = nonJokers.get(i + 1);
                int gap = next.getNumber() - current.getNumber();

                if (gap > 1) {
                    return new Tile(current.getNumber() + 1, current.getColor());
                }
            }

            Tile firstTile = nonJokers.get(0);
            return new Tile(firstTile.getNumber() - 1, firstTile.getColor());
        } else {
            java.util.Set<String> colors = new java.util.HashSet<>();
            int number = nonJokers.get(0).getNumber();

            for (Tile tile : nonJokers) {
                if (tile.getNumber() != number) {
                    throw new IllegalArgumentException("Invalid group: Numbers do not match.");
                }
                colors.add(tile.getColor());
            }

            for (String color : List.of("RED", "BLUE", "YELLOW", "BLACK")) {
                if (!colors.contains(color)) {
                    return new Tile(number, color);
                }
            }
        }

        throw new IllegalStateException("No valid placeholder found.");
    }


}
