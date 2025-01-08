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

        // TUI.java
GameManager gameManager = new GameManager(game, game.getBoard(), game.getDeck(), game.getPlayers());

        System.out.println("Game started!");

        // Start the game loop
        while (!game.isGameOver()) {
            gameManager.nextTurn(); // Delegate the entire turn logic to GameManager

            if (game.isGameOver()) {
                break;
            }
        }

        game.endGame();


    }
}
