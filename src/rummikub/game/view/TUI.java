package rummikub.game.view;

import rummikub.game.controller.GameManager;
import rummikub.game.model.Game;
import rummikub.game.model.Player;
import rummikub.game.model.Tile;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TUI {
    public static void main(String[] args) {
        // Initialize players
        List<Player> players = List.of(
            new Player("Alice") {
                @Override
                public boolean playTile(Tile tile, rummikub.game.model.Board board) {
                    return board.addNewSet(List.of(tile));
                }
            },
            new Player("Bob") {
                @Override
                public boolean playTile(Tile tile, rummikub.game.model.Board board) {
                    return board.addNewSet(List.of(tile));
                }
            }
        );

        // Create the Game instance
        Game game = new Game(players);
        game.setupGame();

        GameManager gameManager = new GameManager(game.getBoard(), game.getDeck(), game.getPlayers());

        System.out.println("Game started!");

        Scanner scanner = new Scanner(System.in);

        while (!game.isGameOver()) {
            Player currentPlayer = game.getCurrentPlayer();

            System.out.println("\nCurrent Board:");
            game.getBoard().getSets().forEach(System.out::println);
            System.out.println(currentPlayer.getName() + "'s Hand: " + currentPlayer.getHand().getTiles());

            System.out.println("Enter tiles to place on the board (e.g., 'RED 3, BLUE 4') or type 'draw' to draw a tile:");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("draw")) {
                try {
                    Tile drawnTile = gameManager.drawTileForPlayer(currentPlayer);
                    System.out.println(currentPlayer.getName() + " drew a tile: " + drawnTile);
                } catch (IllegalStateException e) {
                    System.out.println(e.getMessage());
                }
            } else {
                List<Tile> tilesToPlace = parseTiles(input);

                if (!tilesToPlace.isEmpty() && gameManager.validateAndPlayTiles(currentPlayer, tilesToPlace)) {
                    System.out.println("Successfully placed tiles on the board.");
                } else {
                    System.out.println("Invalid move or tiles not in your hand.");
                }
            }

            if (!game.isGameOver()) {
                game.nextTurn();
            }
        }

        game.endGame();
    }

    private static List<Tile> parseTiles(String input) {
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
