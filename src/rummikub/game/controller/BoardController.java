package rummikub.game.controller;

import rummikub.game.model.*;

import java.util.ArrayList;
import java.util.List;

public class BoardController {
    private final Board board;

    public BoardController(Board board) {
        this.board = board;
    }
    public boolean addNewSet(List<Tile> tiles) {
        Set newSet = new Set(tiles);
        if (newSet.isValid()) {
            board.getSets().add(newSet);
            System.out.println("New set added to the board: " + newSet);
            return true;
        } else {
            System.out.println("Invalid set. Cannot add to the board.");
            return false;
        }
    }
    public List<Tile> removeTiles(List<Tile> tilesToRemove) {
        List<Tile> removedTiles = new ArrayList<>();

        for (Set set : new ArrayList<>(board.getSets())) {
            List<Tile> setTiles = set.getTiles();
            if (setTiles.containsAll(tilesToRemove)) {
                setTiles.removeAll(tilesToRemove);
                removedTiles.addAll(tilesToRemove);
                if (setTiles.isEmpty()) {
                    board.getSets().remove(set);
                }
                break;
            }
        }

        if (removedTiles.isEmpty()) {
            System.out.println("No matching tiles found on the board to remove.");
        } else {
            System.out.println("Removed tiles from the board: " + removedTiles);
        }

        return removedTiles;
    }
    public boolean validateBoard() {
        for (Set set : board.getSets()) {
            if (!set.isValid()) {
                System.out.println("Invalid set found on the board: " + set);
                return false;
            }
        }
        System.out.println("The board is valid.");
        return true;
    }
    public boolean splitAndRearrange(List<Tile> tilesFromBoard, List<Tile> tilesFromHand) {
        List<Tile> combinedTiles = new ArrayList<>(tilesFromBoard);
        combinedTiles.addAll(tilesFromHand);
        List<Set> originalBoardState = new ArrayList<>(board.getSets());
        removeTiles(tilesFromBoard);
        if (addNewSet(combinedTiles)) {
            return true;
        } else {
            board.setSets(originalBoardState);
            System.out.println("Invalid rearrangement. Reverting to the original board state.");
            return false;
        }
    }
    public void displayBoard() {
        System.out.println("Current Board:");
        for (Set set : board.getSets()) {
            System.out.println(set);
        }
    }
}
