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
    @BeforeEach
    public void setUp(){
        board = new Board();
    }
    @Test
    public void testValidInitialMeldThirtyWithoutJoker(){
        List<Set> sets = List.of(new Set(Arrays.asList(
                new Tile(10, "RED"),
                new Tile(10, "BLACK"),
                new Tile(10, "BLUE")
        )));
        assertTrue(board.isValidInitialMeld(sets));
    }
    @Test
    public void testValidInitialMeldBelowThirtyWithoutJoker(){
        List<Set> sets = List.of(new Set(Arrays.asList(
                new Tile(8, "RED"),
                new Tile(8, "BLACK"),
                new Tile(8, "BLUE")
        )));
        assertFalse(board.isValidInitialMeld(sets));
    }
    @Test
    public void testValidInitialMeldThirtyWithJoker(){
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
    public void testInValidInitialMeldBelowThirtyWithJoker(){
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
    public void testValidInitialMeldMultipleSets(){
        Joker joker = new Joker();
        joker.setPlaceHolders(List.of(new Tile(5, "BLUE")));
        List<Set> sets = List.of(new Set(Arrays.asList(
                new Tile(5, "RED"),
                new Tile(5, "BLACK"),
                joker)),
                new Set(Arrays.asList(
                        new Tile(8, "RED"),
                        new Tile(8, "BLACK"),
                        new Tile(8,"YELLOW")
                )));
        assertTrue(board.isValidInitialMeld(sets));
    }
    @Test
    public void testInValidInitialMeldMultipleSets(){
        Joker joker = new Joker();
        joker.setPlaceHolders(List.of(new Tile(5, "BLUE")));
        List<Set> sets = List.of(new Set(Arrays.asList(
                        new Tile(5, "RED"),
                        new Tile(5, "BLACK"),
                        joker)),
                new Set(Arrays.asList(
                        new Tile(3, "RED"),
                        new Tile(3, "BLACK"),
                        new Tile(3,"YELLOW")
                )));
        assertFalse(board.isValidInitialMeld(sets));
    }
    @Test
    public void testEmptyInitialMeld(){
        List<Set> sets = List.of();
        assertFalse(board.isValidInitialMeld(sets));
    }
}
