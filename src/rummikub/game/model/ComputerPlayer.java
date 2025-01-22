package rummikub.game.model;

import rummikub.game.controller.PlayerController;

import java.util.ArrayList;
import java.util.List;

public class ComputerPlayer extends Player{
    public ComputerPlayer(String name){
        super(name);
    }

    public boolean playTile(Tile tile, Board board) {
        for (Set set : board.getSets()) {
            if (set.canAddTile(tile)) {
                set.addTile(tile);
                return true;
            }
        }

        return false;
    }

    public void takeTurn(Board board, Deck deck, PlayerController playerController) {
        System.out.println(this.getName() + "'s turn (Bot)");

        // Try to play each tile
        for (Tile tile : this.getHand()) {
            if (playTile(tile, board)) {
                System.out.println(this.getName() + " played tile: " + tile);
                return;
            }
        }

        // Draw a tile if no move is possible
        if (shouldDraw(board)) {
            playerController.drawTile(this, deck);
            System.out.println(this.getName() + " drew tile: ");
        }
    }



    public boolean shouldDraw(Board board){
        List<Set> sets = board.getSets();
        Hand hand = this.getHand();

        for (Tile tile : hand) {
            for (Set set : sets) {
                if (set.canAddTile(tile)) {
                    return false;
                }
            }
        }

        return true;
    }


    @Override
    public boolean isComputerPlayer() {
        return true;
    }

    @Override
    public boolean playSet(Set set, Board board) {
        return false;
    }


}
