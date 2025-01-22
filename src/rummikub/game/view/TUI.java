package rummikub.game.view;

import rummikub.game.controller.GameManager;
import rummikub.game.model.Game;
import rummikub.game.model.Player;
import rummikub.game.model.Set;
import rummikub.game.model.Tile;

import java.util.List;


public class TUI {
    public static void main(String[] args) {
        List<Player> players = List.of(
                new Player("Alice") {
                    @Override
                    public boolean playSet(Set set, rummikub.game.model.Board board) {
                        return board.addNewSet(List.of(set),this);
                    }
                },
                new Player("Bob") {
                    @Override
                    public boolean playSet(Set set, rummikub.game.model.Board board) {
                        return board.addNewSet(List.of(set),this);
                    }
                }
        );

        Game game = new Game(players);
        game.setupGame();

        GameManager gameManager = new GameManager(game, game.getBoard(), game.getDeck(), game.getPlayers());

        System.out.println("Game started!");
        while (!game.isGameOver()) {
            gameManager.nextTurn();

            if (game.isGameOver()) {
                break;
            }
        }

        game.endGame();

    }
}
