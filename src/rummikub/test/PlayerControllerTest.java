//package rummikub.test;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import rummikub.game.controller.GameManager;
//import rummikub.game.controller.PlayerController;
//import rummikub.game.model.*;
//
//import java.io.ByteArrayInputStream;
//import java.util.List;
//import java.util.Scanner;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//public class PlayerControllerTest {
//    private GameManager gameManager;
//    private PlayerController playerController;
//    private Player player;
//    private Board board;
//    private Deck deck;
//
//    @BeforeEach
//    public void setUp() {
//        board = new Board();
//        deck = new Deck();
//        player = new Player("Alice") {
//            @Override
//            public boolean playTile(Tile tile, Board board) {
//                return false;
//            }
//        };
//        gameManager = new GameManager(board, deck, List.of(player));
//        playerController = new PlayerController(gameManager);
//    }
//
//    @Test
//    public void testHandlePlayerMove_AddValidSetWithHandUpdate() {
//        // Input for a valid set from the player's hand
//        String input = "RED 1, RED 2, RED 3\n\n";
//        System.setIn(new ByteArrayInputStream(input.getBytes()));
//
//        // Setup player hand
//        player.getHand().getTiles().addAll(List.of(
//                new Tile(1, "RED", false),
//                new Tile(2, "RED", false),
//                new Tile(3, "RED", false),
//                new Tile(5, "BLUE", false) // Extra tile to remain in hand
//        ));
//
//        // Call the method
//        playerController.handlePlayerMove(player, new Scanner(System.in));
//
//        // Verify the board state
//        assertEquals(1, board.getSets().size(), "A valid set should be added to the board.");
//        Set resultingSet = board.getSets().get(0);
//        assertEquals(3, resultingSet.getTiles().size(), "The board should contain the valid set.");
//        assertTrue(resultingSet.getTiles().containsAll(List.of(
//                new Tile(1, "RED", false),
//                new Tile(2, "RED", false),
//                new Tile(3, "RED", false)
//        )));
//
//        // Verify the player's hand
//        assertEquals(1, player.getHand().getTiles().size(), "Only unused tiles should remain in the player's hand.");
//        assertTrue(player.getHand().getTiles().contains(new Tile(5, "BLUE", false)), "Remaining tile should be BLUE 5.");
//    }
//
//    @Test
//    public void testHandlePlayerMove_AddTilesToExistingSet() {
//        // Setup existing board
//        board.getSets().add(new Set(List.of(
//                new Tile(1, "RED", false),
//                new Tile(2, "RED", false),
//                new Tile(3, "RED", false)
//        )));
//
//        // Input to add a valid tile to the existing set
//        String input = "RED 4\n\n"; // Add RED 4 to the existing set
//        System.setIn(new ByteArrayInputStream(input.getBytes()));
//
//        // Setup player hand
//        player.getHand().getTiles().addAll(List.of(
//                new Tile(4, "RED", false)
//        ));
//
//        // Call the method
//        playerController.handlePlayerMove(player, new Scanner(System.in));
//
//        // Verify the board state
//        assertEquals(1, board.getSets().size(), "The existing set should be updated.");
//        Set updatedSet = board.getSets().get(0);
//        assertEquals(4, updatedSet.getTiles().size(), "The set should now have 4 tiles.");
//        assertTrue(updatedSet.getTiles().containsAll(List.of(
//                new Tile(1, "RED", false),
//                new Tile(2, "RED", false),
//                new Tile(3, "RED", false),
//                new Tile(4, "RED", false)
//        )));
//
//        // Verify the player's hand
//        assertTrue(player.getHand().getTiles().isEmpty(), "The player's hand should now be empty.");
//    }
//
//    @Test
//    public void testHandlePlayerMove_InvalidRearrangement() {
//        // Setup existing board
//        board.getSets().add(new Set(List.of(
//                new Tile(1, "RED", false),
//                new Tile(2, "RED", false),
//                new Tile(3, "RED", false)
//        )));
//
//        // Invalid input: attempt to split the set incorrectly
//        String input = "RED 1, RED 2\nRED 3, BLUE 5\n"; // Invalid rearrangement
//        System.setIn(new ByteArrayInputStream(input.getBytes()));
//
//        // Setup player hand
//        player.getHand().getTiles().addAll(List.of(
//                new Tile(5, "BLUE", false)
//        ));
//
//        // Call the method
//        playerController.handlePlayerMove(player, new Scanner(System.in));
//
//        // Verify the board state remains unchanged
//        assertEquals(1, board.getSets().size(), "The board should remain unchanged after an invalid rearrangement.");
//        Set originalSet = board.getSets().get(0);
//        assertEquals(3, originalSet.getTiles().size(), "The original set should remain intact.");
//        assertTrue(originalSet.getTiles().containsAll(List.of(
//                new Tile(1, "RED", false),
//                new Tile(2, "RED", false),
//                new Tile(3, "RED", false)
//        )));
//
//        // Verify the player's hand remains unchanged
//        assertEquals(1, player.getHand().getTiles().size(), "The player's hand should remain unchanged.");
//        assertTrue(player.getHand().getTiles().contains(new Tile(5, "BLUE", false)), "Tile BLUE 5 should still be in the player's hand.");
//    }
//
//
//    @Test
//public void testHandlePlayerMove_AddValidSet() {
//    // Prepare input for a valid set
//    String input = "RED 1, RED 2, RED 3\n\n";
//    System.setIn(new ByteArrayInputStream(input.getBytes()));
//
//    // Setup player's hand with the tiles to form a valid set
//    player.getHand().getTiles().addAll(List.of(
//        new Tile(1, "RED", false),
//        new Tile(2, "RED", false),
//        new Tile(3, "RED", false)
//    ));
//
//    // Call the method
//    playerController.handlePlayerMove(player, new Scanner(System.in));
//
//    // Verify the board state
//    assertEquals(1, board.getSets().size(), "A valid set should be added to the board.");
//    Set resultingSet = board.getSets().get(0);
//    assertEquals(3, resultingSet.getTiles().size(), "The set on the board should have 3 tiles.");
//    assertTrue(resultingSet.getTiles().containsAll(List.of(
//        new Tile(1, "RED", false),
//        new Tile(2, "RED", false),
//        new Tile(3, "RED", false)
//    )));
//
//    // Verify the player's hand is empty
//    assertTrue(player.getHand().getTiles().isEmpty(), "The player's hand should now be empty.");
//}
//
//
//}
