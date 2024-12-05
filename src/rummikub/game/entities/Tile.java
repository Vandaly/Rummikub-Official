package rummikub.game.entities;

public class Tile {
    private int number;
    private String color;
    private boolean isJoker;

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
}
