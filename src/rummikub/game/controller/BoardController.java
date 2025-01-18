package rummikub.game.controller;

import rummikub.game.model.Board;
import rummikub.game.model.Joker;
import rummikub.game.model.Set;
import rummikub.game.model.Tile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class BoardController {
    private final Board board;

    public BoardController(Board board) {
        this.board = board;
    }

    public void displayBoard() {
        System.out.println("========== Current Board ==========");
        if (board.getSets().isEmpty()) {
            System.out.println("The board is currently empty. No sets to display.");
        } else {
            int setNumber = 1;
            for (Set set : board.getSets()) {
                System.out.print("Set " + setNumber + ": ");
                for (Tile tile : set.getTiles()) {
                    System.out.print("[" + tile.toString() + "] "); // Handles Jokers via toString()
                }
                System.out.println(); // New line after each set
                setNumber++;
            }
        }
        System.out.println("===================================");
    }


    public void assignJokerPlaceholders(List<Tile> tilesToPlace) {
        boolean isSameColor = isSetSameColor(tilesToPlace);

        for (Tile tile : tilesToPlace) {
            if (tile instanceof Joker) {
                Joker joker = (Joker) tile;
                if (isSameColor) {
                    Tile placeholder = determineSinglePlaceholder(tilesToPlace);
                    if (placeholder != null) {
                        joker.setPlaceHolders(Collections.singletonList(placeholder));
                    }
                } else {
                    List<Tile> placeholders = determineGroupPlaceholders(tilesToPlace);
                    joker.setPlaceHolders(placeholders);
                }
            }
        }
    }

    private boolean isSetSameColor(List<Tile> tiles) {
        String color = null;
        for (Tile tile : tiles) {
            if (!(tile instanceof Joker)) {
                if (color == null) {
                    color = tile.getColor();
                } else if (!color.equals(tile.getColor())) {
                    return false;
                }
            }
        }
        return true;
    }


    private Tile determineSinglePlaceholder(List<Tile> tiles) {
        List<Integer> numbers = new ArrayList<>();
        String color = null;

        for (Tile tile : tiles) {
            if (!(tile instanceof Joker)) {
                numbers.add(tile.getNumber());
                color = tile.getColor();
            }
        }

        if (numbers.isEmpty() || color == null) {
            System.out.println("Error: No valid non-Joker tiles to determine placeholders.");
            return null;
        }

        Collections.sort(numbers);

        for (int i = 0; i < numbers.size() - 1; i++) {
            int current = numbers.get(i);
            int next = numbers.get(i + 1);

            if (next - current > 1) {
                return new Tile(current + 1, color);
            }
        }

        System.out.println("No gap detected in sequence.");
        return null;
    }


    private List<Tile> determineGroupPlaceholders(List<Tile> tiles) {
        List<String> existingColors = new ArrayList<>();
        int groupNumber = -1;

        for (Tile tile : tiles) {
            if (!(tile instanceof Joker)) {
                existingColors.add(tile.getColor());
                groupNumber = tile.getNumber();
            }
        }

        List<Tile> placeholders = new ArrayList<>();
        for (String color : Arrays.asList("RED", "BLUE", "YELLOW", "BLACK")) {
            if (!existingColors.contains(color)) {
                placeholders.add(new Tile(groupNumber, color));
            }
        }

        return placeholders;
    }


    public List<Set> deepCopyBoardSets(List<Set> originalSets) {
        List<Set> copiedSets = new ArrayList<>();
        for (Set set : originalSets) {
            copiedSets.add(new Set(new ArrayList<>(set.getTiles())));
        }
        return copiedSets;
    }

    public void revertState(Board board, List<Set> originalSets) {
        board.setSets(originalSets);
    }


    public boolean validateBoard(Board board) {
        return board.isValid();
    }


}
