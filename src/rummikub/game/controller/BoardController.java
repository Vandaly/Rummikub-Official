package rummikub.game.controller;

import rummikub.game.model.Board;
import rummikub.game.model.Joker;
import rummikub.game.model.Set;
import rummikub.game.model.Tile;

import java.util.*;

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
                    System.out.print("[" + tile.toString() + "] ");
                }
                System.out.println();
                setNumber++;
            }
        }
        System.out.println("===================================");
    }
//    public void assignJokerPlaceholders(List<Set> sets) {
//        for (Set set:sets) {
//            List<Tile> tiles = set.getTiles();
//            boolean isSameColor = isSetSameColor(tiles);
//            for (Tile tile : tiles) {
//                if (tile instanceof Joker) {
//                    Joker joker = (Joker) tile;
//
//                    if (isSameColor) {
//                        Tile placeholder = determineSinglePlaceholder(tiles);
//                        if (placeholder != null) {
//                            joker.setPlaceHolders(Collections.singletonList(placeholder));
//                            System.out.println("Assigned single placeholder to Joker: " + placeholder);
//                        } else {
//                            System.out.println("No valid placeholder found for Joker.");
//                            joker.setPlaceHolders(Collections.emptyList()); // Clear placeholder if invalid
//                        }
//                    } else {
//                        List<Tile> placeholders = determineGroupPlaceholders(tiles);
//                        if (!placeholders.isEmpty()) {
//                            joker.setPlaceHolders(placeholders);
//                            System.out.println("Assigned multiple placeholders to Joker: " + placeholders);
//                        } else {
//                            System.out.println("No valid placeholders found for group Joker.");
//                            joker.setPlaceHolders(Collections.emptyList());
//                        }
//                    }
//                }
//            }
//        }
//    }
//
//
//    private boolean isSetSameColor(List<Tile> tiles) {
//        String color = null;
//        for (Tile tile : tiles) {
//            if (!(tile instanceof Joker)) {
//                if (color == null) {
//                    color = tile.getColor();
//                } else if (!color.equals(tile.getColor())) {
//                    return false;
//                }
//            }
//        }
//        return true;
//    }
//
//    private Tile determineSinglePlaceholder(List<Tile> tiles) {
//        List<Integer> numbers = new ArrayList<>();
//        String color = null;
//
//        for (Tile tile : tiles) {
//            if (!(tile instanceof Joker)) {
//                numbers.add(tile.getNumber());
//                color = tile.getColor();
//            }
//        }
//
//        if (numbers.isEmpty() || color == null) {
//            System.out.println("Error: No valid non-Joker tiles to determine placeholders.");
//            return null;
//        }
//
//        Collections.sort(numbers);
//
//        for (int i = 0; i < numbers.size() - 1; i++) {
//            int current = numbers.get(i);
//            int next = numbers.get(i + 1);
//
//            if (next - current > 1) {
//                return new Tile(current + 1, color);
//            }
//        }
//
//        int first = numbers.get(0);
//        int last = numbers.get(numbers.size() - 1);
//
//        if (first > 1) {
//            return new Tile(first - 1, color);
//        }
//
//        return new Tile(last + 1, color);
//    }
//
//
//    private List<Tile> determineGroupPlaceholders(List<Tile> tiles) {
//        List<String> existingColors = new ArrayList<>();
//        int groupNumber = -1;
//
//        for (Tile tile : tiles) {
//            if (!(tile instanceof Joker)) {
//                existingColors.add(tile.getColor());
//                groupNumber = tile.getNumber();
//            }
//        }
//
//        List<Tile> placeholders = new ArrayList<>();
//        for (String color : Arrays.asList("RED", "BLUE", "YELLOW", "BLACK")) {
//            if (!existingColors.contains(color)) {
//                placeholders.add(new Tile(groupNumber, color));
//            }
//        }
//
//        return placeholders;
//    }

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

    public boolean addTileToSet(Board board, int setIndex, Tile tile) {
        if (setIndex < 0 || setIndex >= board.getSets().size()) {
            System.out.println("Invalid set index.");
            return false;
        }

        Set targetSet = board.getSets().get(setIndex);

        if (canAddTileToSet(targetSet, tile)) {
            addTileInOrder(targetSet, tile);
            return true;
        } else {
            System.out.println("Cannot add tile " + tile + " to set " + (setIndex + 1));
            return false;
        }
    }

    private void addTileInOrder(Set targetSet, Tile tile) {
        List<Tile> tiles = targetSet.getTiles();

        if (targetSet.isRun(tiles)) {
            tiles.add(tile);

            tiles.sort((t1, t2) -> {
                int num1 = t1 instanceof Joker ? ((Joker) t1).getPlaceHolders().get(0).getNumber() : t1.getNumber();
                int num2 = t2 instanceof Joker ? ((Joker) t2).getPlaceHolders().get(0).getNumber() : t2.getNumber();

                return Integer.compare(num1, num2);
            });
        } else if (targetSet.isGroup(tiles)) {
            tiles.add(tile);
        }
    }

    private boolean canAddTileToSet(Set targetSet, Tile tile) {
        List<Tile> tempSet = new ArrayList<>(targetSet.getTiles());
        if (tile instanceof Joker){
            return true;
        }
        if(tempSet.get(tempSet.size()-1).getNumber() == 13){
            return false;
        }
        if((tempSet.get(0).getColor().equals(tile.getColor()) && ((tempSet.get(0).getNumber()-tile.getNumber() == 1)||(tempSet.get(0).getNumber()-tile.getNumber() == -1))) ||
                (tempSet.get(tempSet.size()-1).getColor().equals(tile.getColor()) && ((tempSet.get(tempSet.size()-1).getNumber()-tile.getNumber() == 1)||(tempSet.get(tempSet.size()-1).getNumber()-tile.getNumber() == -1)))){
            return true;
        }
        if(tempSet.stream().anyMatch(t -> t.getColor().equals(tile.getColor())) && tempSet.stream().allMatch(t -> t.getNumber() == tile.getNumber())){
            return true;
        }
        return false;
    }
    public boolean splitUpdate(Set set,Tile tile){
        List<Set> setsSplit = set.splitSet(tile);
        if(setsSplit.size() == 1){
            return false;
        }
        board.removeSet(set);
        board.addSets(setsSplit);
//        displayBoard();
        return true;
    }
    public boolean mergeSets(int firstSetIndex,int secondSetIndex){
        if(!board.mergeSets(firstSetIndex,secondSetIndex)){
            System.out.println("Could not merge sets: Invalid combination");
            return false;
        }
//        displayBoard();
        return true;
    }

    public boolean validateBoard(Board board) {
        return board.isValid();
    }
}
