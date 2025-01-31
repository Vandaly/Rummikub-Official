package rummikub.game.model;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents a Rummikub game, managing players, the board, and the deck.
 */
public class Game {
    private final int NUMBER_OF_ROUNDS = 3;
    private List<Player> players;
    private Map<Player,Integer> roundsWonPlayer;
    private int roundCount;
    private Board board;
    private Deck deck;
    private int roundSkipCount;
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
        this.roundsWonPlayer = new HashMap<>();
        this.roundSkipCount = 0;
        this.roundCount = 0;
        for(Player player:players){
            this.roundsWonPlayer.put(player,0);
        }

        //this.currentPlayer = players.get(currentPlayerIndex);
    }
    public Game(List<Player> players,Board board,Deck deck) {
        this.players = players;
        this.board = board;
        this.deck = deck;
        this.currentPlayerIndex = 0;
        this.roundsWonPlayer = new HashMap<>();
        this.roundSkipCount = 0;
        this.roundCount = 0;
        for(Player player:players){
            this.roundsWonPlayer.put(player,0);
        }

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
    public boolean isRoundOver() {
        for (Player player : players) {
            if (player.getHand().getTiles().isEmpty()) {
                System.out.println(player.getName() + " has won by emptying their hand!");
                return true;
            }
        }
        if(deck.isEmpty()){
            System.out.println("deck is empty");
            return true;
        }
        if (this.roundSkipCount == players.size()) {
            roundSkipCount = 0;
            return true;
        }
        return false;
    }
    public boolean isGameOver(){
        System.out.println("round count before "+roundCount);
        if(roundCount == NUMBER_OF_ROUNDS){
            System.out.println("round count "+roundCount);
            return true;
        }
        return false;
    }
    public String getGameWinner(){
        int maxWins = Collections.max(roundsWonPlayer.values());
        List<Player> topPlayers = new ArrayList<>();
        for (Map.Entry<Player, Integer> entry : roundsWonPlayer.entrySet()) {
            if (entry.getValue() == maxWins) {
                topPlayers.add(entry.getKey());
            }
        }
        if (topPlayers.size() == 1) {
            return topPlayers.get(0).getName();
        }
        Player winner = topPlayers.get(0);
        int highestScore = winner.getScore();
        for (Player player : topPlayers) {
            if (player.getScore() > highestScore) {
                highestScore = player.getScore();
                winner = player;
            }
        }
        return winner.getName();
    }
    public void incrementRoundCount(){
        roundCount += 1;
    }
    public void incrementSkipCount(){
        this.roundSkipCount += 1;
    }


    /**
     * Calculates the scores of all players based on remaining tile values.
     *
     * @return A formatted string containing player names and their scores.
     */
    public String calculateScores() {
        StringBuilder scores = new StringBuilder("[");
        System.out.println("---- Calculating Scores ----");
        Player winner = null;
        int totalPoints = 0;
        Map<Player,Integer> playerScores = new HashMap<>();
        for (Player player : players) {
            if (player.getHand().getTiles().isEmpty()) {
                winner = player;
                break;
            }
        }
        if(winner == null){
            winner = getRoundWinner();
        }
        for (Player player:players){
            int score = player.calculateScore();
            if(!player.equals(winner)){
                player.setScore(-score);
                totalPoints += score;
            }
            playerScores.put(player,-score);
        }
        winner.setScore(totalPoints);
        playerScores.put(winner, totalPoints);
        roundsWonPlayer.put(winner,roundsWonPlayer.get(winner)+1);
        System.out.println("Winner: " + winner.getName() + " receives " + totalPoints + " points.");
        System.out.println("Final Scores: " + scores);
        return playerScores.entrySet().stream()
                .map(entry -> "[" + entry.getKey().getName() + "," + entry.getValue() + "]")
                .collect(Collectors.joining(","));
    }


    /**
     * Determines the winner of the game based on the lowest tile count.
     *
     * @return The player who won the game.
     */
    public Player getRoundWinner() {
        return players.stream()
                .min(Comparator.comparingInt(p -> p.calculateScore()))
                .orElse(null);
    }


    public void endRound() {
        for(Player player:players) {
            player.getHand().getTiles().clear();
        }
        this.deck = new Deck();
        setupGame();
    }

    public void resetGame() {
        System.out.println("Resetting game state for new round...");

        board.clearBoard();

        deck = new Deck();
        deck.shuffle();

        for (Player player : players) {
            player.getHand().clearHand();
        }
        setupGame();

        currentPlayerIndex = 0;
    }

}
