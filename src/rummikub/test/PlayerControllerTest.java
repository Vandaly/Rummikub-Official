package rummikub.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rummikub.game.controller.GameManager;
import rummikub.game.controller.PlayerController;
import rummikub.game.model.*;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerControllerTest {
    private GameManager gameManager;
    private PlayerController playerController;
    private Player player;
    private Board board;
    private Deck deck;
    private Game game;

    @BeforeEach
    public void setUp() {
        board = new Board();
        deck = new Deck();
        player = new Player("Alice") {
            @Override
            public boolean playSet(Set set, Board board) {
                return false;
            }
        };
        game = new Game(List.of(player));
        gameManager = new GameManager(game,board, deck, List.of(player));
        playerController = new PlayerController();
    }
    @Test
    public void testRemoveSingleTileSuccess(){
        player.getHand().setTiles(List.of(
                new Tile(8,"RED"),
                new Tile(3,"BLUE")
        ));
        assertTrue(playerController.removeTilesFromHand(player,List.of(new Tile(8,"RED"))));
        assertEquals(1,player.getHand().getTiles().size());
        assertEquals(new Tile(3,"BLUE"),player.getHand().getTiles().get(0));
    }
    @Test
    public void testRemoveSingleTileFailure(){
        player.getHand().setTiles(List.of(
                new Tile(3,"BLUE")
        ));
        assertFalse(playerController.removeTilesFromHand(player,List.of(new Tile(8,"RED"))));
        assertEquals(1,player.getHand().getTiles().size());
        assertEquals(new Tile(3,"BLUE"),player.getHand().getTiles().get(0));
    }
    @Test
    public void testRemoveMultipleTilesSuccess(){
        player.getHand().setTiles(List.of(
                new Tile(8,"RED"),
                new Tile(9,"YELLOW"),
                new Tile(3,"BLUE")
        ));
        assertTrue(playerController.removeTilesFromHand(player,List.of(new Tile(8,"RED"),new Tile(9,"YELLOW"))));
        assertEquals(1,player.getHand().getTiles().size());
        assertEquals(new Tile(3,"BLUE"),player.getHand().getTiles().get(0));
    }
    @Test
    public void testRemoveMultipleTilesFailure(){
        player.getHand().setTiles(List.of(
                new Tile(8,"RED"),
                new Tile(9,"YELLOW"),
                new Tile(3,"BLUE")
        ));
        assertFalse(playerController.removeTilesFromHand(player,List.of(new Tile(8,"RED"),new Tile(9,"BLUE"))));
        assertEquals(3,player.getHand().getTiles().size());
    }
    @Test
    public void testRemoveJokerSuccess(){
        player.getHand().setTiles(List.of(
                new Joker(),
                new Tile(3,"BLUE")
        ));
        assertTrue(playerController.removeTilesFromHand(player,List.of(new Joker())));
        assertEquals(1,player.getHand().getTiles().size());
        assertEquals(new Tile(3,"BLUE"),player.getHand().getTiles().get(0));
    }
    @Test
    public void testRemoveTilesWithJokerSuccess(){
        player.getHand().setTiles(List.of(
                new Joker(),
                new Tile(3,"BLUE"),
                new Tile(8,"RED")
        ));
        assertTrue(playerController.removeTilesFromHand(player,List.of(new Tile(8,"RED"), new Joker())));
        assertEquals(1,player.getHand().getTiles().size());
        assertEquals(new Tile(3,"BLUE"),player.getHand().getTiles().get(0));
    }
    @Test
    public void testOnlyRemoveFirstOccurrence(){
        player.getHand().setTiles(List.of(
                new Tile(8,"RED"),
                new Tile(8,"RED")
        ));
        assertTrue(playerController.removeTilesFromHand(player,List.of(new Tile(8,"RED"))));
        assertEquals(1,player.getHand().getTiles().size());
        assertEquals(new Tile(8,"RED"),player.getHand().getTiles().get(0));
    }

}
