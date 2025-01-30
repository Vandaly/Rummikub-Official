package rummikub.game.model;

import java.util.Objects;

/**
 * Represents a tile in the Rummikub game.
 * A tile has a number (1-13) and a color (RED, BLUE, YELLOW, BLACK).
 * Jokers are special tiles that can replace any tile.
 */
public class Tile {
    public int number;
    public String color;

    /**
     * Creates a tile with a given number and color.
     *
     * @param number The number of the tile (1-13).
     * @param color  The color of the tile (RED, BLUE, YELLOW, BLACK).
     */
    public Tile(int number, String color) {
        this.number = number;
        this.color = color;
    }

    /**
     * Creates a default tile (used for uninitialized tiles or jokers).
     */
    public Tile() {
        this.number = -1;
        this.color = "";
    }

    /**
     * Gets the number of the tile.
     *
     * @return The tile's number.
     */
    public int getNumber() {
        return number;
    }

    /**
     * Gets the color of the tile, ensuring it's in uppercase.
     *
     * @return The tile's color in uppercase, or null if not set.
     */
    public String getColor() {
        return color != null ? color.trim().toUpperCase() : null;
    }

    /**
     * Sets the number of the tile.
     *
     * @param number The number to set (1-13).
     */
    public void setNumber(int number) {
        this.number = number;
    }

    /**
     * Sets the color of the tile.
     *
     * @param color The color to set (RED, BLUE, YELLOW, BLACK).
     */
    public void setColor(String color) {
        this.color = color;
    }

    /**
     * Returns the tile's representation in protocol format (e.g., "R5" for Red 5, "J" for Joker).
     *
     * @return The protocol-formatted tile string.
     */
    public String toProtocolFormat() {
        String code;
        if(this instanceof Joker){
            return "J";
        }
        String color = getColor();
        switch (color) {
            case "RED":
                code = "R";
                break;
            case "BLACK":
                code = "B";
                break;
            case "YELLOW":
                code = "Y";
                break;
            case "BLUE":
                code = "b";
                break;
            default:
                code = "J";
                return code;
        }
        return code + number;
    }

    /**
     * Returns a string representation of the tile with ANSI color codes for console output.
     *
     * @return A color-coded string representation of the tile.
     */
    public String getColoredTile() {
        String colorCode;
        switch (color != null ? color.toUpperCase() : "JOKER") {
            case "RED":
                colorCode = "\u001B[31m";
                break;
            case "BLUE":
                colorCode = "\u001B[34m";
                break;
            case "YELLOW":
                colorCode = "\u001B[33m";
                break;
            case "GREEN":
                colorCode = "\u001B[32m";
                break;
            case "BLACK":
                colorCode = "\u001B[0m";
                break;
            case "JOKER":
                colorCode = "\u001B[35m";
                break;
            default:
                colorCode = "\u001B[0m";
        }
        return colorCode + (color != null ? color + " " + number : "JOKER") + "\u001B[0m";
    }

    @Override
    public String toString() {
        return this.color + " " + this.getNumber(); // Assuming Tile has `color` and `value` fields.
    }

    /**
     * Checks if two tiles are equal.
     * Jokers are considered equal to each other regardless of attributes.
     *
     * @param obj The object to compare.
     * @return {@code true} if the tiles are equal, {@code false} otherwise.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Tile tile = (Tile) obj;
        if(this instanceof Joker && tile instanceof Joker) return true;
        return number == tile.number && Objects.equals(color, tile.color);
    }

    /**
     * Generates a hash code based on the tile's number and color.
     *
     * @return The hash code for this tile.
     */
    @Override
    public int hashCode() {
        return Objects.hash(number, color);
    }
}
