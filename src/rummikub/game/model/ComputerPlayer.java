package rummikub.game.model;

import rummikub.game.controller.PlayerController;
import rummikub.game.controller.BoardController;

import java.util.ArrayList;
import java.util.List;

public class ComputerPlayer extends Player {
    private final BoardController boardController;
    private final PlayerController playerController;

    public ComputerPlayer(String name, BoardController boardController, PlayerController playerController) {
        super(name);
        this.boardController = boardController;
        this.playerController = playerController;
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

    private boolean playInitialMeld(Board board) {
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

    private boolean playSetsFromHand(Board board) {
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


    private boolean playTilesToBoardSets(Board board) {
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


    private int calculateSetPoints(Set set) {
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
