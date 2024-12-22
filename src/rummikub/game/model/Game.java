package rummikub.game.model;

import rummikub.game.model.*;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private List<Player> players;
    private Board board;
    private Deck deck;
    private Player currentPlayer;

    public Game(List<Player> players) {
        this.players = players;
        this.board = new Board();
        this.deck = new Deck();
        this.currentPlayer = players.get(0);
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(Player currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Board getBoard() {
        return board;
    }


    public Deck getDeck() {
        return deck;
    }
    public void startGame(){}
    public void endGame(){}
    public void nextTurn(){}
    public boolean validateMove(Tile tile, Set set){return false;}
    public boolean checkInitialMove(Player player){return false;}
    public int calculateScore(Player player){return 0;}
    public boolean winner(List<Player> players){
        //winner has empty hand or least amount of tiles when "tilespool" is empty
        return false;
    }
}
