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
    private BoardController boardController;

    public GameManager(Game game, Board board, Deck deck, List<Player> players) {
        this.board = board;
        this.game = game;
        this.deck = deck;
        this.players = players;
        this.currentPlayerIndex = 0;
        this.turnTimer = new Timer();
        this.boardController = new BoardController(board); // Initialize BoardController
    }


    // Set: 1 2  3 /  3 4 5     123  345
    // place RED 3 in set 1

    public void nextTurn() {
        Player currentPlayer = players.get(currentPlayerIndex);
        System.out.println("It's " + currentPlayer.getName() + "'s turn. You have 30 seconds!");
        boardController.displayBoard();
        System.out.println(currentPlayer.getName() + " hand: " + currentPlayer.getHand().getTiles());

        // Store the original state of the board and hand to allow reverting
        List<Set> originalBoardState = new ArrayList<>();
        for (Set set : board.getSets()) {
            originalBoardState.add(new Set(new ArrayList<>(set.getTiles()))); // Deep copy of each set
        }

        List<Tile> originalHand = new ArrayList<>();
        for (Tile tile : currentPlayer.getHand().getTiles()) {
            if (tile instanceof Joker) {
                Joker j = new Joker();
                j.setPlaceHolder(((Joker) tile).getPlaceHolder());
                originalHand.add(j);
            } else {
                originalHand.add(new Tile(tile.getNumber(), tile.getColor())); // Deep copy
            }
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
                    // Check if the player has all the tiles
                    boolean hasAllTiles = tilesToPlace.stream().allMatch(tile ->
                            currentPlayer.getHand().getTiles().stream().anyMatch(t -> t.equals(tile))
                    );

                    if (hasAllTiles) {
                        if (board.addNewSet(tilesToPlace)) {
                            // Remove the tiles from the player's hand
                            for (Tile tile : tilesToPlace) {
                                if (!currentPlayer.getHand().removeTile(tile)) {
                                    System.out.println("Failed to remove tile from hand: " + tile);
                                }
                            }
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

        // Validate board state after the turn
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
        board.setSets(originalSets);

        List<Tile> copiedHand = new ArrayList<>();
        for (Tile tile : originalHand) {
            if (tile instanceof Joker) {
                Joker joker = (Joker) tile;
                Joker copiedJoker = new Joker();
                copiedJoker.setPlaceHolder(joker.getPlaceHolder());
                copiedHand.add(copiedJoker);
            } else {
                copiedHand.add(new Tile(tile.getNumber(), tile.getColor()));
            }
        }
        player.getHand().setTiles(copiedHand);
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
                String color = parts[0];
                if (color.equalsIgnoreCase("JOKER")) {
                    tiles.add(new Joker());
                } else {
                    int number = Integer.parseInt(parts[1]);
                    tiles.add(new Tile(number, color));
                }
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
