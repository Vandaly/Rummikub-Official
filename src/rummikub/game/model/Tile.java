package rummikub.game.model;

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
        return isJoker ? "JOKER" : color + " " + number;
    }

}
