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
    private Player player;// Added PlayerController


    public GameManager(Game game, Board board, Deck deck, List<Player> players) {
        this.board = board;
        this.game = game;
        this.deck = deck;
        this.players = players;
        this.currentPlayerIndex = 0;
        this.turnTimer = new Timer();
        this.boardController = new BoardController(board);
        this.playerController=new PlayerController();
    }


    // Set: 1 2  3 /  3 4 5     123  345
    // place RED 3 in set 1

    public void nextTurn() {
        Player currentPlayer = players.get(currentPlayerIndex);
        System.out.println("It's " + currentPlayer.getName() + "'s turn. You have 30 seconds!");
        boardController.displayBoard();
        System.out.println(currentPlayer.getName() + " hand: " + currentPlayer.getHand().getTiles());

        List<Set> originalBoardState = boardController.deepCopyBoardSets(board.getSets());
        boolean hasPlacedTile = false;

        Scanner scanner = new Scanner(System.in);
        long turnStartTime = System.currentTimeMillis();


        while ((System.currentTimeMillis() - turnStartTime) < TURN_TIME_LIMIT * 1000) {
            System.out.println("Enter your action (e.g., 'place set RED 1, RED 2, RED 3' or 'end turn'): ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("end turn")) {
                break;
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


    private void removeTilesFromHand(Player currentPlayer, List<Tile> tilesToPlace) {
        List<Tile> updatedHand = new ArrayList<>(currentPlayer.getHand().getTiles());
        for (Tile tileToPlace : tilesToPlace) {
            boolean removed = updatedHand.removeIf(handTile ->
                    (handTile instanceof Joker && tileToPlace instanceof Joker) ||
                            (!(handTile instanceof Joker) && !(tileToPlace instanceof Joker) &&
                                    handTile.getNumber() == tileToPlace.getNumber() &&
                                    handTile.getColor().equals(tileToPlace.getColor()))
            );

            if (!removed) {
                System.out.println("Failed to remove tile: " + tileToPlace);
            } else {
                System.out.println("Successfully removed tile: " + tileToPlace);
            }
        }
        currentPlayer.getHand().setTiles(updatedHand);
        System.out.println("Updated hand: " + currentPlayer.getHand().getTiles());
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
