package rummikub.game.model;

import java.util.Comparator;
import java.util.List;

/**
 * Represents a Rummikub game, managing players, the board, and the deck.
 */
public class Game {
    private List<Player> players;
    private Board board;
    private Deck deck;
    private Player currentPlayer;
    private int currentPlayerIndex;

    /**
     * Constructs a new game with the given players.
     * Initializes the board, deck, and sets the starting player index.
     *
     * @param players The list of players participating in the game.
     */
    public Game(List<Player> players) {
        this.players = players;
        this.board = new Board();
        this.deck = new Deck();
        this.currentPlayerIndex = 0;
        //this.currentPlayer = players.get(currentPlayerIndex);
    }

    /**
     * Gets the list of players in the game.
     *
     * @return The list of players.
     */
    public List<Player> getPlayers() {
        return players;

    }

    /**
     * Gets the game board.
     *
     * @return The {Board} used in the game.
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Gets the deck of tiles.
     *
     * @return The {Deck} used in the game.
     */
    public Deck getDeck() {
        return deck;
    }

    /**
     * Sets up the game by shuffling the deck and dealing 14 tiles to each player.
     */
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

    /**
     * Starts the game and announces the current player.
     */
    public void startGame() {
        System.out.println("Game has started!");
        System.out.println("Current player: " + currentPlayer.getName());
    }

    /**
     * Ends the game and determines the winner.
     * The winner is the player with the least number of tiles remaining.
     */
    public void endGame() {
        System.out.println("Game Over!");

        Player winner = players.stream()
                .min(Comparator.comparingInt(p -> p.getHand().getTiles().size()))
                .orElse(null);

        if (winner != null && winner.getHand().getTiles().isEmpty()) {
            System.out.println(winner.getName() + " has won by emptying their hand!");
        } else if (winner != null) {
            System.out.println(winner.getName() + " has won with the least number of tiles remaining!");
        }
    }

    /**
     * Checks if the game is over.
     * The game ends when a player has emptied their hand or the deck is empty.
     *
     * @return true if the game is over, otherwise false.
     */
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


    /**
     * Calculates the scores of all players based on remaining tile values.
     *
     * @return A formatted string containing player names and their scores.
     */
    public String calculateScores() {
        StringBuilder scores = new StringBuilder("[");

        System.out.println("---- Calculating Scores ----");

        for (Player player : players) {
            int playerScore = player.getScore(player); // Get score based on hand
            player.setScore(playerScore); // ✅ Explicitly update the player's score!

            System.out.println("Updating score for " + player.getName() + ": " + playerScore);

            scores.append(player.getName()).append(",").append(playerScore).append(",");
        }

        if (scores.length() > 1) {
            scores.setLength(scores.length() - 1); // Remove trailing comma
        }
        scores.append("]");

        System.out.println("Final Scores: " + scores.toString());
        return scores.toString();
    }


    /**
     * Determines the winner of the game based on the lowest tile count.
     *
     * @return The player who won the game.
     */
    public Player getWinner() {
        return players.stream()
                .min(Comparator.comparingInt(p -> p.getHand().getTiles().size()))
                .orElse(null);
    }


    public void endRound() {

    }

    public void resetGame() {
        System.out.println("Resetting game state for new round...");

        // Clear the board
        board.clearBoard();

        // Reset deck
        deck = new Deck();
        deck.shuffle();

        // Clear each player's hand and deal new tiles
        for (Player player : players) {
            player.getHand().clearHand(); // Remove old tiles

            // Deal 14 new tiles
            for (int i = 0; i < 14; i++) {
                Tile tile = deck.drawTile();
                player.getHand().addTile(tile);
            }
        }

        // Reset current player index to the first player
        currentPlayerIndex = 0;
    }

}
