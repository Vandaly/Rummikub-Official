package rummikub.game.model;

public class HumanPlayer extends Player{
    public HumanPlayer(String name){
        super(name);
    }

    @Override
    public boolean playTile(Tile tile, Board board) {
        return false;
    }


}
