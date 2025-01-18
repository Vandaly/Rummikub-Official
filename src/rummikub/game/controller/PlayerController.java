package rummikub.game.controller;

import rummikub.game.model.Deck;
import rummikub.game.model.Joker;
import rummikub.game.model.Player;
import rummikub.game.model.Tile;

import java.util.ArrayList;
import java.util.List;

public class PlayerController {

    public PlayerController() {
    }
    public void removeTilesFromHand(Player player, List<Tile> tilesToRemove) {
        List<Tile> updatedHand = new ArrayList<>(player.getHand().getTiles());
        for (Tile tile : tilesToRemove) {
            boolean removed = updatedHand.removeIf(handTile ->
                    (handTile instanceof Joker && tile instanceof Joker) ||
                            (!(handTile instanceof Joker) && !(tile instanceof Joker) &&
                                    handTile.getNumber() == tile.getNumber() &&
                                    handTile.getColor().equals(tile.getColor()))
            );

            if (!removed) {
                System.out.println("Failed to remove tile: " + tile);
            } else {
                System.out.println("Successfully removed tile: " + tile);
            }
        }
        player.getHand().setTiles(updatedHand);
        System.out.println("Updated hand: " + player.getHand().getTiles());
    }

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
