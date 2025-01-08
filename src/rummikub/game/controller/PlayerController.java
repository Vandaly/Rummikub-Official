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
                String[] parts = desc.split(" ");
                int number = Integer.parseInt(parts[1]);
                String color = parts[0];
                tiles.add(new Tile(number, color, false));
            }
        } catch (Exception e) {
            System.out.println("Error parsing tiles: " + e.getMessage());
        }
        return tiles;
    }
}
