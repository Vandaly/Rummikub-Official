package rummikub.game.model;

import java.util.*;
import java.util.stream.Collectors;

public class Hand {
    private List<Tile> tiles;

    public Hand() {
        this.tiles = new ArrayList<>();
    }

    public Hand(List<Tile> initialTiles) {
        this.tiles = new ArrayList<>(initialTiles);
    }

    public int tileCount(){
        int count = 0;

        for(Tile tile : tiles) {
            if(tile.isJoker()){
                continue;
            }

            count += tile.getNumber();
        }
        return count;
    }

    public int jokerCount(){
        int count = 0;

        for(Tile tile : tiles) {
            if(tile.isJoker()) {
                count += 1;
            }
        }

        return count;
    }

    public void addTile(Tile tile) {
        tiles.add(tile);
    }

    public void removeTile(Tile tile) {
        tiles.remove(tile);
    }

    public List<Tile> getTiles() {
        return tiles;
    }

    public boolean isEmpty() {
        return tiles.isEmpty();
    }

    public int size() {
        return tiles.size();
    }

    public void displayHand() {
        System.out.println("Your Hand:");
        Map<String, List<Tile>> groupedTiles = tiles.stream()
                .collect(Collectors.groupingBy(tile -> tile.isJoker() ? "JOKERS" : tile.getColor()));

        groupedTiles.forEach((key, value) -> {
            System.out.println(key + ": " + value.stream()
                    .map(Tile::toString)
                    .collect(Collectors.joining(", ")));
        });
    }

    @Override
    public String toString() {
        return "Hand: " + tiles.toString();
    }

    public void setTiles(List<Tile> tiles) {
        this.tiles = tiles;
    }
}
