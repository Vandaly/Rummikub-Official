package rummikub.game.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a Joker tile in the Rummikub game.
 * A Joker can act as a placeholder for any tile and can be used in different sets.
 */
public class Joker extends Tile {

    private List<Tile> placeHolders;
    private boolean isUsed;

    /**
     * Constructs a new Joker tile.
     * Initializes an empty list of placeholders and marks the Joker as unused.
     */
    public Joker() {
        this.placeHolders = new ArrayList<>();
        this.isUsed = false;
    }

    /**
     * Gets the list of placeholder tiles that the Joker represents.
     *
     * @return The list of placeholder tiles.
     */
    public List<Tile> getPlaceHolders() {
        return placeHolders;
    }

    /**
     * Sets the placeholder tiles for this Joker.
     * The Joker takes on the attributes of the first placeholder tile.
     *
     * @param placeHolders A list of tiles that this Joker represents.
     */
    public void setPlaceHolders(List<Tile> placeHolders) {
        this.placeHolders = new ArrayList<>(placeHolders);
        if(this.placeHolders.size() > 0) {
            super.setColor(this.placeHolders.get(0).getColor());
            super.setNumber(this.placeHolders.get(0).getNumber());
        }
    }

    /**
     * Adds a single placeholder tile to the Joker.
     *
     * @param placeHolder The tile to add as a placeholder.
     */
    public void addPlaceHolder(Tile placeHolder) {
        this.placeHolders.add(placeHolder);
    }

    /**
     * Checks whether the Joker has been used in a set.
     *
     * @return {@code true} if the Joker has been used, {@code false} otherwise.
     */
    public boolean isUsed() {
        return isUsed;
    }

    /**
     * Sets the usage status of the Joker.
     *
     * @param used {@code true} to mark the Joker as used, {@code false} otherwise.
     */
    public void setUsed(boolean used) {
        isUsed = used;
    }

    /**
     * Returns a string representation of the Joker.
     * If it has placeholders, it displays the placeholder tiles.
     *
     * @return A string representation of the Joker.
     */
    @Override
    public String toString() {
        if (placeHolders.isEmpty()) {
            return "JOKER";
        }
        StringBuilder placeholdersText = new StringBuilder("JOKER(");
        placeHolders.forEach(tile -> placeholdersText.append(tile.toString()).append(", "));
        placeholdersText.setLength(placeholdersText.length() - 2);
        placeholdersText.append(")");
        return placeholdersText.toString();
    }

    /**
     * Checks whether this Joker is equal to another object.
     * Two Jokers are considered equal if they have the same placeholders.
     *
     * @param o The object to compare with.
     * @return {@code true} if the objects are equal, {@code false} otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            System.out.println("Superclass equals failed for: " + this + " and " + o);
            return false;
        }
        Joker joker = (Joker) o;
        joker.setPlaceHolders(this.getPlaceHolders());
        boolean result = super.equals(o) && Objects.equals(placeHolders, joker.placeHolders);
        System.out.println("Comparing " + this + " to " + joker + " with placeholders: " + result);
        return result;
    }

    /**
     * Generates a hash code for the Joker.
     *
     * @return The hash code value for this Joker.
     */
    @Override
    public int hashCode() {
        int hash = Objects.hash(super.hashCode(), placeHolders);
        System.out.println("Hashcode for " + this + " with placeholders: " + hash);
        return hash;
    }

    /**
     * Clears the placeholders and resets the Joker's usage status.
     */
    public void clearPlaceHolders() {
        this.placeHolders.clear();
        this.isUsed = false;
    }
}
