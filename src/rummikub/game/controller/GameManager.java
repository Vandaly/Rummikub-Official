package rummikub.game.controller;

import rummikub.game.model.*;
import rummikub.game.model.Set;

import java.util.*;

public class GameManager {
    private Board board;
    private Deck deck;
    private List<Player> players;
    private int currentPlayerIndex;
    private Timer turnTimer;
    private static final int TURN_TIME_LIMIT = 30;
    private Game game;

    public GameManager(Game game, Board board, Deck deck, List<Player> players) {
        this.board = board;
        this.game = game;
        this.deck = deck;
        this.players = players;
        this.currentPlayerIndex = 0;
        this.turnTimer = new Timer();
    }

    public void nextTurn() {
        Player currentPlayer = players.get(currentPlayerIndex);
        System.out.println("It's " + currentPlayer.getName() + "'s turn. You have 30 seconds!");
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
        boolean placedSet = false;
        long turnStartTime = System.currentTimeMillis();

        while (!turnEnded && (System.currentTimeMillis() - turnStartTime) < TURN_TIME_LIMIT * 1000) {
            System.out.println("Enter your action (e.g., 'place set RED 1, RED 2, RED 3' or 'end turn'): ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("end turn")) {
                turnEnded = true;
            } else if (input.startsWith("place set")) {
                List<Tile> tilesToPlace = parseTiles(input.replace("place set", "").trim());
                if (!tilesToPlace.isEmpty()) {
                    if (currentPlayer.getHand().getTiles().containsAll(tilesToPlace)) {
                        if (board.addNewSet(tilesToPlace)) {
                            currentPlayer.getHand().getTiles().removeAll(tilesToPlace);
                            System.out.println("Set placed successfully: " + tilesToPlace);
                            placedSet = true;
                        } else {
                            System.out.println("Invalid set! Could not place on the board.");
                        }
                    } else {
                        System.out.println("You do not have all the tiles you are trying to place in your hand!");
                    }
                }
            } else if (input.startsWith("manipulate board")) {
                System.out.println("Enter the tiles to remove and modify. This feature depends on additional implementation.");
            } else {
                System.out.println("Unknown command. Try again.");
            }
        }

        if (!turnEnded) {
            System.out.println(currentPlayer.getName() + "'s time is up!");
        }

        if (!placedSet) {
            if (!deck.isEmpty()) {
                Tile drawnTile = deck.drawTile();
                currentPlayer.getHand().addTile(drawnTile);
                System.out.println(currentPlayer.getName() + " did not place any set and drew a tile: " + drawnTile);
            } else {
                System.out.println("The deck is empty. No tiles to draw.");
            }
        }
        if (!board.isValid()) {
            System.out.println("Invalid modifications to the board! Reverting to the original state.");
            revertState(originalBoardState, originalHand, currentPlayer);
        } else {
            System.out.println("Board modifications are valid. Turn ended successfully.");
        }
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
                tiles.add(new Tile(number, color, false));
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
