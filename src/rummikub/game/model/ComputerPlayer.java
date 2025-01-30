package rummikub.game.model;

import rummikub.game.controller.PlayerController;
import rummikub.game.controller.BoardController;
import rummikub.network.Protocol;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a computer-controlled player in the game of Rummikub.
 * This class extends {Player} and implements automated decision-making for moves.
 */
public class ComputerPlayer extends Player {
    private BoardController boardController;
    private PlayerController playerController;
    private Board board;

    /**
     * Constructs a computer player with the given name and game controllers.
     *
     * @param name            The name of the computer player.
     * @param boardController The board controller for managing board actions.
     * @param playerController The player controller for managing player actions.
     */
    public ComputerPlayer(String name, BoardController boardController, PlayerController playerController) {
        super(name);
        this.boardController = boardController;
        this.playerController = playerController;
    }

    /**
     * Constructs a computer player with the given name and initializes an empty board.
     *
     * @param name The name of the computer player.
     */
    public ComputerPlayer(String name){
        super(name);
        this.board = new Board();
    }

    /**
     * Updates the computer player's hand based on a given string representation.
     *
     * @param handData A string representation of the hand data.
     */
    public void updateHand(String handData){
        this.hand.getTiles().clear();
        handData = handData.replace("[","").replace("]","");
        if(handData.isEmpty()) return;
        String[] tilesString = handData.split(Protocol.LIST_SEPARATOR);
        for(String tileString:tilesString){
            this.hand.addTile(parseTile(tileString));
        }
    }

    /**
     * Updates the board based on a given string representation.
     *
     * @param boardData A string representation of the board data.
     */
    public void updateBoard(String boardData){
        this.board.getSets().clear();
        if (boardData.equals("[]")) return;
        boardData = boardData.substring(1, boardData.length() - 1);
        String[] setStrings = boardData.split("\\],\\[");
        for (String setString : setStrings) {
            List<Tile> tiles = new ArrayList<>();
            String[] tileStrings = setString.split(",");
            for (String tileString : tileStrings) {
                tiles.add(parseTile(tileString));
            }
            this.board.addSets(List.of(new Set(tiles)));
        }

    }

    /**
     * Generates an automated move for the computer player.
     *
     * @return A string representation of the move.
     */
    public String makeAutomatedMove(){
        return null;
    }

    /**
     * Parses a tile from a string representation.
     *
     * @param tileData The string representation of the tile.
     * @return The corresponding {Tile} object.
     */
    private Tile parseTile(String tileData){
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
        return new Tile(number,color);
    }

    /**
     * Handles the computer player's turn, making decisions based on the game state.
     *
     * @param board           The current game board.
     * @param deck            The deck of tiles.
     * @param playerController The player controller to manage actions.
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
     * Attempts to play an initial meld by forming a valid set with a total of 30 or more points.
     *
     * @param board The game board.
     * @return true if a valid initial meld was played, false otherwise.
     */
    public boolean playInitialMeld(Board board) {
        List<Tile> hand = new ArrayList<>(this.getHand().getTiles());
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
     * Attempts to play valid sets from the computer player's hand onto the board.
     *
     * @param board The game board.
     * @return true if at least one valid set was played, false otherwise.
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
     * Attempts to add tiles from the computer player's hand to existing sets on the board.
     *
     * @param board The game board.
     * @return true if a tile was successfully added, false otherwise.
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
     * Calculates the total points of a given set.
     *
     * @param set The set to evaluate.
     * @return The total sum of the tile numbers in the set.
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


    /**
     * Overrides the {playSet} method.
     * Currently returns false as computer players do not play sets manually.
     *
     * @param set   The set to be played.
     * @param board The game board.
     * @return false, as this method is not used for computer players.
     */
    @Override
    public boolean playSet(Set set, Board board) {
        return false;
    }
}
