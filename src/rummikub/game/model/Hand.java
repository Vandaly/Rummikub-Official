package rummikub.game.model;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents a player's hand in the game, holding a collection of tiles.
 */
public class Hand implements Iterable<Tile> {
    private List<Tile> tiles;

    /**
     * Constructs a hand with an initial list of tiles.
     *
     * @param initialTiles The initial tiles in the hand.
     */
    public Hand(List<Tile> initialTiles) {
        this.tiles = new ArrayList<>(initialTiles);
    }

    /**
     * Adds a tile to the hand.
     *
     * @param tile The tile to add.
     */
    public void addTile(Tile tile) {
        tiles.add(tile);
    }

    /**
     * Removes a tile from the hand.
     *
     * @param tile The tile to remove.
     * @return true if the tile was successfully removed, otherwise false.
     */
    public boolean removeTile(Tile tile) {
        return tiles.remove(tile);
    }

    /**
     * Gets the list of tiles in the hand.
     *
     * @return A new list containing the tiles in the hand.
     */
    public List<Tile> getTiles() {
        return tiles;
    }

    /**
     * Checks if the hand is empty.
     *
     * @return true if the hand contains no tiles, otherwise false.
     */
    public boolean isEmpty() {
        return tiles.isEmpty();
    }

    /**
     * Gets the number of tiles in the hand.
     *
     * @return The number of tiles.
     */
    public int size() {
        return tiles.size();
    }

    /**
     * Checks if the hand contains a specific tile.
     *
     * @param tile The tile to check.
     * @return true if the tile is in the hand, otherwise false.
     */
    public boolean contains(Tile tile) {
        return tiles.contains(tile);
    }

    /**
     * Calculates the total sum of the numbers on non-Joker tiles in the hand.
     *
     * @return The sum of the numbers on all non-Joker tiles.
     */
    public int tileCount() {
        return tiles.stream()
                    .filter(tile -> !(tile instanceof Joker))
                    .mapToInt(Tile::getNumber)
                    .sum();
    }

    /**
     * Counts the number of Joker tiles in the hand.
     *
     * @return The number of Jokers in the hand.
     */
    public int jokerCount() {
        return (int) tiles.stream()
                          .filter(tile -> tile instanceof Joker)
                          .count();
    }

    /**
     * Converts the hand to a string format following the game's protocol.
     *
     * @return A string representing the hand in protocol format.
     */
    public String toStringProtocolFormat() {
        return "[" + this.tiles.stream().map(Tile::toProtocolFormat).collect(Collectors.joining(",")) + "]";
    }

    /**
     * Returns a string representation of the hand.
     *
     * @return A string displaying the tiles in the hand.
     */
    @Override
    public String toString() {
        return "Hand: " + tiles.toString();
    }

    /**
     * Replaces the current tiles in the hand with a new list of tiles.
     * Ensures deep copying of Joker tiles to maintain their placeholder values.
     * Regular tiles are also copied to avoid unintended modifications.
     *
     * @param newTiles The new list of tiles to be assigned to the hand.
     * @throws IllegalArgumentException if the provided tile list is null.
     */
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

    /**
     * Checks if the hand contains all tiles in a given list.
     *
     * @param tilesToCheck The list of tiles to check.
     * @return true if the hand contains all specified tiles, otherwise false.
     */
    public boolean containsAll(List<Tile> tilesToCheck) {
        return tiles.containsAll(tilesToCheck);
    }

    /**
     * Returns an iterator over the tiles in the hand.
     *
     * @return An iterator for iterating through the tiles.
     */
    @Override
    public Iterator<Tile> iterator() {
        return tiles.iterator();
    }

    public void clearHand() {
        tiles.clear(); // Assuming 'tiles' is the list storing player's tiles
        System.out.println("Hand has been cleared.");
    }

}
