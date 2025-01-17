package rummikub.game.model;

import java.util.ArrayList;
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

    public void setSets(List<Set> sets) {
        this.sets = new ArrayList<>(sets);
    }

    public boolean isValid() {
        return sets.stream().allMatch(Set::isValid);
    }


    public boolean addNewSet(List<Tile> tiles) {
        Set newSet = new Set(tiles);
        for (Tile tile : tiles) {
            if (tile instanceof Joker) {
                Joker joker = (Joker) tile;
                List<Tile> placeholders = determinePlaceholder(tiles);
                joker.setPlaceHolders(placeholders);
                System.out.println("Assigned placeholders to Joker: " + placeholders.stream()
                        .map(Tile::getColoredTile)
                        .collect(Collectors.joining(", ")));
            }
        }
        if (!newSet.isValid()) {
            System.out.println("Invalid set: " + tiles);
            return false;
        }
        sets.add(newSet);
        return true;
    }


    //    private Tile determinePlaceholder(List<Tile> tiles) {
//        List<Tile> nonJokers = new ArrayList<>();
//        int jokerCount = 0;
//
//        for (Tile tile : tiles) {
//            if (tile instanceof Joker) {
//                jokerCount++;
//            } else {
//                nonJokers.add(tile);
//            }
//        }
//
//        if (jokerCount == 0) {
//            throw new IllegalArgumentException("No Joker found in the set.");
//        }
//
//        if (nonJokers.isEmpty()) {
//            throw new IllegalStateException("Set consists only of Jokers.");
//        }
//
//        nonJokers.sort(Comparator.comparingInt(Tile::getNumber));
//        boolean isRun = nonJokers.stream().allMatch(tile -> tile.getColor().equals(nonJokers.get(0).getColor()));
//
//        if (isRun) {
//            // Check if the Joker can extend at the beginning or the end of the run
//            Tile firstTile = nonJokers.get(0);
//            Tile lastTile = nonJokers.get(nonJokers.size() - 1);
//            if (nonJokers.size() > 1) {
//                for (int i = 0; i < nonJokers.size() - 1; i++) {
//                    Tile current = nonJokers.get(i);
//                    Tile next = nonJokers.get(i + 1);
//                    if (next.getNumber() - current.getNumber() > 1) {
//                        return new Tile(current.getNumber() + 1, current.getColor());
//                    }
//                }
//            }
//            // No gaps, place the Joker at the logical end of the sequence
//            return new Tile(lastTile.getNumber() + 1, lastTile.getColor());
//        } else {
//            // Handle group logic (same number, different colors)
//            return handleGroupPlaceholder(nonJokers);
//        }
//    }
//
//    private Tile handleGroupPlaceholder(List<Tile> nonJokers) {
//        java.util.Set<String> colors = new java.util.HashSet<>();
//        int number = nonJokers.get(0).getNumber();
//
//        for (Tile tile : nonJokers) {
//            if (tile.getNumber() != number) {
//                throw new IllegalArgumentException("Invalid group: Numbers do not match.");
//            }
//            colors.add(tile.getColor());
//        }
//
//        for (String color : List.of("RED", "BLUE", "YELLOW", "BLACK")) {
//            if (!colors.contains(color)) {
//                return new Tile(number, color);
//            }
//        }
//
//        throw new IllegalStateException("No valid placeholder found.");
//    }


//private List<Tile> determinePlaceholder(List<Tile> tiles) {
//    List<Tile> nonJokers = new ArrayList<>();
//    List<Tile> possiblePlaceholders = new ArrayList<>();
//
//    for (Tile tile : tiles) {
//        if (!(tile instanceof Joker)) {
//            nonJokers.add(tile);
//        }
//    }
//
//    if (nonJokers.isEmpty()) {
//        throw new IllegalStateException("Set consists only of Jokers.");
//    }
//
//    nonJokers.sort(Comparator.comparingInt(Tile::getNumber));
//    boolean isRun = nonJokers.stream().allMatch(tile -> tile.getColor().equals(nonJokers.get(0).getColor()));
//
//    if (isRun) {
//        return handleRunPlaceholder(nonJokers);
//    } else {
//        return handleGroupPlaceholder(nonJokers);
//    }
//}
//
//    private List<Tile> handleRunPlaceholder(List<Tile> nonJokers) {
//        Tile firstTile = nonJokers.get(0);
//        Tile lastTile = nonJokers.get(nonJokers.size() - 1);
//        List<Tile> placeholders = new ArrayList<>();
//
//        // Assuming no gaps are allowed except for where the Joker can be placed
//        placeholders.add(new Tile(firstTile.getNumber() - 1, firstTile.getColor())); // Extend backwards
//        placeholders.add(new Tile(lastTile.getNumber() + 1, lastTile.getColor()));  // Extend forwards
//
//        return placeholders;
//    }
//
//    private List<Tile> handleGroupPlaceholder(List<Tile> nonJokers) {
//        java.util.Set<String> colors = new java.util.HashSet<>();
//        List<Tile> placeholders = new ArrayList<>();
//        int number = nonJokers.get(0).getNumber();
//
//        for (Tile tile : nonJokers) {
//            colors.add(tile.getColor());
//        }
//
//        for (String color : List.of("RED", "BLUE", "YELLOW", "BLACK")) {
//            if (!colors.contains(color)) {
//                placeholders.add(new Tile(number, color));
//            }
//        }
//
//        return placeholders;
//    }


    private List<Tile> determinePlaceholder(List<Tile> tiles) {
            List<Tile> nonJokers = new ArrayList<>();
            for (Tile tile : tiles) {
                if (!(tile instanceof Joker)) {
                    nonJokers.add(tile);
                }
            }

            nonJokers.sort(Comparator.comparingInt(Tile::getNumber)); // Ensure tiles are sorted by number

            List<Tile> placeholders = new ArrayList<>();
            boolean isRun = nonJokers.stream().allMatch(tile -> tile.getColor().equals(nonJokers.get(0).getColor()));

            if (isRun) {
                // Process run by checking gaps and potential extension points
                if (nonJokers.size() >= 2) {
                    for (int i = 0; i < nonJokers.size() - 1; i++) {
                        int difference = nonJokers.get(i + 1).getNumber() - nonJokers.get(i).getNumber();
                        if (difference > 1) {
                            for (int j = 1; j < difference; j++) {
                                placeholders.add(new Tile(nonJokers.get(i).getNumber() + j, nonJokers.get(i).getColor()));
                            }
                        }
                    }
                    // Check for extension at the end of the run
                    Tile lastTile = nonJokers.get(nonJokers.size() - 1);
                    placeholders.add(new Tile(lastTile.getNumber() + 1, lastTile.getColor()));
                } else if (nonJokers.size() == 1) {
                    Tile singleTile = nonJokers.get(0);
                    placeholders.add(new Tile(singleTile.getNumber() - 1, singleTile.getColor())); // Extend backwards
                    placeholders.add(new Tile(singleTile.getNumber() + 1, singleTile.getColor())); // Extend forwards
                }
            } else {
                return handleGroupPlaceholder(nonJokers); // Handle groups differently
            }

            return placeholders;
        }


    private List<Tile> handleGroupPlaceholder(List<Tile> nonJokers) {
        java.util.Set<String> colors = new java.util.HashSet<>();
        List<Tile> placeholders = new ArrayList<>();
        int number = nonJokers.get(0).getNumber();

        for (Tile tile : nonJokers) {
            colors.add(tile.getColor());
        }

        for (String color : List.of("RED", "BLUE", "YELLOW", "BLACK")) {
            if (!colors.contains(color)) {
                placeholders.add(new Tile(number, color));
            }
        }

        return placeholders;
    }


}
