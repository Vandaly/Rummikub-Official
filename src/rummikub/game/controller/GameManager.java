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
    private PlayerController playerController;


    public GameManager(Game game, Board board, Deck deck, List<Player> players) {
        this.board = board;
        this.game = game;
        this.deck = deck;
        this.players = players;
        this.currentPlayerIndex = 0;
        this.turnTimer = new Timer();
        this.boardController = new BoardController(board);
        this.playerController = new PlayerController();
    }


    // Set: 1 2  3 /  3 4 5     123  345
    // place RED 3 in set 1

    public void nextTurn() {
        Player currentPlayer = players.get(currentPlayerIndex);
        System.out.println("It's " + currentPlayer.getName() + "'s turn. You have 30 seconds!");
        boardController.displayBoard();
        System.out.println(currentPlayer.getName() + " hand: " + currentPlayer.getHand().getTiles());

        List<Set> originalBoardState = boardController.deepCopyBoardSets(board.getSets());
        List<Tile> originalHand = playerController.deepCopyHand(currentPlayer.getHand().getTiles());
        boolean hasPlacedTile = false;

        Scanner scanner = new Scanner(System.in);
        long turnStartTime = System.currentTimeMillis();

        while ((System.currentTimeMillis() - turnStartTime) < TURN_TIME_LIMIT * 1000) {
            System.out.println("Enter your action (e.g., 'on set 1 add BLUE 5', 'place set RED 1, RED 2, RED 3', or 'end turn'): ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("end turn")) {
                break;
            } else if (input.startsWith("on set")) {
                hasPlacedTile = handleAddToSet(input, currentPlayer);
            } else if (input.startsWith("place set")) {
                List<Tile> tilesToPlace = parseTiles(input.replace("place set", "").trim());
                if (!tilesToPlace.isEmpty() && currentPlayer.getHand().containsAll(tilesToPlace)) {
                    boardController.assignJokerPlaceholders(tilesToPlace);

                    if (board.addNewSet(tilesToPlace)) {
                        playerController.removeTilesFromHand(currentPlayer, tilesToPlace);
                        System.out.println("Set placed successfully: " + tilesToPlace);
                        hasPlacedTile = true;
                    } else {
                        System.out.println("Invalid set! Could not place on the board.");
                    }
                } else {
                    System.out.println("You do not have all the tiles you are trying to place in your hand!");
                }
            } else {
                System.out.println("Unknown command. Try again.");
            }
        }

        if (!hasPlacedTile) {
            playerController.drawTile(currentPlayer, deck);
        }

        if (!boardController.validateBoard(board)) {
            boardController.revertState(board, originalBoardState);
        }

        moveToNextPlayer();
    }

    private boolean handleAddToSet(String input, Player currentPlayer) {
        try {
            String[] parts = input.split(" ", 5);
            int setIndex = Integer.parseInt(parts[2]) - 1;
            Tile tileToAdd = parseTiles(parts[4]).get(0);

            if (boardController.addTileToSet(board, setIndex, tileToAdd)) {
                playerController.removeTilesFromHand(currentPlayer, List.of(tileToAdd));
                System.out.println("Tile " + tileToAdd + " successfully added to set " + (setIndex + 1));
                return true;
            } else {
                System.out.println("Invalid addition. Tile " + tileToAdd + " cannot be added to set " + (setIndex + 1));
                return false;
            }
        } catch (Exception e) {
            System.out.println("Error processing command: " + e.getMessage());
            return false;
        }
    }


    private void moveToNextPlayer() {
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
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


}
