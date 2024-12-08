package rummikub.game.controller;

import rummikub.game.model.Board;
import rummikub.game.model.Deck;
import rummikub.game.model.Player;

import java.util.List;

public class GameManager {
    private Board board;
    private Deck deck;
    private List<Player> players;
    private int currentPlayerIndex;

    public GameManager(Board board, Deck deck, List<Player> players) {
        this.board = board;
        this.deck = deck;
        this.players = players;
        this.currentPlayerIndex = 0;
    }

    public void startGame() {
        deck.shuffle();
        distributeTiles();
    }

    private void distributeTiles() {
        for (Player player : players) {
            for (int i = 0; i < 14; i++) {
                player.getHand().addTile(deck.drawTile());
            }
        }
    }

    public void nextTurn() {
        Player currentPlayer = players.get(currentPlayerIndex);
        currentPlayer.takeTurn(board);
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
    }

    public boolean isGameOver() {
        return players.stream().anyMatch(Player::hasWon); // Placeholder for game-over logic
    }

    public Board getBoard() {
        return board;
    }
}
