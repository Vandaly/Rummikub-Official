package rummikub.game.model;

import java.util.ArrayList;
import java.util.List;

public class ComputerPlayer extends Player{
    public ComputerPlayer(String name){
        super(name);
    }

    @Override
    public boolean playTile(Tile tile, Board board) {
        for (Set groupOrRun : board.getSets()) {
            if (groupOrRun.canAddTile(tile)) {
                groupOrRun.addTile(tile);
                return true;
            }
        }

        return false;
    }

    public Set analyzeBoard(Board board){
        List<Set> sets = board.getSets();
        Hand hand = this.getHand();

        for (Tile tile : hand) {
            for (Set set : sets) {
                if (set.canAddTile(tile)) {
                    return set;
                }
            }
        }

        return new Set(new ArrayList<>());
    }

    public boolean shouldDraw(Board board){
        Hand hand = this.getHand();
        for (Tile tile : hand) {
            for (Set set : board.getSets()) {
                if (set.canAddTile(tile)) {
                    return false;
                }
            }
        }

        return true;
    }

//    public void takeTurn(Board board) {
//        Hand hand = this.getHand();
//        boolean playedTile = false;
//
//        for (Tile tile : hand) {
//            if (playTile(tile, board)) {
//                playedTile = true;
//                break;
//            }
//        }
//
//        if (!playedTile && shouldDraw(board)) {
//            this.addTileToHand(drawTile();
//        }
//    }

    @Override
    public boolean isComputerPlayer() {
        return true;
    }


}
