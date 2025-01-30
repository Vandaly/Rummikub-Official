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
        this.color = "";
    }


    public int getNumber() {
        return number;
    }

    public String getColor() {
        return color != null ? color.trim().toUpperCase() : null;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public void setColor(String color) {
        this.color = color;
    }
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



    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Tile tile = (Tile) obj;
        if(this instanceof Joker && tile instanceof Joker) return true;
        return number == tile.number && Objects.equals(color, tile.color);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number, color);
    }


}
