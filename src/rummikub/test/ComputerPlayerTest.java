package rummikub.test;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import rummikub.game.controller.BoardController;
import rummikub.game.controller.PlayerController;
import rummikub.game.model.*;
import rummikub.game.model.Set;

import java.util.*;

public class ComputerPlayerTest {

    private ComputerPlayer computerPlayer;
    private Board mockBoard;
    private Deck mockDeck;
    private PlayerController mockPlayerController;
    private BoardController boardController;

    @Before
    public void setUp() {
        mockBoard = new Board();
        mockDeck = new Deck();
        mockPlayerController = new PlayerController();
        boardController = new BoardController(mockBoard);
        computerPlayer = new ComputerPlayer("Test Player", new BoardController(mockBoard), mockPlayerController);
    }

    @Test
    public void testPlayInitialMeld_validSet() {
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

//    @Test
//    public void testAddTileToSet() {
//        Hand hand = computerPlayer.getHand();
//        Tile tile = new Tile(5, "RED");
//        hand.addTile(tile);
//
//        Board board = new Board();
//        Set set = new Set(Arrays.asList(new Tile(1, "RED"), new Tile(2, "RED"), new Tile(3, "RED")));
//        board.addSets(List.of(set));  // Properly adding the set to the board
//
//        boolean result = boardController.addTileToSet(board, board.getSets().indexOf(set), tile);
//
//        assertTrue("Tile should be successfully added to the set", result);
//        assertFalse("Tile should be removed from hand", hand.contains(tile));
//
//        assertTrue("The set should now contain the added tile", set.getTiles().contains(tile));
//    }



    @Test
    public void testValidateBoard() {
        boolean result = boardController.validateBoard(mockBoard);
        assertTrue(result);
    }

//    @Test
//    public void testAddTileToGroupSet() {
//        Hand hand = computerPlayer.getHand();
//        Tile tile = new Tile(5, "BLUE");
//        hand.addTile(tile);
//
//        Board board = new Board();
//        Set set = new Set(Arrays.asList(new Tile(5, "RED"), new Tile(5, "GREEN"), new Tile(5, "YELLOW")));
//        board.addSets(List.of(set));
//
//        int setIndex = board.getSets().indexOf(set);
//        boolean result = boardController.addTileToSet(board, setIndex, tile);
//
//        assertTrue("Tile should be added to the set", result);
//        assertFalse("Tile should be removed from hand", hand.contains(tile));
//
//        assertTrue("The set should now contain the added tile", set.getTiles().contains(tile));
//    }



    @Test
    public void testHandContainsTile() {
        Hand hand = computerPlayer.getHand();
        Tile tile = new Tile(3, "RED");

        hand.addTile(tile);
        assertTrue(hand.contains(tile));
    }

    @Test
    public void testRemoveTileFromHand() {
        Hand hand = computerPlayer.getHand();
        Tile tile = new Tile(8, "BLACK");

        hand.addTile(tile);
        boolean result = hand.removeTile(tile);

        assertTrue(result);
        assertFalse(hand.contains(tile));
    }

    @Test
    public void testHandIsEmpty() {
        Hand hand = computerPlayer.getHand();
        hand.setTiles(new ArrayList<>());

        assertTrue(hand.isEmpty());
    }

    @Test
    public void testHandSize() {
        Hand hand = computerPlayer.getHand();
        hand.addTile(new Tile(10, "RED"));
        hand.addTile(new Tile(11, "RED"));

        assertEquals(2, hand.size());
    }
}
