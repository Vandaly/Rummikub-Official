package rummikub.game.model;

import rummikub.game.controller.PlayerController;
import rummikub.game.controller.BoardController;
import rummikub.network.Protocol;

import java.util.*;

public class ComputerPlayer extends Player {
    private BoardController boardController;
    private PlayerController playerController;
    private Board board;
    public ComputerPlayer(String name, BoardController boardController, PlayerController playerController) {
        super(name);
        this.boardController = boardController;
        this.playerController = playerController;
    }
    public ComputerPlayer(String name){
        super(name);
        this.board = new Board();
    }
    public void updateHand(String handData){
        super.hand.getTiles().clear();
        handData = handData.replace("[","").replace("]","");
        if(handData.isEmpty()) return;
        String[] tilesString = handData.split(Protocol.LIST_SEPARATOR);
        for(String tileString:tilesString){
            super.hand.addTile(parseTile(tileString));
        }
    }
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
    public String makeAutomatedMove(){
        String moves;
        if(!this.hasPlayedInitialMeld()) {
            moves = playInitialMeld();
            if (moves != null) {
                return moves;
            }
            return "[]";
        }
        moves = playSetsFromHand();
        if(moves != null){
            return moves;
        }
        moves = playTilesToBoardSets();
        if(moves != null){
            return moves;
        }
        return "[]";
    }

    public Board getBoard(){return this.board;}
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

    private String playSetsFromHand(){
        List<Tile> hand = super.hand.getTiles();
        hand.sort(Comparator.comparing(Tile::getColor).thenComparing(Tile::getNumber));
        for (int i = 0; i < hand.size(); i++) {
            for (int j = i + 1; j < hand.size(); j++) {
                for (int k = j + 1; k < hand.size(); k++) {
                    List<Tile> potentialSet = List.of(hand.get(i), hand.get(j), hand.get(k));
                    Set newSet = new Set(potentialSet);
                    if (newSet.isValid()) {
                        int setIndex = this.board.getSets().size();
                        return toProtocolFormatPlace(newSet,setIndex);
                    }
                }
            }
        }
        return null;
    }
    private String playTilesToBoardSets() {
        if(!this.hasPlayedInitialMeld()){
            return null;
        }
        for (Tile tile : this.hand.getTiles()) {
            for (int setIndex = 0; setIndex < board.getSets().size(); setIndex++) {
                Set set = board.getSets().get(setIndex);
                if (set.canAddTile(tile)) {
                    int indexInTileSet =set.getTiles().size();
                    Set tempSet = new Set(set.getTiles());
                    tempSet.getTiles().add(tile);
                    if(!tempSet.isValid()) indexInTileSet = 0;
                    this.hand.getTiles().remove(tile);
                    return "["+Protocol.ACTION_PLACE+","+tile.toProtocolFormat() +","+setIndex+","+indexInTileSet+"]";
                }
            }
        }
        return null;
    }
    private String toProtocolFormatPlace(Set set, int setIndex){
        StringBuilder move = new StringBuilder();
        int tileIndex = 0;
        for(Tile tile:set.getTiles()){
            if(move.length() > 0){
                move.append(",");
            }
            move.append("[P,").append(tile.toProtocolFormat()).append(",").append(setIndex).append(",").append(tileIndex++).append("]");
        }
        return  move.toString();
    }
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
