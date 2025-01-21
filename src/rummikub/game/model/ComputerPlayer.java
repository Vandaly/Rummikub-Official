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

        return new Set(new ArrayList<>());
    }

    public boolean shouldDraw(Board board){

        return true;
    }


}
