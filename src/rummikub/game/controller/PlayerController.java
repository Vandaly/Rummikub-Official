package rummikub.game.controller;

import rummikub.game.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class PlayerController {
    private final GameManager gameManager;

    public PlayerController(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    public void handlePlayerMove(Player player, Scanner scanner) {
        System.out.println("Board: " + gameManager.getBoard().getSets());
        System.out.println(player.getName() + "'s Hand: " + player.getHand().getTiles());
        System.out.println("Enter tiles to take from the board (e.g., 'RED 3, BLUE 4'):");
        String inputBoard = scanner.nextLine();
        List<Tile> tilesFromBoard = parseTiles(inputBoard);
        if (tilesFromBoard.isEmpty()) {
            System.out.println("No valid tiles selected from the board.");
            return;
        }
        System.out.println("Enter tiles to add from your hand (e.g., 'YELLOW 5') or press Enter to skip:");
        String inputHand = scanner.nextLine();
        List<Tile> tilesFromHand = parseTiles(inputHand);
        if (!gameManager.modifyBoard(player, tilesFromBoard, tilesFromHand)) {
            System.out.println("Failed to modify the board.");
        }
    }

    private List<Tile> parseTiles(String input) {
    List<Tile> tiles = new ArrayList<>();
    if (input == null || input.isBlank()) {
        return tiles;
    }

    try {
        String[] tileDescriptions = input.split(", ");
        for (String desc : tileDescriptions) {
            if (desc.equalsIgnoreCase("JOKER")) {
                tiles.add(new Joker());
            } else {
                String[] parts = desc.split(" ");
                if (parts.length != 2) {
                    throw new IllegalArgumentException("Invalid tile format: " + desc);
                }
                String color = parts[0];
                int number = Integer.parseInt(parts[1]);
                tiles.add(new Tile(number, color));
            }
        }
    } catch (Exception e) {
        System.out.println("Error parsing tiles: " + e.getMessage());
    }
    return tiles;
}


public void handleJokerRetrieval(Player player, Joker joker, Tile replacementTile) {
    if (!player.hasPlayedInitialMeld()) {
        System.out.println("You must play your initial meld before retrieving a Joker.");
        return;
    }

    // Attempt to retrieve the Joker and replace it with `replacementTile`
    if (gameManager.getBoard().replaceJoker(joker, replacementTile)) {
        player.useTileFromRack(replacementTile); // This method should remove the tile from the player's rack
        System.out.println("Joker retrieved and replaced successfully.");
    } else {
        System.out.println("Failed to replace Joker.");
    }
}

public void handleJokerPlacement(Player player, Joker joker, Tile tileFromRack) {
    if (!player.getHand().contains(tileFromRack)) {
        System.out.println("You don't have the specified tile in your rack.");
        return;
    }

    boolean placedSuccessfully = false;
    List<Set> boardSets = gameManager.getBoard().getSets();

    for (Set set : boardSets) {
        // Temporarily add the Joker to the set at all possible positions
        for (int i = 0; i <= set.getTiles().size(); i++) {
            set.getTiles().add(i, joker);

            if (set.isValid()) {
                placedSuccessfully = true;
                System.out.println("Joker successfully placed in set: " + set);
                break;
            } else {
                set.getTiles().remove(i); // Revert the temporary addition
            }
        }

        if (placedSuccessfully) break;
    }

    if (!placedSuccessfully) {
        // Try creating a new set with the Joker and the tile
        Set newSet = new Set();
        newSet.addTile(joker);
        newSet.addTile(tileFromRack);

        if (newSet.isValid()) {
            gameManager.getBoard().getSets().add(newSet);
            System.out.println("New set with Joker created successfully: " + newSet);
            placedSuccessfully = true;
        }
    }

    if (placedSuccessfully) {
        player.getHand().removeTile(tileFromRack);
    } else {
        System.out.println("Failed to place Joker in any existing set or create a new valid set.");
    }
}





}
