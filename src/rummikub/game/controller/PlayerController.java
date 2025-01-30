package rummikub.game.controller;

import rummikub.game.model.Deck;
import rummikub.game.model.Joker;
import rummikub.game.model.Player;
import rummikub.game.model.Tile;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller class for managing player actions in the Rummikub game.
 */
public class PlayerController {

    /**
     * Default constructor for PlayerController.
     */
    public PlayerController() {
    }

    /**
     * Removes specified tiles from the player's hand.
     *
     * @param player       The player whose hand is being modified.
     * @param tilesToRemove The list of tiles to remove from the player's hand.
     * @return true if all specified tiles were successfully removed, false otherwise.
     */
    public boolean removeTilesFromHand(Player player, List<Tile> tilesToRemove) {
        List<Tile> updatedHand = new ArrayList<>(player.getHand().getTiles());
        for (Tile tile : tilesToRemove) {
            if(!updatedHand.remove(tile)){
                System.out.println("Failed to remove tile: " + tile);
                return false;
            }
            System.out.println("Successfully removed tile: " + tile);
        }
        player.getHand().setTiles(updatedHand);
        System.out.println("Updated hand: " + player.getHand().getTiles());
        return true;
    }

    /**
     * Draws a tile from the deck and adds it to the player's hand.
     *
     * @param player The player who is drawing a tile.
     * @param deck   The deck from which the tile is drawn.
     */
    public void drawTile(Player player, Deck deck) {
        Tile drawnTile = deck.drawTile();
        if (drawnTile != null) {
            player.getHand().addTile(drawnTile);
            System.out.println(player.getName() + " drew a tile: " + drawnTile);
            System.out.println("Updated hand: " + player.getHand().getTiles());
        } else {
            System.out.println("The deck is empty! No tile could be drawn.");
        }
    }

    /**
     * Creates a deep copy of a given list of tiles representing a player's hand.
     *
     * @param originalHand The original list of tiles to copy.
     * @return A deep copy of the original hand.
     */
    public List<Tile> deepCopyHand(List<Tile> originalHand) {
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
}
