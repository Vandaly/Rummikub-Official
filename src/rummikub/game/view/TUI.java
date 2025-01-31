package rummikub.game.view;

import rummikub.game.controller.GameManager;
import rummikub.game.controller.BoardController;
import rummikub.game.controller.PlayerController;
import rummikub.game.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * A Text-Based User Interface (TUI) for playing Rummikub.
 * This class handles user interaction, game setup, and game progression.
 */
public class TUI {

    /**
     * The main entry point for the Rummikub game.
     * It initializes the game, gathers player input, and manages the game loop.
     *
     * @param args Command-line arguments (not used).
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Player> players = new ArrayList<>();
        Board board = new Board();
        BoardController boardController = new BoardController(board);
        PlayerController playerController = new PlayerController();

        System.out.println("Welcome to Rummikub!");
        System.out.print("Enter the number of players: ");
        int numberOfPlayers = Integer.parseInt(scanner.nextLine().trim());

        // Collect player information and initialize players
        for (int i = 1; i <= numberOfPlayers; i++) {
            System.out.print("Enter the name of player " + i + " (type 'c' for a bot): ");
            String playerName = scanner.nextLine().trim();

            if (playerName.equalsIgnoreCase("c")) {
                players.add(new ComputerPlayer("Computer " + i, boardController, playerController));
            } else {
                players.add(new Player(playerName) {
                    @Override
                    public boolean playSet(Set set, Board board) {
                        return board.addNewSet(List.of(set), this);
                    }
                });
            }
        }

        // Initialize game components
        Game game = new Game(players);
        game.setupGame();
        GameManager gameManager = new GameManager(game, game.getBoard(), game.getDeck(), players);

        System.out.println("Game setup complete! Each player has been dealt 14 tiles.");
        System.out.println("Game started!");

        // Game loop
        while (!game.isRoundOver()) {
            gameManager.nextTurn();
        }

        // End the game
        game.endGame();

        // Calculate and display final scores
        System.out.println("\nFinal Scores:");
        String scores = game.calculateScores();
        System.out.println(scores);

        scanner.close();
    }
}
