package rummikub.game.model;

public class Joker extends Tile {

    private Tile placeHolder;
    private boolean isUsed;

    public Joker() {
        this.placeHolder = null;
        this.isUsed = false;
    }


    public Tile getPlaceHolder() {
        return placeHolder;
    }

    public void setPlaceHolder(Tile placeHolder) {
        this.placeHolder = placeHolder;
    }


    public boolean isUsed() {
        return isUsed;
    }

    public void setUsed(boolean used) {
        isUsed = used;
    }

    @Override
    public String toString() {
        return (placeHolder != null)
                ? "JOKER(" + placeHolder.getColoredTile() + ")"
                : "\u001B[35mJOKER\u001B[0m"; // Purple for Joker
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Joker)) return false;
        return true; // All Joker instances are treated as equal
    }


    @Override
    public int hashCode() {
        return placeHolder != null ? placeHolder.hashCode() : 0;
    }

    public void clearPlaceHolder() {
        this.placeHolder = null;
        this.isUsed = false;
    }


}
