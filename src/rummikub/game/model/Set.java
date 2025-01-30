package rummikub.game.model;

import java.util.*;
import java.util.stream.Collectors;

public class Set {
    private List<Tile> tiles;

    public Set() {
        this.tiles = new ArrayList<>();
    }

    public Set(List<Tile> initialTiles) {
        this.tiles = new ArrayList<>(initialTiles);
    }

    public List<Tile> getTiles() {
        return tiles;
    }

    public boolean isValid() {
//        System.out.println("The tiles being tested are: "+tiles);
        if (tiles.size() < 3) {
//            System.out.println("Set is invalid: Less than 3 tiles.");
            return false;
        }
        if(tiles.size() == 3 && tiles.stream().filter(tile -> tile instanceof Joker).count() == 2){
            return true;
        }
        this.assignJokerPlaceHolders();
//        System.out.println(this.getTiles().get(0).getColor()+ " "+this.getTiles().get(0).getNumber()+"\n"+this.getTiles().get(3).getColor()+" "+this.getTiles().get(3).getNumber());
        boolean validRun = isRun(tiles);
        if (validRun) {
//            System.out.println("Set is a valid run.");
//            System.out.println(tiles);
            return true;
        }
        boolean validGroup = isGroup(tiles);
        if (validGroup) {
//            System.out.println("Set is a valid group.");
//            System.out.println(tiles);
            return true;
        }
//        System.out.println("Set is invalid: Not a run or group.");
        return false;
    }
    public boolean isRun(List<Tile> tiles) {
        if(tiles.size() > 13){
            return false;
        }
        if (tiles.stream().anyMatch(tile -> !tile.getColor().equals(tiles.get(0).getColor()))) {
//            System.out.println("Invalid run: Mixed colors.");
            return false;
        }
        for (int i = 0; i < tiles.size() - 1; i++) {
            int diff = tiles.get(i + 1).getNumber() - tiles.get(i).getNumber() - 1;
            if (diff != 0) {
//                System.out.println("Invalid run: not a sequence of numbers");
                return false;
            }
        }
        return true;
    }
    public boolean isGroup(List<Tile> tiles) {
        if (tiles.size() > 4){
//            System.out.println("Invalid group: A group cannot have more than 4 tiles");
            return false;
        }
        List<Tile> nonJokers = tiles.stream().filter(tile -> !(tile instanceof Joker)).toList();
        if(tiles.stream().anyMatch(tile -> tile.getNumber() != tiles.get(0).getNumber())){
//            System.out.println("Invalid group: Numbers do not match.");
            return false;
        }
        java.util.Set<String> colors = new java.util.HashSet<>();
        for (Tile tile : tiles) {
            if (!colors.add(tile.getColor())) {
//                System.out.println("Invalid group: Duplicate color detected - " + tile.getColor());
                return false;
            }
        }
        return true;
    }
    public List<Set> splitSet(Tile tile){
        List<Tile> originalTiles = this.getTiles();
        int splitIndex = originalTiles.indexOf(tile);
        if(splitIndex == -1){
            System.out.println("Tile "+tile+" not found in the set");
            return List.of(this);
        }
        List<Tile> firstPart = originalTiles.subList(0,splitIndex);
        List<Tile> secondPart = originalTiles.subList(splitIndex,originalTiles.size());
        Set firstSet = new Set(firstPart);
        Set secondSet = new Set(secondPart);
        return List.of(firstSet,secondSet);
    }


    public boolean canAddTile(Tile tile) {
        if (tiles.isEmpty()) {
            return true;
        }

        if (isGroup(tiles)) {
            return canAddToGroup(tile);
        } else if (isRun(tiles)) {
            return canAddToRun(tile);
        }

        return false;
    }

    public void addTile(Tile tile) {
        if (canAddTile(tile)) {
            tiles.add(tile);

            tiles.sort(Comparator.comparingInt(Tile::getNumber));
        } else {
            throw new IllegalArgumentException("Tile cannot be added to this set.");
        }
    }

    private boolean canAddToGroup(Tile tile) {
        if (tiles.stream().anyMatch(t -> t.getColor().equals(tile.getColor()))) {
            return false;
        }
        return tile.getNumber() == tiles.get(0).getNumber();
    }
    public void assignJokerPlaceHolders(){
        for(int i = 0; i < this.tiles.size();i++){
            Tile currentTile = this.tiles.get(i);
            if(currentTile instanceof Joker){
                Joker joker = (Joker) currentTile;
                joker.clearPlaceHolders();
                joker.setPlaceHolders(determinePlaceHolder(i));
            }
        }
    }
    public List<Tile> determinePlaceHolder(int jokerIndex){
        List<Integer> nonJokerNumbers = this.tiles.stream().filter(tile -> !(tile instanceof Joker)).map(Tile::getNumber).toList();
        List<String> nonJokerColors = this.tiles.stream().map(Tile::getColor).toList();
        boolean isGroup = nonJokerNumbers.stream().allMatch(number -> number.equals(nonJokerNumbers.get(0)));
        List<String> availableColors = new ArrayList<>(List.of("RED","BLUE","YELLOW","BLACK").stream().filter(color -> !nonJokerColors.contains(color)).toList());
        if(availableColors.isEmpty()){
            availableColors.add("RED");
        }
        int setSize = this.tiles.size();
        List<Tile> tiles = switch (setSize){
            case 1,2 -> new ArrayList<>();
            default -> {
                Tile previousTile = jokerIndex > 0 ? this.tiles.get(jokerIndex-1):null;
                Tile nextTile = jokerIndex < this.tiles.size()-1 ? this.tiles.get(jokerIndex+1):null;
                List<Tile> placeHolders = new ArrayList<>();
                Tile placeHolder;
                if(previousTile != null){
                    placeHolder = isGroup ? new Tile(previousTile.getNumber(),availableColors.get(0)):new Tile(previousTile.getNumber()+1,previousTile.getColor());
                    placeHolders.add(placeHolder);
                } else{
                    if(nextTile instanceof Joker){
                        nextTile = this.tiles.get(jokerIndex+2);
                        placeHolder = isGroup ? new Tile(nextTile.getNumber(),availableColors.get(0)):new Tile(nextTile.getNumber()-2, nextTile.getColor());
                    } else {
                        placeHolder = isGroup ? new Tile(nextTile.getNumber(),availableColors.get(0)):new Tile(nextTile.getNumber()-1, nextTile.getColor());
                    }

                    placeHolders.add(placeHolder);
                }
                yield placeHolders;
            }
        };
        return tiles;
    }

    /**
     * Checks if the tile can be added to a run.
     */
    private boolean canAddToRun(Tile tile) {
        String color = tiles.get(0).getColor();
        if (!tile.getColor().equals(color)) {
            return false;
        }

        int min = tiles.get(0).getNumber();
        int max = tiles.get(tiles.size() - 1).getNumber();

        return tile.getNumber() == min - 1 || tile.getNumber() == max + 1;
    }
    public String toProtocolFormat(){
        return "["+tiles.stream().map(Tile::toProtocolFormat).collect(Collectors.joining(","))+"]";
    }

    @Override
    public String toString() {
        return "Set: " + tiles.toString();
    }
}
