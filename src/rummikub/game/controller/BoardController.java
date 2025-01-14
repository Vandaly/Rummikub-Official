package rummikub.game.controller;

import rummikub.game.model.Board;
import rummikub.game.model.Set;
import rummikub.game.model.Tile;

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
}
