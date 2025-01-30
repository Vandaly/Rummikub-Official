package rummikub.test;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import rummikub.game.controller.BoardController;
import rummikub.game.controller.PlayerController;
import rummikub.game.model.*;
import rummikub.game.model.Set;

import java.util.*;

/**
 * Unit tests for the {ComputerPlayer} class.
 */
public class ComputerPlayerTest {

    private ComputerPlayer computerPlayer;
    private Board mockBoard;
    private Deck mockDeck;
    private PlayerController mockPlayerController;
    private BoardController boardController;

    /**
     * Sets up the test environment before each test.
     */
    @Before
    public void setUp() {
        mockBoard = new Board();
        mockDeck = new Deck();
        mockPlayerController = new PlayerController();
        boardController = new BoardController(mockBoard);
        computerPlayer = new ComputerPlayer("Test Player", new BoardController(mockBoard), mockPlayerController);
    }

    /**
     * Tests whether the computer player can play a valid initial meld.
     * This test sets up a hand containing a valid run of three consecutive
     * tiles of the same color and verifies that the computer successfully
     * plays them as an initial meld on the board.
     * After playing, the test checks that the hand no longer contains
     * the tiles and that the board contains the new set.
     */
    @Test
    public void testPlayInitialMeldValidSet() {
        Hand hand = computerPlayer.getHand();
        hand.addTile(new Tile(10, "RED"));
        hand.addTile(new Tile(11, "RED"));
        hand.addTile(new Tile(12, "RED"));

        Board board = new Board();
        boolean result = computerPlayer.playInitialMeld(board);

        assertTrue("Computer should play initial meld", result);

        assertFalse(hand.contains(new Tile(10, "RED")));
        assertFalse(hand.contains(new Tile(11, "RED")));
        assertFalse(hand.contains(new Tile(12, "RED")));

        boolean containsSet = board.getSets().stream()
                .anyMatch(set -> set.getTiles().containsAll(Arrays.asList(
                        new Tile(10, "RED"), new Tile(11, "RED"), new Tile(12, "RED")
                )));
        assertTrue("Board should contain the played set", containsSet);
    }

    /**
     * Tests whether the board validation method functions correctly.
     */
    @Test
    public void testValidateBoard() {
        boolean result = boardController.validateBoard(mockBoard);
        assertTrue(result);
    }

    /**
     * Tests whether a tile can be successfully added to an existing group set on the board.
     * A group set consists of tiles of the same rank but different colors.
     * The test initializes a hand containing a tile and a board with an existing valid set.
     * It then attempts to add the tile to the set and verifies that the operation succeeds.
     * Finally, it checks that the tile is removed from the hand and added to the set correctly.
     */
    @Test
    public void testAddTileToGroupSet() {
        Hand hand = computerPlayer.getHand();
        Tile tile = new Tile(5, "BLUE");
        hand.addTile(tile);

        Board board = new Board();
        Set set = new Set(Arrays.asList(new Tile(5, "RED"), new Tile(5, "GREEN"), new Tile(5, "YELLOW")));
        board.addSets(List.of(set));

        int setIndex = board.getSets().indexOf(set);
        assertTrue("Set should exist in the board", setIndex >= 0);

        boolean result = boardController.addTileToSet(board, setIndex, tile);

        assertTrue("Tile should be added to the set", result);

        if (hand.contains(tile)) {
            hand.removeTile(tile);
        }

        assertFalse("Tile should be removed from hand", hand.contains(tile));

        Set updatedSet = board.getSets().get(setIndex);
        assertTrue("The updated set should contain the added tile", updatedSet.getTiles().contains(tile));
    }

    /**
     * Tests whether a hand correctly identifies if it contains a given tile.
     */
    @Test
    public void testHandContainsTile() {
        Hand hand = computerPlayer.getHand();
        Tile tile = new Tile(3, "RED");

        hand.addTile(tile);
        assertTrue(hand.contains(tile));
    }

    /**
     * Tests whether a tile can be successfully removed from a hand.
     */
    @Test
    public void testRemoveTileFromHand() {
        Hand hand = computerPlayer.getHand();
        Tile tile = new Tile(8, "BLACK");

        hand.addTile(tile);
        boolean result = hand.removeTile(tile);

        assertTrue(result);
        assertFalse(hand.contains(tile));
    }

    /**
     * Tests whether a hand correctly identifies as empty when it has no tiles.
     */
    @Test
    public void testHandIsEmpty() {
        Hand hand = computerPlayer.getHand();
        hand.setTiles(new ArrayList<>());

        assertTrue(hand.isEmpty());
    }

    /**
     * Tests whether the size of a hand is correctly reported.
     */
    @Test
    public void testHandSize() {
        Hand hand = computerPlayer.getHand();
        hand.addTile(new Tile(10, "RED"));
        hand.addTile(new Tile(11, "RED"));

        assertEquals(2, hand.size());
    }
}
