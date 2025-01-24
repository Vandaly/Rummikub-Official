package rummikub.game.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Joker extends Tile {

    private List<Tile> placeHolders;
    private boolean isUsed;

    public Joker() {
        this.placeHolders = new ArrayList<>();
        this.isUsed = false;
    }

    public List<Tile> getPlaceHolders() {
        return placeHolders;
    }

    public void setPlaceHolders(List<Tile> placeHolders) {
        this.placeHolders = new ArrayList<>(placeHolders);
        if(this.placeHolders.size() > 0) {
            super.setColor(this.placeHolders.get(0).getColor());
            super.setNumber(this.placeHolders.get(0).getNumber());
        }
    }

    public void addPlaceHolder(Tile placeHolder) {
        this.placeHolders.add(placeHolder);
    }

    public boolean isUsed() {
        return isUsed;
    }

    public void setUsed(boolean used) {
        isUsed = used;
    }

    @Override
    public String toString() {
//        if (placeHolders.isEmpty()) {
//            return "\u001B[35mJOKER\u001B[0m";
//        }
//        StringBuilder placeholdersText = new StringBuilder("JOKER(");
//        placeHolders.forEach(tile -> placeholdersText.append(tile.getColoredTile()).append(", "));
//        placeholdersText.setLength(placeholdersText.length() - 2);
//        placeholdersText.append(")");
        return "\u001B[35mJOKER\u001B[0m";
    }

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

    @Override
    public int hashCode() {
        int hash = Objects.hash(super.hashCode(), placeHolders);
        System.out.println("Hashcode for " + this + " with placeholders: " + hash);
        return hash;
    }


    public void clearPlaceHolders() {
        this.placeHolders.clear();
        this.isUsed = false;
    }

}
