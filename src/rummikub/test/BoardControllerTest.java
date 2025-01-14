//package rummikub.test;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import rummikub.game.controller.BoardController;
//import rummikub.game.model.*;
//
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//public class BoardControllerTest {
//    private BoardController boardController;
//    private Board board;
//
//    @BeforeEach
//    public void setUp() {
//        board = new Board();
//        boardController = new BoardController(board);
//    }
//
//    @Test
//    public void testAddNewSet() {
//        List<Tile> validSet = List.of(
//                new Tile(1, "RED", false),
//                new Tile(2, "RED", false),
//                new Tile(3, "RED", false)
//        );
//
//        assertTrue(boardController.addNewSet(validSet), "Adding a valid set should succeed.");
//        assertEquals(1, board.getSets().size(), "Board should have one set after addition.");
//    }
//
//    @Test
//    public void testRemoveTiles() {
//        List<Tile> validSet = List.of(
//                new Tile(1, "RED", false),
//                new Tile(2, "RED", false),
//                new Tile(3, "RED", false)
//        );
//
//        boardController.addNewSet(validSet);
//        List<Tile> tilesToRemove = List.of(new Tile(2, "RED", false));
//
//        List<Tile> removedTiles = boardController.removeTiles(tilesToRemove);
//
//        assertEquals(tilesToRemove, removedTiles, "Removed tiles should match the requested tiles.");
//        assertEquals(2, board.getSets().get(0).getTiles().size(), "Remaining tiles in the set should be correct.");
//    }
//
//    @Test
//public void testValidateBoard() {
//    // Add a valid set
//    List<Tile> validSet = List.of(
//            new Tile(1, "RED", false),
//            new Tile(2, "RED", false),
//            new Tile(3, "RED", false)
//    );
//    boardController.addNewSet(validSet);
//    assertTrue(boardController.validateBoard(), "A valid board should pass validation.");
//
//    // Directly add an invalid set to the board (bypass addNewSet validation)
//    List<Tile> invalidSet = List.of(
//            new Tile(1, "RED", false),
//            new Tile(1, "BLUE", false) // Invalid: Less than 3 tiles and not a valid group or run
//    );
//    board.getSets().add(new Set(invalidSet));
//
//    assertFalse(boardController.validateBoard(), "An invalid board should fail validation.");
//}
//}
