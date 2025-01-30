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

    public boolean addTileToSet(Board board,int setIndex, Tile tile) {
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
    public boolean placeTile(int setIndex,Tile tile,int tileIndex){
        if (setIndex < 0 || setIndex > board.getSets().size()) {
            return false;
        }
        if(setIndex == this.board.getSets().size() || this.board.getSets().size() == 0){
            Set set = new Set(List.of(tile));
            this.board.getSets().add(set);
            System.out.println("Added "+tile.toProtocolFormat()+" to set "+set.toProtocolFormat());
            System.out.println("The board has now: "+this.board.toProtocolFormat());
            System.out.println(this.board.getSets().get(0).getTiles());
            set.assignJokerPlaceHolders();
            return true;
        }
        Set targetSet = this.board.getSets().get(setIndex);
        if(tileIndex != 0 && tileIndex != targetSet.getTiles().size()){
            return false;
        }
        targetSet.getTiles().add(tileIndex,tile);
        System.out.println("Added "+tile.toProtocolFormat()+" to set "+targetSet.toProtocolFormat());
        System.out.println("The board has now: "+this.board.toProtocolFormat());
        System.out.println(this.board.getSets().get(0).getTiles());
        targetSet.assignJokerPlaceHolders();
        return true;
    }
    public boolean moveTile(int fromSetIndex,Tile tile, int toSetIndex,int toIndex){
        List<Set> sets = board.getSets();
        if(fromSetIndex < 0 || fromSetIndex > sets.size() || toSetIndex < 0 || toSetIndex > sets.size()){
            return false;
        }
        Set fromSet = sets.get(fromSetIndex);
        if(!fromSet.getTiles().contains(tile)){
            return false;
        }
        if(toSetIndex == sets.size()) {
            Set newSet = new Set(List.of(tile));
            sets.add(newSet);
            fromSet.getTiles().remove(tile);
            return true;
        }
        Set toSet = sets.get(toSetIndex);
        if(toIndex != 0 && toIndex != toSet.getTiles().size()){
            return false;
        }
        fromSet.getTiles().remove(tile);
        toSet.getTiles().add(toIndex,tile);
        return true;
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
        tempSet.add(tile);

        return new Set(tempSet).isValid();
    }

    public boolean splitUpdate(Set set, Tile tile) {
        List<Set> setsSplit = set.splitSet(tile);
        if (setsSplit.size() == 1) {
            return false;
        }
        board.removeSet(set);
        board.addSets(setsSplit);
//        displayBoard();
        return true;
    }

    public boolean mergeSets(int firstSetIndex, int secondSetIndex) {
        if (!board.mergeSets(firstSetIndex, secondSetIndex)) {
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
