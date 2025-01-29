package rummikub.game.model;

import java.util.*;
import java.util.stream.Collectors;

public class Hand implements Iterable<Tile>{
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
    public String toStringProtocolFormat(){
        return "["+this.tiles.stream().map(Tile::toProtocolFormat).collect(Collectors.joining(","))+"]";
    }
    @Override
    public String toString() {
        return "Hand: " + tiles.toString();
    }

    public void setTiles(List<Tile> newTiles) {
        if (newTiles == null) {
            throw new IllegalArgumentException("Tile list cannot be null.");
        }
        this.tiles.clear();
        for (Tile tile : newTiles) {
            if (tile instanceof Joker) {
                Joker originalJoker = (Joker) tile;
                Joker newJoker = new Joker();
                List<Tile> copiedPlaceholders = new ArrayList<>();
                for (Tile placeholder : originalJoker.getPlaceHolders()) {
                    copiedPlaceholders.add(new Tile(placeholder.getNumber(), placeholder.getColor()));
                }
                newJoker.setPlaceHolders(copiedPlaceholders);
                this.tiles.add(newJoker);
            } else {
                this.tiles.add(new Tile(tile.getNumber(), tile.getColor()));
            }
        }
    }

    public boolean containsAll(List<Tile> tilesToCheck) {
        return tiles.containsAll(tilesToCheck);
    }

    @Override
    public Iterator<Tile> iterator() {
        return tiles.iterator();
    }

}
