package rummikub.test;

import org.junit.jupiter.api.Test;
import rummikub.game.model.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.*;

public class SetTest {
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
    @Test
    public void testValidRunWithoutJokers() {
        Set run = new Set(Arrays.asList(
            new Tile(3, "RED"),
            new Tile(4, "RED"),
            new Tile(5, "RED")
        ));
        assertTrue(run.isValid());
    }
    @Test
    public void testValidRunWithOneJoker() {
        Set run1 = new Set(Arrays.asList(
                new Joker(),
                new Tile(3, "RED"),
                new Tile(4, "RED"),
                new Tile(5, "RED")
        ));
        assertTrue(run1.isValid());
        Set run2 = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Joker(),
                new Tile(5, "RED"),
                new Tile(6, "RED")
        ));
        assertTrue(run2.isValid());
        Set run3 = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(4, "RED"),
                new Joker(),
                new Tile(6, "RED")
        ));
        assertTrue(run3.isValid());
        Set run4 = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(4, "RED"),
                new Tile(5, "RED"),
                new Joker()
        ));
        assertTrue(run4.isValid());
    }
    @Test
    public void testValidRunWithTwoJokers() {
        Set run1 = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(4,"RED"),
                new Joker(),
                new Joker()
        ));
        assertTrue(run1.isValid());
        Set run2 = new Set(Arrays.asList(
                new Joker(),
                new Tile(3, "RED"),
                new Tile(4,"RED"),
                new Joker()
        ));
        assertTrue(run2.isValid());
        Set run3 = new Set(Arrays.asList(
                new Joker(),
                new Joker(),
                new Tile(3, "RED"),
                new Tile(4,"RED")
        ));
        assertTrue(run3.isValid());
        Set run4 = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Joker(),
                new Joker(),
                new Tile(6,"RED")
        ));
        assertTrue(run4.isValid());
    }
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
    @Test
    public void testInValidRunDifferentColorsWithoutJoker() {
        Set run = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(4, "BLUE"),
                new Tile(5, "RED")
        ));
        assertFalse(run.isValid());
    }
    @Test
    public void testInValidRunDifferentColorsWithJoker() {
        Set run = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Joker(),
                new Tile(5, "BLUE")
        ));
        assertFalse(run.isValid());
    }
    @Test
    public void testInValidRunLargeDifferenceWithoutJoker() {
        Set run = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(6, "RED"),
                new Tile(5, "RED")
        ));
        assertFalse(run.isValid());
    }
    @Test
    public void testInValidRunLargeDifferenceWithJokers() {
        Set run = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Joker(),
                new Tile(7, "RED"),
                new Joker()
        ));
        assertFalse(run.isValid());
    }
    @Test
    public void testValidGroupWithNoJokers() {
        Set group = new Set(Arrays.asList(
            new Tile(3, "RED"),
            new Tile(3, "BLUE"),
            new Tile(3, "GREEN")
        ));
        assertTrue(group.isValid());
    }
    @Test
    public void testValidGroupWithJokers() {
        Set group1 = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(3, "BLUE"),
                new Tile(3, "GREEN"),
                new Joker()
        ));
        assertTrue(group1.isValid());
        Set group2 = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(3, "BLUE"),
                new Joker(),
                new Joker()
        ));
        assertTrue(group2.isValid());
        Set group3 = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Joker(),
                new Tile(3, "BLUE")
        ));
        assertTrue(group3.isValid());
    }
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
    @Test
    public void testInvalidGroupWithDuplicateColorsWithJoker() {
        Set group = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(3, "RED"),
                new Tile(3, "BLUE"),
                new Joker()
        ));
        assertFalse(group.isValid());
    }
    @Test
    public void testInvalidGroupMoreThanFourTiles() {
        Set group = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(3, "BLACK"),
                new Tile(3, "BLUE"),
                new Tile(3,"YELLOW"),
                new Joker()
        ));
        assertFalse(group.isValid());
    }
    @Test
    public void testInvalidRunMultipleRun() {
        Set group = new Set(Arrays.asList(
                new Tile(1, "RED"),
                new Tile(2, "RED"),
                new Tile(3, "RED"),
                new Tile(4,"RED"),
                new Joker(),
                new Joker(),
                new Tile(7, "RED"),
                new Tile(8, "RED"),
                new Tile(9, "RED"),
                new Tile(10,"RED"),
                new Tile(8, "RED"),
                new Tile(9, "RED"),
                new Tile(10,"RED")
        ));
        assertFalse(group.isValid());
    }
    @Test
    public void testValidGroupTwoJokers() {
        Set group1 = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Joker(),
                new Joker(),
                new Tile(3,"BLACK")
        ));
        assertTrue(group1.isValid());
        Set group2 = new Set(Arrays.asList(
                new Joker(),
                new Joker(),
                new Tile(3, "RED"),
                new Tile(3,"BLACK")
        ));
        assertTrue(group2.isValid());
        Set group3 = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(3,"BLACK"),
                new Joker(),
                new Joker()
        ));
        assertTrue(group3.isValid());
    }

    @Test
    public void testAssignJokerPlaceHolders() {
        Set groupWithJokers = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(3, "BLUE"),
                new Joker(),
                new Tile(3, "GREEN")
        ));
        groupWithJokers.assignJokerPlaceHolders();

        assertTrue(groupWithJokers.getTiles().stream().anyMatch(tile -> tile instanceof Joker));
        assertTrue(groupWithJokers.getTiles().stream().anyMatch(tile -> tile.getColor().equals("RED")));
    }

    @Test
    public void testDeterminePlaceHolder() {
        Set setWithJokers = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Joker(),
                new Tile(4, "RED")
        ));

        List<Tile> placeholders = setWithJokers.determinePlaceHolder(1);
        assertNotNull(placeholders);
        assertTrue(placeholders.size() > 0);
    }

    @Test
    public void testAddTileToValidRun() {
        Set run = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(4, "RED")
        ));

        run.addTile(new Tile(5, "RED"));
        assertTrue(run.isValid());
        assertEquals(3, run.getTiles().size());
    }

    @Test
    public void testAddTileToInvalidRun() {
        Set run = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(5, "RED")
        ));

        assertThrows(IllegalArgumentException.class, () -> run.addTile(new Tile(4, "RED")));
    }

    @Test
    public void testSplitSetAtEnd() {
        Set set = new Set(Arrays.asList(
                new Tile(1, "RED"),
                new Tile(2, "RED"),
                new Tile(3, "RED")
        ));

        Tile tileToSplit = new Tile(3, "RED");
        List<Set> sets = set.splitSet(tileToSplit);

        assertEquals(2, sets.size());
        assertEquals(2, sets.get(0).getTiles().size());
        assertEquals(1, sets.get(1).getTiles().size());
    }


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

    @Test
    public void testCanAddTileToRun() {
        Set run = new Set(Arrays.asList(
                new Tile(3, "RED"),
                new Tile(4, "RED")
        ));

        assertTrue(run.canAddTile(new Tile(5, "RED")));
        assertFalse(run.canAddTile(new Tile(6, "BLUE")));
    }

}
