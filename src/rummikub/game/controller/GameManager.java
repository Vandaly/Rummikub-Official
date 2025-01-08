package rummikub.game.controller;

import rummikub.game.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class GameManager {
    private int getCurrentPlayerIndex;
    Board board = new Board();
    private Deck deck;
    private List<Player> players;
    private int currentPlayerIndex;
    private static final int TURN_TIME_LIMIT = 30;



    public GameManager(Board board, Deck deck, List<Player> players) {
        this.board = board;
        this.deck = deck;
        this.players = players;
        this.currentPlayerIndex = 0;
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
    System.out.println("It's " + currentPlayer.getName() + "'s turn.");

    // Deep copy the original state of the board and hand
    List<Set> originalBoardState = new ArrayList<>();
    for (Set set : board.getSets()) {
        originalBoardState.add(new Set(new ArrayList<>(set.getTiles()))); // Deep copy of each set
    }

    List<Tile> originalHand = new ArrayList<>();
    for (Tile tile : currentPlayer.getHand().getTiles()) {
        originalHand.add(new Tile(tile.getNumber(), tile.getColor(), tile.isJoker())); // Deep copy
    }
    Timer timer = new Timer();
    timer.schedule(new TimerTask() {
        @Override
        public void run() {
            System.out.println(currentPlayer.getName() + "'s time is up!");

            // Revert state if the move is incomplete or invalid
            revertState(originalBoardState, originalHand, currentPlayer);
            currentPlayer.drawTile(deck.drawTile());
            moveToNextPlayer();
        }
    }, TURN_TIME_LIMIT * 1000);

    // Simulate the player's move (replace this with actual input handling)
    boolean playedSuccessfully = false;
    try {
        Tile tileToPlay = currentPlayer.getHand().getTiles().get(0);
        playedSuccessfully = currentPlayer.playTile(tileToPlay, board);
    } catch (Exception e) {
        System.out.println(currentPlayer.getName() + " has no playable tiles.");
    }
    if (playedSuccessfully && board.isValid()) {
        timer.cancel(); // Cancel the timer
        System.out.println(currentPlayer.getName() + " played successfully.");
        moveToNextPlayer();
        return;
    }
    if (!playedSuccessfully) {
        System.out.println("Invalid move! Reverting state...");
        revertState(originalBoardState, originalHand, currentPlayer);
        currentPlayer.drawTile(deck.drawTile());
        moveToNextPlayer();
    }
}


private void moveToNextPlayer() {
    currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
}


private void revertState(List<Set> originalSets, List<Tile> originalHand, Player player) {
    board.setSets(originalSets); // Reset the board sets to the saved state
    player.getHand().setTiles(originalHand); // Reset the player's hand to the saved state
}




    public Board getBoard() {
        return board;
    }


    public boolean modifyBoard(Player player, List<Tile> tilesFromBoard, List<Tile> tilesFromHand) {
    List<Tile> combinedTiles = new ArrayList<>(tilesFromBoard);
    combinedTiles.addAll(tilesFromHand);

    List<Set> originalBoardState = new ArrayList<>();
    for (Set set : board.getSets()) {
        originalBoardState.add(new Set(new ArrayList<>(set.getTiles())));
    }
    List<Tile> removedTiles = board.removeTiles(tilesFromBoard);

    // Attempt to add the new set
    if (board.addNewSet(combinedTiles)) {
        // Remove tiles from player's hand if they contributed
        player.getHand().getTiles().removeAll(tilesFromHand);
        System.out.println("New set successfully added to the board: " + combinedTiles);
        return true;
    } else {
        // Revert board state if the move is invalid
        board.setSets(originalBoardState);
        System.out.println("Invalid set. Reverting board state.");
        return false;
    }
}


   public int getCurrentPlayer() {
    return currentPlayerIndex;
}


public boolean validateAndPlayTiles(Player player, List<Tile> tiles) {
    // Check if all tiles are in the player's hand
    if (!player.getHand().getTiles().containsAll(tiles)) {
        System.out.println("Some tiles are not in your hand!");
        return false;
    }

    // Attempt to place tiles on the board
    if (board.addNewSet(tiles)) {
        // Remove tiles from player's hand if placement is successful
        player.getHand().getTiles().removeAll(tiles);
        return true;
    } else {
        System.out.println("Invalid set! Could not place tiles on the board.");
        return false;
    }
}

public Tile drawTileForPlayer(Player player) {
    if (deck.isEmpty()) {
        throw new IllegalStateException("The deck is empty!");
    }
    Tile drawnTile = deck.drawTile();
    player.getHand().addTile(drawnTile);
    return drawnTile;
}


public List<Tile> parseTiles(String input) {
    List<Tile> tiles = new ArrayList<>();
    if (input == null || input.isBlank()) {
        return tiles;
    }
    try {
        String[] tileDescriptions = input.split(", ");
        for (String desc : tileDescriptions) {
            String[] parts = desc.split(" ");
            int number = Integer.parseInt(parts[1]);
            String color = parts[0];
            tiles.add(new Tile(number, color, false));
        }
    } catch (Exception e) {
        System.out.println("Error parsing tiles: " + e.getMessage());
    }
    return tiles;
}



}
