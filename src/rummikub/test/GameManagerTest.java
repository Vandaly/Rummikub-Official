//package rummikub.test;
//
//import org.junit.jupiter.api.Test;
//import rummikub.game.controller.GameManager;
//import rummikub.game.model.*;
//
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//public class GameManagerTest {
//
//    @Test
//    public void testDistributeTiles() {
//        Board board = new Board();
//        Deck deck = new Deck();
//        deck.initialize();
//        deck.shuffle();
//
//        List<Player> players = new ArrayList<>();
//        players.add(new HumanPlayer("Alice"));
//        players.add(new ComputerPlayer("Bot"));
//
//        GameManager gameManager = new GameManager(board, deck, players);
//        game.startGame();
//
//        for (Player player : players) {
//            assertEquals(14, player.getHand().getTiles().size(), "Each player should start with 14 tiles.");
//        }
//    }
//
//@Test
//public void testInvalidMoveRevertsState() {
//    // Initialize the board and player
//    Board board = new Board();
//    board.setSets(new ArrayList<>());
//
//    Player player = new HumanPlayer("Alice");
//    player.getHand().setTiles(new ArrayList<>(Arrays.asList(
//        new Tile(3, "RED"),
//        new Tile(4, "RED"),
//        new Tile(5, "RED")
//    )));
//
//    GameManager gameManager = new GameManager(board, new Deck(), List.of(player));
//
//    // Save the initial state of the board and player's hand
//    List<Set> originalSets = new ArrayList<>(board.getSets());
//    List<Tile> originalHand = new ArrayList<>();
//    for (Tile tile : player.getHand().getTiles()) {
//        originalHand.add(new Tile(tile.getNumber(), tile.getColor())); // Deep copy
//    }
//
//    // Debugging log: Print the original hand before simulating the invalid move
//    System.out.println("DEBUG - Original Hand: " + originalHand);
//
//    // Simulate an invalid move
//    player.getHand().getTiles().add(new Tile(6, "BLUE")); // Invalid tile added
//    gameManager.nextTurn();
//
//    // Debugging logs: Print the board and player's hand after the invalid move
//    System.out.println("DEBUG - Board Sets After Move: " + board.getSets());
//    System.out.println("DEBUG - Player's Hand After Move: " + player.getHand().getTiles());
//
//    // Verify that the board is reverted to its original state
//    assertEquals(originalSets, board.getSets(), "Board should revert to its original state.");
//
//    // Verify that the player's hand contains all original tiles
//    for (Tile tile : originalHand) {
//        assertTrue(player.getHand().getTiles().contains(tile),
//            "Player's hand should still contain original tile: " + tile);
//    }
//
//    // Verify that the player's hand has one additional tile (the penalty tile)
//    assertEquals(originalHand.size() + 1, player.getHand().getTiles().size(),
//        "Player's hand should have one additional tile after the invalid move.");
//}
//
//
//
//
//
//    @Test
//    public void testGameEndsWhenPlayerWins() {
//        Board board = new Board();
//        Deck deck = new Deck();
//        deck.initialize();
//        deck.shuffle();
//
//        Player player = new HumanPlayer("Alice");
//        player.getHand().setTiles(new ArrayList<>()); // Empty hand means Alice has won
//
//        GameManager gameManager = new GameManager(board, deck, List.of(player));
//
//        assertTrue(gameManager.isGameOver(), "Game should end when a player has won.");
//    }
//}
