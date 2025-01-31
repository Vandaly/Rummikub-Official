package rummikub.test;

import org.junit.jupiter.api.Test;
import rummikub.game.model.*;

import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {Set} class, verifying the validity of runs and groups in Rummikub.
 */
public class SetTest {

    /**
     * Tests that a set with fewer than three tiles is invalid.
     */
    @Test
    public void testLessThanThreeTiles(){
        Set set1 = new Set(Arrays.asList(
                new Tile(3,"RED"),
                new Tile(3,"BLUE")
        ));
        assertFalse(set1.isValid());

        Set set2 = new Set(Arrays.asList(
                new Joker(),
                new Joker()
        ));
        assertFalse(set2.isValid());
    }

    /**
     * Tests that a valid run of consecutive numbers of the same color is recognized.
     */
    @Test
    public void testValidRunWithoutJokers() {
        Set run = new Set(Arrays.asList(
            new Tile(3, "RED"),
            new Tile(4, "RED"),
            new Tile(5, "RED")
        ));
        assertTrue(run.isValid());
    }

    /**
     * Tests that a run remains valid when containing a single Joker acting as a placeholder.
     */
    @Test
    public void testValidRunWithOneJoker() {
        Set run1 = new Set(Arrays.asList(
                new Joker(),
                new Tile(3, "RED"),
                new Tile(4, "RED"),
                new Tile(5, "RED")
        ));
        assertTrue(run1.isValid());
    }

    /**
     * Tests that a run remains valid when containing two Jokers as placeholders.
     */
    @Test
    public void testValidRunWithTwoJokers() {
        Set run1 = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(4,"RED"),
                new Joker(),
                new Joker()
        ));
        assertTrue(run1.isValid());
    }

    /**
     * Tests that a run with more than four tiles remains valid.
     */
    @Test
    public void testValidRunMoreThanFourTiles() {
        Set run = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(4, "RED"),
                new Tile(5, "RED"),
                new Joker(),
                new Tile(7,"RED")
        ));
        assertTrue(run.isValid());
    }

    /**
     * Tests that a run containing different colors without a Joker is invalid.
     */
    @Test
    public void testInValidRunDifferentColorsWithoutJoker() {
        Set run = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(4, "BLUE"),
                new Tile(5, "RED")
        ));
        assertFalse(run.isValid());
    }

    /**
     * Tests that a group with three tiles of the same number but different colors is valid.
     */
    @Test
    public void testValidGroupWithNoJokers() {
        Set group = new Set(Arrays.asList(
            new Tile(3, "RED"),
            new Tile(3, "BLUE"),
            new Tile(3, "GREEN")
        ));
        assertTrue(group.isValid());
    }

    /**
     * Tests that a valid group can contain one or more Jokers as placeholders.
     */
    @Test
    public void testValidGroupWithJokers() {
        Set group1 = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(3, "BLUE"),
                new Tile(3, "GREEN"),
                new Joker()
        ));
        assertTrue(group1.isValid());
    }

    /**
     * Tests that a group containing duplicate colors is invalid.
     */
    @Test
    public void testInvalidGroupWithDuplicateColors() {
        Set group = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(3, "RED"),
                new Tile(3, "BLUE"),
                new Tile(3,"YELLOW")
        ));
        assertFalse(group.isValid());
    }

    /**
     * Tests that a tile can be correctly added to a group.
     */
    @Test
    public void testCanAddTileToGroup() {
        Set group = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(3, "BLUE"),
                new Tile(3, "GREEN")
        ));

        assertTrue(group.canAddTile(new Tile(3, "BLACK")));
        assertFalse(group.canAddTile(new Tile(2, "RED")));
    }

    /**
     * Tests that a tile can be correctly added to a run.
     */
    @Test
    public void testCanAddTileToRun() {
        Set run = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(4, "RED")
        ));
        assertTrue(run.canAddTile(new Tile(5, "RED")));
        assertFalse(run.canAddTile(new Tile(6, "BLUE")));
    }
    @Test
    public void testValidGroupWithJoker() {
        Set group = new Set(Arrays.asList(
                new Tile(3, "YELLOW"),
                new Joker(),
                new Tile(3, "BLACK"),
                new Tile(3,"RED")
        ));
        group.assignJokerPlaceHolders();
        assertTrue(group.isValid());
    }
}
