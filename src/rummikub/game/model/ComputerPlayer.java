package rummikub.game.model;

import rummikub.game.controller.PlayerController;
import rummikub.game.controller.BoardController;
import rummikub.network.Protocol;

import java.util.*;

/**
 * Represents a computer-controlled player in the Rummikub game.
 * The computer player makes automated moves based on its current hand and the board state.
 */
public class ComputerPlayer extends Player {
    private BoardController boardController;
    private PlayerController playerController;
    private Board board;

    /**
     * Creates a computer player with the given name and controllers.
     *
     * @param name             The name of the computer player.
     * @param boardController  The board controller.
     * @param playerController The player controller.
     */
    public ComputerPlayer(String name, BoardController boardController, PlayerController playerController) {
        super(name);
        this.boardController = boardController;
        this.playerController = playerController;
    }

    /**
     * Creates a computer player with only a name, initializing an empty board.
     *
     * @param name The name of the computer player.
     */
    public ComputerPlayer(String name) {
        super(name);
        this.board = new Board();
    }

    /**
     * Updates the player's hand based on received data in protocol format.
     * The hand is cleared first, and then tiles are added from the provided string.
     *
     * @param handData The hand data in protocol format.
     */
    public void updateHand(String handData) {
        super.hand.getTiles().clear();
        handData = handData.replace("[", "").replace("]", "");
        if (handData.isEmpty()) return;
        String[] tilesString = handData.split(Protocol.LIST_SEPARATOR);
        for (String tileString : tilesString) {
            super.hand.addTile(parseTile(tileString));
        }
    }

    /**
     * Fully resets the computer player for a new round.
     * This resets the hand, board, score, and initial meld state.
     */
    public void resetComputerPlayer() {
        System.out.println("Resetting Computer Player: " + this.getName());

        //this.setHand(new Hand(new ArrayList<>()));
        this.updateHand("[]");

        System.out.println("Hand after reset: " + this.getHand().getTiles());

        if (this.board != null) {
            this.board.getSets().clear();
            System.out.println("Cleared board for: " + this.getName());
        } else {
            System.out.println("Warning: Board is null! Board reset skipped.");
        }

        this.setScore(0);
        System.out.println("Score reset for: " + this.getName());

        this.setPlayedInitialMeld(false);
        System.out.println("Initial meld state reset for: " + this.getName());
    }


    /**
     * Updates the board based on received data in protocol format.
     * All current sets on the board are cleared and replaced with the data from the protocol.
     *
     * @param boardData The board data in protocol format.
     */
    public void updateBoard(String boardData) {
        this.board.getSets().clear();
        if (boardData.equals("[]")) return;
        boardData = boardData.substring(1, boardData.length() - 1);
        String[] setsString = boardData.split("\\],\\[");
        for (String setString : setsString) {
            List<Tile> tiles = new ArrayList<>();
            String[] tileStrings = setString.split(",");
            for (String tileString : tileStrings) {
                tiles.add(parseTile(tileString));
            }
            Set set = new Set(tiles);
            set.assignJokerPlaceHolders();
            this.board.getSets().add(set);
        }
    }

    /**
     * Executes an automated move for the computer player.
     * The method first attempts the initial meld, then tries to form new sets from the player's hand,
     * and finally attempts to add tiles to existing sets on the board. If no move is possible, it returns "[]".
     *
     * @return The move in protocol format, or "[]" if no move is made.
     */
    public String makeAutomatedMove() {
        String moves;
        if (!this.hasPlayedInitialMeld()) {
            moves = playInitialMeld();
            if (moves != null) {
                return moves;
            }
            return "[]";
        }
        moves = playSetsFromHand();
        if (moves != null) {
            return moves;
        }
//        moves = playTilesToBoardSets();
//        if(moves != null){
//            return moves;
//        }
        return "[]";
    }

    /**
     * returns the board object.
     *
     * @return The current board.
     */
    public Board getBoard() {
        return this.board;
    }

    /**
     * Attempts to play the initial meld (a valid set worth at least 30 points).
     * The method sorts the player's hand and checks every possible combination of three tiles for a valid set.
     * If a valid set is found, it is played as the initial meld.
     *
     * @return The move in protocol format, or null if no move was made.
     */
    public String playInitialMeld() {
        List<Tile> hand = super.getHand().getTiles();
        hand.sort(Comparator.comparing(Tile::getColor).thenComparing(Tile::getNumber));
        for (int i = 0; i < hand.size(); i++) {
            for (int j = i + 1; j < hand.size(); j++) {
                for (int k = j + 1; k < hand.size(); k++) {
                    List<Tile> potentialSet = List.of(hand.get(i), hand.get(j), hand.get(k));
                    Set newSet = new Set(potentialSet);
                    if (newSet.isValid() && calculateSetPoints(newSet) >= 30) {
                        this.setPlayedInitialMeld(true);
                        int setIndex = this.board.getSets().size();
                        return toProtocolFormatPlace(newSet, setIndex);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Attempts to form new sets from the player's hand.
     * This method checks for every possible combination of three tiles in the hand to form a valid set.
     * If a valid set is found, it is played on the board.
     *
     * @return The move in protocol format, or null if no move was made.
     */
    private String playSetsFromHand() {
        List<Tile> hand = getHand().getTiles();
        hand.sort(Comparator.comparing(Tile::getColor).thenComparing(Tile::getNumber));
        for (int i = 0; i < hand.size(); i++) {
            for (int j = i + 1; j < getHand().size(); j++) {
                for (int k = j + 1; k < hand.size(); k++) {
                    List<Tile> potentialSet = List.of(hand.get(i), hand.get(j), hand.get(k));
                    Set newSet = new Set(potentialSet);
                    if (newSet.isValid()) {
                        int setIndex = this.board.getSets().size();
                        return toProtocolFormatPlace(newSet, setIndex);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Attempts to add tiles from the player's hand to existing board sets.
     * This method checks if any tile in the player's hand can be added to an existing set on the board.
     * If a tile can be added, it is placed and the tile is removed from the hand.
     *
     * @return The move in protocol format, or null if no move was made.
     */
    private String playTilesToBoardSets() {
        if (!this.hasPlayedInitialMeld()) {
            return null;
        }
        for (Tile tile : this.hand.getTiles()) {
            for (int setIndex = 0; setIndex < board.getSets().size(); setIndex++) {
                Set set = board.getSets().get(setIndex);
                if (set.canAddTile(tile)) {
                    int indexInTileSet = set.getTiles().size();
                    Set tempSet = new Set(set.getTiles());
                    tempSet.getTiles().add(tile);
                    if (!tempSet.isValid()) indexInTileSet = 0;
                    this.hand.getTiles().remove(tile);
                    return "[" + Protocol.ACTION_PLACE + "," + tile.toProtocolFormat() + "," + setIndex + "," + indexInTileSet + "]";
                }
            }
        }
        return null;
    }

    /**
     * Converts a set placement into protocol format.
     * This method creates a protocol-compliant string representation of the tiles placed on the board.
     *
     * @param set      The set to convert.
     * @param setIndex The index of the set on the board.
     * @return A string representing the set in protocol format.
     */
    private String toProtocolFormatPlace(Set set, int setIndex) {
        StringBuilder move = new StringBuilder();
        int tileIndex = 0;
        for (Tile tile : set.getTiles()) {
            if (move.length() > 0) {
                move.append(",");
            }
            move.append("[P,").append(tile.toProtocolFormat()).append(",").append(setIndex).append(",").append(tileIndex++).append("]");
        }
        return move.toString();
    }

    /**
     * Parses a tile from protocol format.
     * This method converts a protocol string representation of a tile into a `Tile` object.
     *
     * @param tileData The tile data in protocol format.
     * @return The parsed `Tile` object.
     */
    private Tile parseTile(String tileData) {
        if (tileData.equals("J")) {
            return new Joker(); // Joker tile
        }
        char colorCode = tileData.charAt(0);
        String value = tileData.substring(1);
        int number = Integer.parseInt(value);
        String color = switch (colorCode) {
            case 'R' -> "RED";
            case 'B' -> "BLACK";
            case 'Y' -> "YELLOW";
            case 'b' -> "BLUE";
            default -> throw new IllegalArgumentException("Invalid tile color: " + colorCode);
        };
        return new Tile(number, color);
    }

    /**
     * Executes the player's turn. The method follows a sequence of actions depending on the current
     *
     * @param board            The current game board that holds the sets played by all players.
     * @param deck             The deck from which the player can draw a tile if no valid moves are found.
     * @param playerController The controller responsible for handling actions related to the player's hand.
     */
    public void takeTurn(Board board, Deck deck, PlayerController playerController) {
        if (!this.hasPlayedInitialMeld()) {
            if (playInitialMeld(board)) {
                return;
            }
        } else {
            if (playSetsFromHand(board)) {
                return;
            }
            if (playTilesToBoardSets(board)) {
                return;
            }
        }
        playerController.drawTile(this, deck);
    }

    /**
     * Attempts to play the initial meld (a valid set worth at least 30 points) from the player's hand.
     * The initial meld is a required move that consists of a valid set worth a minimum of 30 points.
     * The method checks all possible combinations of three tiles from the player's hand and determines
     * if they form a valid set that meets the point requirement.
     *
     * @param board The current game board where the initial meld is attempted to be added.
     * @return `true` if a valid initial meld was played, otherwise `false`.
     */
    public boolean playInitialMeld(Board board) {
        List<Tile> hand = new ArrayList<>(this.getHand().getTiles());
        HashSet<Set> visitedSets = new HashSet<>();
        for (int i = 0; i < hand.size(); i++) {
            for (int j = i + 1; j < hand.size(); j++) {
                for (int k = j + 1; k < hand.size(); k++) {
                    List<Tile> potentialSet = List.of(hand.get(i), hand.get(j), hand.get(k));
                    Set newSet = new Set(potentialSet);
                    if (newSet.isValid() && calculateSetPoints(newSet) >= 30) {
                        board.addSets(List.of(newSet));
                        playerController.removeTilesFromHand(this, potentialSet);
                        this.setPlayedInitialMeld(true);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Attempts to form new valid sets from the player's hand and place them on the board.
     * The method evaluates all combinations of three tiles from the player's hand and checks if
     * they form a valid set according to the game's rules. If a valid set is found, it is added
     * to the board, and the corresponding tiles are removed from the player's hand.
     * <p>
     * Precondition: The player has a valid hand and the game board is in a valid state.
     * Postcondition: If a valid set is found, it is placed on the board, and the corresponding tiles are
     * removed from the player's hand. If no valid set can be formed, no changes are made
     * to the board or the player's hand.
     *
     * @param board The current game board where the valid sets should be added.
     * @return {true} if a valid set is successfully formed and added to the board, otherwise {false}.
     */
    public boolean playSetsFromHand(Board board) {
        List<Tile> hand = new ArrayList<>(this.getHand().getTiles());
        System.out.println("Starting to play sets from hand. Total tiles: " + hand.size());

        boolean foundValidSet = false;

        for (int i = 0; i < hand.size(); i++) {
            for (int j = i + 1; j < hand.size(); j++) {
                for (int k = j + 1; k < hand.size(); k++) {
                    List<Tile> potentialSet = List.of(hand.get(i), hand.get(j), hand.get(k));
                    Set newSet = new Set(potentialSet);

                    System.out.println("Trying to form a set with tiles: " + potentialSet);
                    if (newSet.isValid()) {
                        System.out.println("Set is valid: " + newSet);
                        board.addSets(List.of(newSet));

                        if (playerController.removeTilesFromHand(this, potentialSet)) {
                            System.out.println("Removed tiles from hand: " + potentialSet);
                            foundValidSet = true;
                            break;
                        } else {
                            System.out.println("Failed to remove tiles from hand: " + potentialSet);
                        }
                    } else {
                        System.out.println("Set is invalid: " + potentialSet);
                    }
                }
                if (foundValidSet) break;
            }
            if (foundValidSet) break;
        }

        if (!foundValidSet) {
            System.out.println("No valid sets formed.");
        }

        return foundValidSet;
    }

    /**
     * Attempts to add tiles from the player's hand to existing board sets.
     * This method checks if any tile in the player's hand can be added to an existing set on the board.
     * If a tile can be added, it is placed and the tile is removed from the hand.
     *
     * @return The move in protocol format, or null if no move was made.
     */
    public boolean playTilesToBoardSets(Board board) {
        for (Tile tile : new ArrayList<>(this.getHand().getTiles())) {
            for (Set set : board.getSets()) {
                if (set.canAddTile(tile)) {
                    set.addTile(tile);
                    if (playerController.removeTilesFromHand(this, List.of(tile))) {
                        System.out.println("Removed tile from hand: " + tile);
                    } else {
                        System.out.println("Failed to remove tile from hand: " + tile);
                    }
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Calculates the total points of a set.
     * This method sums the points of all tiles in the set, considering jokers as well.
     *
     * @param set The set to calculate the points for.
     * @return The total points of the set.
     */
    public int calculateSetPoints(Set set) {
        return set.getTiles().stream().mapToInt(tile -> {
            if (tile instanceof Joker) {
                Joker joker = (Joker) tile;
                if (!joker.getPlaceHolders().isEmpty()) {
                    return joker.getPlaceHolders().get(0).getNumber();
                }
                return 0;
            } else {
                return tile.getNumber();
            }
        }).sum();
    }


    @Override
    public boolean playSet(Set set, Board board) {
        return false;
    }
}
