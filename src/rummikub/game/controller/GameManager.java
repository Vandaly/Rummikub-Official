package rummikub.game.controller;

import rummikub.game.model.*;
import rummikub.game.model.Set;

import java.util.*;

public class GameManager {
    private Board board;
    private Deck deck;
    private List<Player> players;
    private int currentPlayerIndex;
    private Timer turnTimer; // Timer for managing turn limits
    private static final int TURN_TIME_LIMIT = 30; // Time limit in seconds for each turn
    private Game game;

    public GameManager(Game game, Board board, Deck deck, List<Player> players) {
        this.board = board;
        this.game=game;
        this.deck = deck;
        this.players = players;
        this.currentPlayerIndex = 0;
        this.turnTimer = new Timer(); // Initialize the timer
    }

    public void nextTurn() {
    // Get the current player
    Player currentPlayer = players.get(currentPlayerIndex);
    System.out.println("It's " + currentPlayer.getName() + "'s turn. You have 30 seconds!");

    // Display the board and the player's hand
    displayBoard();
    System.out.println(currentPlayer.getName() + " hand: " + currentPlayer.getHand().getTiles());

    // Store the original state of the board and hand to allow reverting
    List<Set> originalBoardState = new ArrayList<>();
    for (Set set : board.getSets()) {
        originalBoardState.add(new Set(new ArrayList<>(set.getTiles()))); // Deep copy of each set
    }

    List<Tile> originalHand = new ArrayList<>();
    for (Tile tile : currentPlayer.getHand().getTiles()) {
        originalHand.add(new Tile(tile.getNumber(), tile.getColor(), tile.isJoker())); // Deep copy
    }

    Scanner scanner = new Scanner(System.in);
    boolean turnEnded = false;
    boolean placedSet = false; // Track whether the player successfully placed a set
    long turnStartTime = System.currentTimeMillis();

    // Allow player to make moves within the 30-second limit
    while (!turnEnded && (System.currentTimeMillis() - turnStartTime) < 30_000) {
        System.out.println("Enter your action (e.g., 'place set RED 1, RED 2, RED 3' or 'end turn'): ");
        String input = scanner.nextLine();

        if (input.equalsIgnoreCase("end turn")) {
            turnEnded = true;
        } else if (input.startsWith("place set")) {
            // Parse tiles and attempt to place a new set on the board
            List<Tile> tilesToPlace = parseTiles(input.replace("place set", "").trim());
            if (!tilesToPlace.isEmpty()) {
                if (currentPlayer.getHand().getTiles().containsAll(tilesToPlace)) {
                    if (board.addNewSet(tilesToPlace)) {
                        currentPlayer.getHand().getTiles().removeAll(tilesToPlace);
                        System.out.println("Set placed successfully: " + tilesToPlace);
                        placedSet = true; // Mark that the player placed a set
                    } else {
                        System.out.println("Invalid set! Could not place on the board.");
                    }
                } else {
                    System.out.println("You do not have all the tiles you are trying to place in your hand!");
                }
            }
        } else if (input.startsWith("manipulate board")) {
            // Parse manipulation logic (e.g., rearranging sets)
            System.out.println("Enter the tiles to remove and modify. This feature depends on additional implementation.");
        } else {
            System.out.println("Unknown command. Try again.");
        }
    }

    // Check if the player ended their turn on time
    if (!turnEnded) {
        System.out.println(currentPlayer.getName() + "'s time is up!");
    }

    // If the player did not place any set, draw a tile from the deck
    if (!placedSet) {
        if (!deck.isEmpty()) {
            Tile drawnTile = deck.drawTile();
            currentPlayer.getHand().addTile(drawnTile);
            System.out.println(currentPlayer.getName() + " did not place any set and drew a tile: " + drawnTile);
        } else {
            System.out.println("The deck is empty. No tiles to draw.");
        }
    }

    // Validate the board after the player's modifications
    if (!board.isValid()) {
        System.out.println("Invalid modifications to the board! Reverting to the original state.");
        revertState(originalBoardState, originalHand, currentPlayer);
    } else {
        System.out.println("Board modifications are valid. Turn ended successfully.");
    }

    // Move to the next player
    moveToNextPlayer();
}

private void moveToNextPlayer() {
    currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
}

private void revertState(List<Set> originalSets, List<Tile> originalHand, Player player) {
    board.setSets(originalSets); // Reset the board to the original state
    player.getHand().setTiles(originalHand); // Reset the player's hand
}

private void displayBoard() {
    System.out.println("Current board:");
    if (board.getSets().isEmpty()) {
        System.out.println("The board is empty.");
    } else {
        int setNumber = 1;
        for (Set set : board.getSets()) {
            System.out.println("Set " + setNumber + ": " + set.getTiles());
            setNumber++;
        }
    }
}

private List<Tile> parseTiles(String input) {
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
            tiles.add(new Tile(number, color, false)); // Adjust the constructor based on Tile class
        }
    } catch (Exception e) {
        System.out.println("Error parsing tiles: " + e.getMessage());
    }
    return tiles;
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

        if (board.addNewSet(combinedTiles)) {
            player.getHand().getTiles().removeAll(tilesFromHand);
            System.out.println("New set successfully added to the board: " + combinedTiles);
            return true;
        } else {
            board.setSets(originalBoardState);
            System.out.println("Invalid set. Reverting board state.");
            return false;
        }
    }



}
