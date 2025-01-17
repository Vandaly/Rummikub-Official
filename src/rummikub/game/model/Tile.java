package rummikub.game.model;

import java.util.Objects;

public class Tile {
    public int number;
    public String color;

    public Tile(int number, String color) {
        this.number = number;
        this.color = color;
    }

    public Tile() {
        this.number = -1;
        this.color = null;
    }


    public int getNumber() {
        return number;
    }

    public String getColor() {
        return color != null ? color.trim().toUpperCase() : null;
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
        return colorCode + (color != null ? color + " " + number : "JOKER") + "\u001B[0m";
    }


    @Override
    public String toString() {
        return getColoredTile();
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) {
            System.out.println("Comparing same instances: " + this);
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            System.out.println("Different classes or null: " + this + " and " + o);
            return false;
        }
        Tile tile = (Tile) o;
        boolean result = number == tile.number && Objects.equals(color, tile.color);
        System.out.println("Comparing " + this + " to " + tile + ": " + result);
        return result;
    }

    @Override
    public int hashCode() {
        int hash = Objects.hash(number, color);
        System.out.println("Hashcode for " + this + ": " + hash);
        return hash;
    }



}
