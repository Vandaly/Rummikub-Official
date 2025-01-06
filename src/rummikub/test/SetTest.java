package rummikub.test;

import org.junit.jupiter.api.Test;
import rummikub.game.model.*;

import java.util.Arrays;

import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.*;

public class SetTest {

    @Test
    public void testValidRun() {
        Set run = new Set(Arrays.asList(
            new Tile(3, "RED"),
            new Tile(4, "RED"),
            new Tile(5, "RED")
        ));
        assertTrue("The set should be a valid run.",run.isValid());
    }

    @Test
    public void testValidGroup() {
        Set group = new Set(Arrays.asList(
            new Tile(3, "RED"),
            new Tile(3, "BLUE"),
            new Tile(3, "GREEN")
        ));
        assertTrue("The set should be a valid group.",group.isValid());
    }

    @Test
    public void testInvalidSet() {
        Set invalidSet = new Set(Arrays.asList(
            new Tile(3, "RED"),
            new Tile(4, "BLUE"),
            new Tile(5, "GREEN")
        ));
        assertFalse(invalidSet.isValid(), "The set should not be valid.");
    }
}
