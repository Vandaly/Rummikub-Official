package rummikub.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rummikub.game.model.*;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BoardTest {
    private Board board;
    private TestPlayer player;

    private static class TestPlayer extends Player {
        public TestPlayer(String name) {
            super(name);
        }

        @Override
        public boolean playSet(Set set, Board board) {
            return false;
        }
    }

    @BeforeEach
    public void setUp() {
        board = new Board();
        player = new TestPlayer("Test Player");
    }

    @Test
    public void testValidInitialMeldThirtyWithoutJoker() {
        List<Set> sets = List.of(new Set(Arrays.asList(
                new Tile(10, "RED"),
                new Tile(10, "BLACK"),
                new Tile(10, "BLUE")
        )));
        assertTrue(board.isValidInitialMeld(sets));
    }

    @Test
    public void testValidInitialMeldBelowThirtyWithoutJoker() {
        List<Set> sets = List.of(new Set(Arrays.asList(
                new Tile(8, "RED"),
                new Tile(8, "BLACK"),
                new Tile(8, "BLUE")
        )));
        assertFalse(board.isValidInitialMeld(sets));
    }

    @Test
    public void testValidInitialMeldThirtyWithJoker() {
        Joker joker = new Joker();
        joker.setPlaceHolders(List.of(new Tile(10, "BLUE")));
        List<Set> sets = List.of(new Set(Arrays.asList(
                new Tile(10, "RED"),
                new Tile(10, "BLACK"),
                joker
        )));
        assertTrue(board.isValidInitialMeld(sets));
    }

    @Test
    public void testInValidInitialMeldBelowThirtyWithJoker() {
        Joker joker = new Joker();
        joker.setPlaceHolders(List.of(new Tile(9, "BLUE")));
        List<Set> sets = List.of(new Set(Arrays.asList(
                new Tile(9, "RED"),
                new Tile(9, "BLACK"),
                joker
        )));
        assertFalse(board.isValidInitialMeld(sets));
    }

    @Test
    public void testValidInitialMeldMultipleSets() {
        Joker joker = new Joker();
        joker.setPlaceHolders(List.of(new Tile(5, "BLUE")));
        List<Set> sets = List.of(
                new Set(Arrays.asList(
                        new Tile(5, "RED"),
                        new Tile(5, "BLACK"),
                        joker)),
                new Set(Arrays.asList(
                        new Tile(8, "RED"),
                        new Tile(8, "BLACK"),
                        new Tile(8, "YELLOW")
                ))
        );
        assertTrue(board.isValidInitialMeld(sets));
    }

    @Test
    public void testInValidInitialMeldMultipleSets() {
        Joker joker = new Joker();
        joker.setPlaceHolders(List.of(new Tile(5, "BLUE")));
        List<Set> sets = List.of(
                new Set(Arrays.asList(
                        new Tile(5, "RED"),
                        new Tile(5, "BLACK"),
                        joker)),
                new Set(Arrays.asList(
                        new Tile(3, "RED"),
                        new Tile(3, "BLACK"),
                        new Tile(3, "YELLOW")
                ))
        );
        assertFalse(board.isValidInitialMeld(sets));
    }

    @Test
    public void testEmptyInitialMeld() {
        List<Set> sets = List.of();
        assertFalse(board.isValidInitialMeld(sets));
    }

    @Test
    public void testAddValidSetsAfterInitialMeld() {
        player.setPlayedInitialMeld(true);
        List<Set> newSets = List.of(new Set(Arrays.asList(
                new Tile(10, "RED"),
                new Tile(10, "BLACK"),
                new Tile(10, "BLUE")
        )));

        boolean result = board.addNewSet(newSets, player);
        assertTrue("Valid set should be added after the first play", result);
        assertTrue("Board should contain 1 set", board.getSets().size() == 1);
    }

    @Test
    public void testMergeValidSets() {
        List<Tile> tiles1 = Arrays.asList(new Tile(1, "RED"), new Tile(2, "RED"));
        List<Tile> tiles2 = Arrays.asList(new Tile(3, "RED"), new Tile(4, "RED"));
        Set set1 = new Set(tiles1);
        Set set2 = new Set(tiles2);

        board.addSets(List.of(set1, set2));

        boolean result = board.mergeSets(0, 1);
        assertTrue("Valid sets should be merged", result);
        assertTrue("Board should contain 1 merged set", board.getSets().size() == 1);
    }

    @Test
    public void testMergeInvalidSets() {
        List<Tile> tiles1 = Arrays.asList(new Tile(1, "RED"), new Tile(2, "RED"));
        List<Tile> tiles2 = Arrays.asList(new Tile(1, "BLACK"), new Tile(1, "RED"));
        Set set1 = new Set(tiles1);
        Set set2 = new Set(tiles2);

        board.addSets(List.of(set1, set2));

        boolean result = board.mergeSets(0, 1);
        assertFalse("Invalid sets should not merge", result);
        assertTrue("Board should still contain 2 sets", board.getSets().size() == 2);
    }

    @Test
    public void testRemoveSet() {
        Set validSet = new Set(Arrays.asList(new Tile(10, "RED"), new Tile(10, "BLACK"), new Tile(10, "BLUE")));
        board.addSets(List.of(validSet));

        board.removeSet(validSet);
        assertTrue("Board should contain no sets after removal", board.getSets().isEmpty());
    }
}
