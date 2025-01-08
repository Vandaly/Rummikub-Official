package rummikub.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rummikub.game.controller.GameManager;
import rummikub.game.controller.PlayerController;
import rummikub.game.model.*;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerControllerTest {
    private GameManager gameManager;
    private PlayerController playerController;
    private Player player;
    private Board board;
    private Deck deck;

    @BeforeEach
    public void setUp() {
        board = new Board();
        deck = new Deck();
        player = new Player("Alice") {
            @Override
            public boolean playTile(Tile tile, Board board) {
                return false;
            }
        };
        gameManager = new GameManager(board, deck, List.of(player));
        playerController = new PlayerController(gameManager);
    }

    @Test
    public void testHandlePlayerMove_AddValidSet() {
        // Prepare the input for the Scanner
        String input = "RED 1, RED 2, RED 3\n\n"; // Tiles from board and no tiles from hand
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        // Setup player hand
        player.getHand().getTiles().addAll(List.of(
                new Tile(1, "RED", false),
                new Tile(2, "RED", false),
                new Tile(3, "RED", false)
        ));

        // Call the method with the simulated input
        playerController.handlePlayerMove(player, new Scanner(System.in));

        // Verify the board state
        assertEquals(1, board.getSets().size(), "A valid set from the player's hand should be added to the board.");
    }

    @Test
    public void testHandlePlayerMove_InvalidMove() {
        // Prepare the input for the Scanner
        String input = "RED 1, BLUE 5\n\n"; // Invalid tiles from board and no tiles from hand
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        // Setup player hand
        player.getHand().getTiles().addAll(List.of(
                new Tile(1, "RED", false),
                new Tile(5, "BLUE", false)
        ));

        // Call the method with the simulated input
        playerController.handlePlayerMove(player, new Scanner(System.in));

        // Verify the board state remains unchanged
        assertEquals(0, board.getSets().size(), "Invalid moves should not modify the board.");
    }
}
