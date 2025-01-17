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
        this.boardController = new BoardController(board);
    }


    // Set: 1 2  3 /  3 4 5     123  345
    // place RED 3 in set 1

    public void nextTurn() {
        Player currentPlayer = players.get(currentPlayerIndex);
        System.out.println("It's " + currentPlayer.getName() + "'s turn. You have 30 seconds!");
        boardController.displayBoard();
        System.out.println(currentPlayer.getName() + " hand: " + currentPlayer.getHand().getTiles());

        List<Set> originalBoardState = deepCopyBoardSets(board.getSets());
        List<Tile> originalHand = deepCopyPlayerHand(currentPlayer.getHand().getTiles());

        Scanner scanner = new Scanner(System.in);
        boolean turnEnded = false;
        long turnStartTime = System.currentTimeMillis();

        while (!turnEnded && (System.currentTimeMillis() - turnStartTime) < TURN_TIME_LIMIT * 1000) {
            System.out.println("Enter your action (e.g., 'place set RED 1, RED 2, RED 3' or 'end turn'): ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("end turn")) {
                turnEnded = true;
            } else if (input.startsWith("place set")) {
                List<Tile> tilesToPlace = parseTiles(input.replace("place set ", ""), currentPlayer.getHand().getTiles());
                if (!tilesToPlace.isEmpty() && currentPlayer.getHand().containsAll(tilesToPlace)) {
                    if (board.addNewSet(tilesToPlace)) {
                        currentPlayer.getHand().getTiles().removeAll(tilesToPlace);
                        System.out.println("Set placed successfully: " + tilesToPlace);
                        System.out.println("Remaining hand: " + currentPlayer.getHand().getTiles());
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

        if (!turnEnded) {
            System.out.println(currentPlayer.getName() + "'s time is up!");
        }

        if (board.isValid()) {
            System.out.println("Board modifications are valid. Turn ended successfully.");
        } else {
            System.out.println("Invalid modifications to the board! Reverting to the original state.");
            revertState(originalBoardState, originalHand, currentPlayer);
        }

        moveToNextPlayer();
    }


    private List<Set> deepCopyBoardSets(List<Set> originalSets) {
        List<Set> copiedSets = new ArrayList<>();
        for (Set set : originalSets) {
            copiedSets.add(new Set(new ArrayList<>(set.getTiles())));
        }
        return copiedSets;
    }

    private List<Tile> deepCopyPlayerHand(List<Tile> originalHand) {
        List<Tile> copiedHand = new ArrayList<>();
        for (Tile tile : originalHand) {
            if (tile instanceof Joker) {
                Joker originalJoker = (Joker) tile;
                Joker copiedJoker = new Joker();
                List<Tile> copiedPlaceholders = new ArrayList<>();
                for (Tile placeholder : originalJoker.getPlaceHolders()) {
                    copiedPlaceholders.add(new Tile(placeholder.getNumber(), placeholder.getColor()));
                }
                copiedJoker.setPlaceHolders(copiedPlaceholders);
                copiedHand.add(copiedJoker);
            } else {
                copiedHand.add(new Tile(tile.getNumber(), tile.getColor()));
            }
        }
        return copiedHand;
    }




    private void moveToNextPlayer() {
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
    }

    private void revertState(List<Set> originalSets, List<Tile> originalHand, Player player) {
        board.setSets(originalSets);

        List<Tile> copiedHand = new ArrayList<>();
        for (Tile tile : originalHand) {
            if (tile instanceof Joker) {
                Joker originalJoker = (Joker) tile;
                Joker copiedJoker = new Joker();
                copiedJoker.setPlaceHolders(new ArrayList<>(originalJoker.getPlaceHolders()));
                copiedHand.add(copiedJoker);
            } else {
                copiedHand.add(new Tile(tile.getNumber(), tile.getColor()));
            }
        }
        player.getHand().setTiles(copiedHand);
    }



    private List<Tile> parseTiles(String input, List<Tile> handTiles) {
        List<Tile> tilesToPlace = new ArrayList<>();
        String[] tileDescriptions = input.split(", ");
        for (String desc : tileDescriptions) {
            String[] parts = desc.split(" ");
            String color = parts[0];
            int number = Integer.parseInt(parts[1]);
            Tile tile = handTiles.stream()
                    .filter(t -> t.getColor().equalsIgnoreCase(color) && t.getNumber() == number)
                    .findFirst()
                    .orElse(null);
            if (tile != null) {
                tilesToPlace.add(tile);
            } else {
                System.out.println("Tile " + color + " " + number + " not found in hand.");
            }
        }
        return tilesToPlace;
    }



}
