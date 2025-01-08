package rummikub.game.model;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private List<Player> players;
    private Board board;
    private Deck deck;
    private Player currentPlayer;
    private int currentPlayerIndex;

    public Game(List<Player> players) {
        this.players = players;
        this.board = new Board();
        this.deck = new Deck();
        this.currentPlayerIndex = 0;
        this.currentPlayer = players.get(currentPlayerIndex); // Start with the first player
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

    public void nextTurn() {
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        currentPlayer = players.get(currentPlayerIndex);
    }

    public void setupGame() {
        deck.shuffle();

        for (Player player : players) {
            for (int i = 0; i < 14; i++) {
                Tile tile = deck.drawTile();
                player.getHand().addTile(tile);
            }
        }

        System.out.println("Game setup complete! Each player has been dealt 14 tiles.");
    }

    public void startGame() {
        System.out.println("Game has started!");
        System.out.println("Current player: " + currentPlayer.getName());
    }

    public void endGame() {
        System.out.println("Game Over!");

        Player winner = players.stream()
                .min((p1, p2) -> Integer.compare(p1.getHand().getTiles().size(), p2.getHand().getTiles().size()))
                .orElse(null);

        if (winner != null && winner.getHand().getTiles().isEmpty()) {
            System.out.println(winner.getName() + " has won by emptying their hand!");
        } else if (winner != null) {
            System.out.println(winner.getName() + " has won with the least number of tiles remaining!");
        }
    }

    public boolean isGameOver() {
        for (Player player : players) {
            if (player.getHand().getTiles().isEmpty()) {
                System.out.println(player.getName() + " has won by emptying their hand!");
                return true;
            }
        }

        if (deck.isEmpty()) {
            System.out.println("The deck is empty. Calculating scores...");
            return true;
        }

        return false;
    }
}
