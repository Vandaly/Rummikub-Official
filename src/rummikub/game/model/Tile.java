package rummikub.game.model;

import java.util.Objects;

public class Tile {
    private int number;
    private String color;
    private boolean isJoker;

    public Tile(int number, String color) {
        this.number = number;
        this.color = color;
        this.isJoker = false;
    }

    public Tile() {
        this.number = -1;
        this.color = null;
        this.isJoker = true;
    }

    public Tile(int number, String color, boolean isJoker) {
        this.number = number;
        this.color = color;
        this.isJoker = isJoker;
    }

    public int getNumber() {
        return number;
    }

    public String getColor() {
        return color;
    }

    public boolean isJoker() {
        return isJoker;
    }

    @Override
    public String toString() {
        return getColoredTile();
    }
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
        return colorCode + (isJoker ? "JOKER" : color + " " + number) + "\u001B[0m";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true; // Check for reference equality
        if (obj == null || getClass() != obj.getClass()) return false; // Check for type
        Tile tile = (Tile) obj;
        return number == tile.number &&
               isJoker == tile.isJoker &&
               Objects.equals(color, tile.color);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number, color, isJoker);
    }
}
