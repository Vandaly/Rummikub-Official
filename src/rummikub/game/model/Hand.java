package rummikub.game.model;

import java.util.*;
import java.util.stream.Collectors;

public class Hand {
    private List<Tile> tiles;


    public Hand(List<Tile> initialTiles) {
        this.tiles = new ArrayList<>(initialTiles);
    }

    public void addTile(Tile tile) {
        tiles.add(tile);
    }

    public boolean removeTile(Tile tile) {
        return tiles.remove(tile);
    }

    public List<Tile> getTiles() {
        return new ArrayList<>(tiles);
    }

    public boolean isEmpty() {
        return tiles.isEmpty();
    }


    public int size() {
        return tiles.size();
    }

    public boolean contains(Tile tile) {
        return tiles.contains(tile);
    }

    public int tileCount() {
        return tiles.stream()
                    .filter(tile -> !(tile instanceof Joker))
                    .mapToInt(Tile::getNumber)
                    .sum();
    }

    public int jokerCount() {
        return (int) tiles.stream()
                          .filter(tile -> tile instanceof Joker)
                          .count();
    }


    @Override
    public String toString() {
        return "Hand: " + tiles.toString();
    }

    public void setTiles(List<Tile> newTiles) {
        if (newTiles == null) {
            throw new IllegalArgumentException("Tile list cannot be null.");
        }
        // Clear the current tiles list
        this.tiles.clear();
        // Deep copy the newTiles to avoid mutable external references affecting the hand
        for (Tile tile : newTiles) {
            if (tile instanceof Joker) {
                Joker originalJoker = (Joker) tile;
                Joker newJoker = new Joker();
                newJoker.setPlaceHolder(originalJoker.getPlaceHolder());
                this.tiles.add(newJoker);
            } else {
                this.tiles.add(new Tile(tile.getNumber(), tile.getColor()));
            }
        }
    }
}
