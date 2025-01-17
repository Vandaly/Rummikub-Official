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
        boolean hasPlacedTile = false;

        while (!turnEnded && (System.currentTimeMillis() - turnStartTime) < TURN_TIME_LIMIT * 1000) {
            System.out.println("Enter your action (e.g., 'place set RED 1, RED 2, RED 3' or 'end turn'): ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("end turn")) {
                turnEnded = true;

            } else if (input.startsWith("place set")) {

                List<Tile> tilesToPlace = parseTiles(input.replace("place set", "").trim());
                if (!tilesToPlace.isEmpty() && currentPlayer.getHand().containsAll(tilesToPlace)) {
                    boolean isSameColor = isSetSameColor(tilesToPlace);

                    for (Tile tile : tilesToPlace) {
                        if (tile instanceof Joker) {
                            Joker joker = (Joker) tile;

                            if (isSameColor) {
                                Tile placeholder = determineSinglePlaceholder(tilesToPlace);
                                if (placeholder != null) {
                                    joker.setPlaceHolders(Collections.singletonList(placeholder));

                                } else {
                                    System.out.println("No placeholder assigned to Joker (no gaps in the sequence).");
                                }
                            } else {
                                List<Tile> placeholders = determineGroupPlaceholders(tilesToPlace);
                                joker.setPlaceHolders(placeholders);
                            }
                        }
                    }

                    if (board.addNewSet(tilesToPlace)) {
                        List<Tile> updatedHand = new ArrayList<>(currentPlayer.getHand().getTiles());
                        for (Tile tileToPlace : tilesToPlace) {
                            boolean removed = false;

                            for (int i = 0; i < updatedHand.size(); i++) {
                                Tile handTile = updatedHand.get(i);

                                if (handTile instanceof Joker && tileToPlace instanceof Joker) {
                                    updatedHand.remove(i);
                                    removed = true;
                                    break;

                                } else if (!(handTile instanceof Joker) && !(tileToPlace instanceof Joker)) {
                                    if (handTile.getNumber() == tileToPlace.getNumber() &&
                                            handTile.getColor().equals(tileToPlace.getColor())) {
                                        updatedHand.remove(i);
                                        removed = true;
                                        break;
                                    }
                                }
                            }

                            if (!removed) {
                                System.out.println("Failed to remove tile: " + tileToPlace);
                            } else {
                                System.out.println("Successfully removed tile: " + tileToPlace);
                            }
                        }

                        currentPlayer.getHand().setTiles(updatedHand);
                        System.out.println("Updated hand reference: " + currentPlayer.getHand().getTiles());


                        System.out.println("Set placed successfully: " + tilesToPlace);
                        System.out.println("Remaining hand: " + currentPlayer.getHand().getTiles());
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

        if (!turnEnded) {
            System.out.println(currentPlayer.getName() + "'s time is up!");
        }
        if (!hasPlacedTile) {
            Tile drawnTile = deck.drawTile();
            if (drawnTile != null) {
                currentPlayer.getHand().addTile(drawnTile);
                System.out.println(currentPlayer.getName() + " drew a tile: " + drawnTile);
                System.out.println("Updated hand: " + currentPlayer.getHand().getTiles());
            } else {
                System.out.println("The deck is empty! No tile could be drawn.");
            }
        }

        if (board.isValid()) {
            System.out.println("Board modifications are valid. Turn ended successfully.");
        } else {
            System.out.println("Invalid modifications to the board! Reverting to the original state.");
            revertState(originalBoardState, originalHand, currentPlayer);
        }

        moveToNextPlayer();
    }


    private boolean isSetSameColor(List<Tile> tiles) {
        String color = null;
        for (Tile tile : tiles) {
            if (!(tile instanceof Joker)) {
                if (color == null) {
                    color = tile.getColor();
                } else if (!color.equals(tile.getColor())) {
                    return false;
                }
            }
        }
        return true;
    }

    private Tile determineSinglePlaceholder(List<Tile> tiles) {
        List<Integer> numbers = new ArrayList<>();
        String color = null;

        for (Tile tile : tiles) {
            if (!(tile instanceof Joker)) {
                numbers.add(tile.getNumber());
                color = tile.getColor();
            }
        }

        if (numbers.isEmpty() || color == null) {
            System.out.println("Error: No valid non-Joker tiles to determine placeholders.");
            return null;
        }

        Collections.sort(numbers);

        for (int i = 0; i < numbers.size() - 1; i++) {
            int current = numbers.get(i);
            int next = numbers.get(i + 1);

            if (next - current > 1) {
                return new Tile(current + 1, color);
            }
        }

        System.out.println("No gap detected in sequence.");
        return null;
    }


    private List<Tile> determineGroupPlaceholders(List<Tile> tiles) {
        List<String> existingColors = new ArrayList<>();
        int groupNumber = -1;

        for (Tile tile : tiles) {
            if (!(tile instanceof Joker)) {
                existingColors.add(tile.getColor());
                groupNumber = tile.getNumber();
            }
        }

        List<Tile> placeholders = new ArrayList<>();
        for (String color : Arrays.asList("RED", "BLUE", "YELLOW", "BLACK")) {
            if (!existingColors.contains(color)) {
                placeholders.add(new Tile(groupNumber, color));
            }
        }

        return placeholders;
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
