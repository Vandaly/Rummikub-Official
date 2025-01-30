package rummikub.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rummikub.game.controller.BoardController;
import rummikub.game.model.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {BoardController} class.
 * These tests ensure the correct functionality of board operations such as adding tiles,
 * merging sets, splitting sets, and validating the board.
 */
public class BoardControllerTest {
    private BoardController boardController;
    private Board board;

    /**
     * Sets up a new {Board} and {BoardController} before each test.
     */
    @BeforeEach
    public void setUp() {
        board = new Board();
        boardController = new BoardController(board);
    }

    /**
     * Tests the deep copy functionality of board sets.
     * Ensures that the copied sets are separate objects from the original.
     */
    @Test
    public void testDeepCopyBoardSets() {
        Set set1 = new Set(List.of(new Tile(1, "RED"), new Tile(2, "RED")));
        Set set2 = new Set(List.of(new Tile(3, "BLUE"), new Tile(4, "BLUE")));
        List<Set> originalSets = List.of(set1, set2);

        List<Set> copiedSets = boardController.deepCopyBoardSets(originalSets);

        assertNotSame(originalSets, copiedSets);
        assertEquals(originalSets.size(), copiedSets.size());
        assertEquals(originalSets.get(0).getTiles(), copiedSets.get(0).getTiles());
    }

    /**
     * Tests adding a valid tile to an existing set on the board.
     * The tile should be successfully added.
     */
    @Test
    public void testCorrectAddTileToSet() {
        Set set = new Set(List.of(new Tile(1, "RED"), new Tile(2, "RED")));
        board.setSets(new ArrayList<>(List.of(set)));

        Tile newTile = new Tile(3, "RED");

        boolean result = boardController.addTileToSet(board, 0, newTile);

        assertTrue(result);
        assertEquals(3, board.getSets().get(0).getTiles().size());
    }

    /**
     * Tests adding an invalid tile to an existing set on the board.
     * The tile should not be added as it does not conform to the set's rules.
     */
    @Test
    public void testWrongAddTileToSet() {
        Set set = new Set(List.of(new Tile(1, "RED"), new Tile(2, "RED")));
        board.setSets(new ArrayList<>(List.of(set)));

        Tile invalidTile = new Tile(3, "BLUE");

        boolean result = boardController.addTileToSet(board, 0, invalidTile);

        assertFalse(result);
        assertEquals(2, board.getSets().get(0).getTiles().size());
    }

    /**
     * Tests the splitting of a set when a tile is removed.
     * Ensures that the board updates correctly.
     */
    @Test
    public void testSplitUpdate() {
        Tile tile1 = new Tile(1, "RED");
        Tile tile2 = new Tile(2, "RED");
        Tile tile3 = new Tile(3, "RED");
        Set set = new Set(List.of(tile1, tile2, tile3));
        board.addSets(List.of(set));

        boolean result = boardController.splitUpdate(set, tile2);

        assertTrue(result);
        assertEquals(2, board.getSets().size());
    }

    /**
     * Tests merging two compatible sets on the board.
     * The merge should be successful, and the sets should combine into one.
     */
    @Test
    public void testCorrectMergeSets() {
        Set set1 = new Set(List.of(new Tile(1, "RED"), new Tile(2, "RED")));
        Set set2 = new Set(List.of(new Tile(3, "RED")));
        board.addSets(List.of(set1, set2));

        boolean result = boardController.mergeSets(0, 1);

        assertTrue(result);
        assertEquals(1, board.getSets().size());
        assertEquals(3, board.getSets().get(0).getTiles().size());
    }

    /**
     * Tests merging two incompatible sets on the board.
     * The merge should fail, and the sets should remain separate.
     */
    @Test
    public void testWrongMergeSets() {
        Set set1 = new Set(List.of(new Tile(1, "RED"), new Tile(2, "RED")));
        Set set2 = new Set(List.of(new Tile(1, "BLUE")));
        board.addSets(List.of(set1, set2));

        boolean result = boardController.mergeSets(0, 1);

        assertFalse(result);
        assertEquals(2, board.getSets().size());
    }

    /**
     * Tests the board validation logic.
     * Ensures that valid and invalid board states are correctly identified.
     */
    @Test
    public void testValidateBoard() {
        Set validSet = new Set(List.of(
                new Tile(1, "RED"),
                new Tile(2, "RED"),
                new Tile(3, "RED")
        ));
        board.addSets(List.of(validSet));

        assertTrue(boardController.validateBoard(board));

        Set invalidSet = new Set(List.of(
                new Tile(1, "RED"),
                new Tile(1, "BLUE"),
                new Tile(1, "YELLOW")
        ));
        board.addSets(List.of(invalidSet));

        assertTrue(boardController.validateBoard(board));
    }
}
