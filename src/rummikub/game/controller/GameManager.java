package rummikub.game.controller;

import rummikub.game.model.*;
import rummikub.game.model.Set;
import rummikub.network.Protocol;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages the game flow, including player turns, board state, and move execution.
 */
public class GameManager {
    private Board board;
    private Deck deck;
    private List<Player> players;
    public int currentPlayerIndex;
    private Timer turnTimer;
    private static final int TURN_TIME_LIMIT = 30;
    private Game game;
    private BoardController boardController;
    private PlayerController playerController;

    /**
     * Retrieves the list of players in the game.
     *
     * @return the list of players.
     */
    public List<Player> getPlayers() {
        return players;
    }

    /**
     * Retrieves the player controller.
     *
     * @return the player controller instance.
     */
    public PlayerController getPlayerController() {
        return playerController;
    }

    /**
     * Constructs a GameManager instance.
     *
     * @param game    the game instance
     * @param board   the board instance
     * @param deck    the deck instance
     * @param players the list of players
     */
    public GameManager(Game game, Board board, Deck deck, List<Player> players) {
        this.board = board;
        this.game = game;
        this.deck = deck;
        this.players = players;
        this.currentPlayerIndex = 0;
        this.turnTimer = new Timer();
        this.boardController = new BoardController(board);
        this.playerController = new PlayerController();
    }
    public GameManager(Board board, Deck deck, List<Player> players) {
        this.board = board;
        this.game = new Game(players,board,deck);
        this.deck = deck;
        this.players = players;
        this.currentPlayerIndex = 0;
        this.turnTimer = new Timer();
        this.boardController = new BoardController(board);
        this.playerController = new PlayerController();
    }

    /**
     * Resets all players for a new round.
     * - Clears hands
     * - Resets scores
     * - Resets board for ComputerPlayers
     */

    public void resetAllPlayers() {
        System.out.println("Resetting all players for a new round...");

        for (Player player : players) {
            System.out.println("Resetting player: " + player.getName());

            if (player instanceof ComputerPlayer) {
                ((ComputerPlayer) player).resetComputerPlayer();
            } else {
                player.setHand(new Hand(new ArrayList<>()));
                player.setPlayedInitialMeld(false);
                System.out.println("Hand reset: " + player.getHand().getTiles());
            }
        }

        board.getSets().clear();
        System.out.println("Game board reset!");
        game.endRound();
        System.out.println("Deck shuffled!");
    }



    /**
     * Retrieves the game instance.
     *
     * @return the game instance.
     */
    public Game getGame(){
        return this.game;
    }

    /**
     * Retrieves the board instance.
     *
     * @return the board instance.
     */
    public Board getBoard(){
        return this.board;
    }

    // Set: 1 2  3 /  3 4 5     123  345
    // place RED 3 in set 1
    /**
     * Advances to the next player's turn, allowing them to take actions such as placing tiles,
     * merging sets, splitting sets, or ending their turn.
     *
     * Preconditions:
     * - The game must be running.
     * - The current player must have a valid hand and access to the board.
     *
     * Postconditions:
     * - If a valid move is made, the board is updated.
     * - If the board becomes invalid, it is reverted to its previous state.
     * - If the player does not play a tile, they draw one from the deck.
     * - The turn moves to the next player.
     */
    public void nextTurn() {
        Player currentPlayer = players.get(currentPlayerIndex);
        System.out.println("It's " + currentPlayer.getName() + "'s turn. You have 30 seconds!");
//        boardController.displayBoard();
//        System.out.println(currentPlayer.getName() + " hand: " + currentPlayer.getHand().getTiles());

        List<Set> originalBoardState = boardController.deepCopyBoardSets(board.getSets());
        List<Tile> originalHand = playerController.deepCopyHand(currentPlayer.getHand().getTiles());
        boolean hasPlacedTile = false;

        Scanner scanner = new Scanner(System.in);
//        long turnStartTime = System.currentTimeMillis();
        boolean endTurn = false;
        int setIndex = 0;
        int setIndexOne = 0;
        int setIndexTwo = 0;
        Tile tileToSplitOn = null;
//        (System.currentTimeMillis() - turnStartTime) < TURN_TIME_LIMIT * 1000
        if (currentPlayer instanceof ComputerPlayer) {
            System.out.println(currentPlayer.getName() + " hand: " + currentPlayer.getHand().getTiles());
            ((ComputerPlayer) currentPlayer).takeTurn(board, deck, playerController);
        } else if (!(currentPlayer instanceof ComputerPlayer)) {
            while (!endTurn) {
                System.out.println("Enter your action (e.g., 'merge set 1 and set 2','split set 1 on BLUE 5', 'on set 1 add BLUE 5', 'place RED 1,RED 2,RED 3|BLUE 2,RED 2,YELLOW 2...', or 'end turn'): ");
                boardController.displayBoard();
                System.out.println(currentPlayer.getName() + " hand: " + currentPlayer.getHand().getTiles());
                String input = scanner.nextLine();

                if (input.equalsIgnoreCase("end turn")) {
                    endTurn = true;
                    playerController.drawTile(currentPlayer, deck);
                } else if (input.startsWith("on set")) {
                    if (!currentPlayer.hasPlayedInitialMeld()) {
                        System.out.println("Cannot manipulate board in initial meld");
                        continue;
                    }
                    handleAddToSet(input, currentPlayer);
                } else if (input.startsWith("place")) {
                    List<Set> setsToPlace = parseTiles(input.replace("place", "").trim());
                    List<Tile> tilesToPlace = setsToPlace.stream().flatMap(set -> set.getTiles().stream()).toList();
                    if (!setsToPlace.isEmpty() && currentPlayer.getHand().containsAll(tilesToPlace)) {
                        if (playerController.removeTilesFromHand(currentPlayer, tilesToPlace)) {
//                        boardController.assignJokerPlaceholders(setsToPlace);
                            if (board.addNewSet(setsToPlace, currentPlayer)) {
                                System.out.println("Set placed successfully: " + setsToPlace);
                                if (!currentPlayer.hasPlayedInitialMeld()) {
                                    currentPlayer.setPlayedInitialMeld(true);
                                    break;
                                }
                            } else {
                                currentPlayer.getHand().setTiles(originalHand);
                            }
                            hasPlacedTile = true;

//                        boardController.displayBoard();
//                        break;
                        } else {
                            System.out.println("Invalid set! Could not place on the board.");
                        }
                    } else {
                        System.out.println("You do not have all the tiles you are trying to place in your hand!");
                    }
                } else if (input.startsWith("split")) {
                    if (!currentPlayer.hasPlayedInitialMeld()) {
                        System.out.println("Cannot manipulate board in initial meld");
                        continue;
                    }
                    try {
                        String[] parts = input.split(" ", 5);
                        setIndex = Integer.parseInt(parts[2]) - 1;
                        tileToSplitOn = parseTiles(parts[4]).get(0).getTiles().get(0);
                    } catch (Exception e) {
                        System.out.println("Error processing command: " + e.getMessage());
                        continue;
                    }
                    boardController.splitUpdate(board.getSets().get(setIndex), tileToSplitOn);
                } else if (input.startsWith("merge")) {
                    if (!currentPlayer.hasPlayedInitialMeld()) {
                        System.out.println("Cannot manipulate board in initial meld");
                        continue;
                    }
                    try {
                        String[] parts = input.split(" ", 6);
                        setIndexOne = Integer.parseInt(parts[2]) - 1;
                        setIndexTwo = Integer.parseInt(parts[5]) - 1;
                    } catch (Exception e) {
                        System.out.println("Error processing command: " + e.getMessage());
                        continue;
                    }
                    boardController.mergeSets(setIndexOne, setIndexTwo);
                } else {
                    System.out.println("Unknown command. Try again.");
                }
            }
        }

//        if (!hasPlacedTile) {
//            playerController.drawTile(currentPlayer, deck);
//        }
        if (!boardController.validateBoard(board)) {
            boardController.revertState(board, originalBoardState);
            currentPlayer.getHand().setTiles(originalHand);
            playerController.drawTile(currentPlayer, deck);
        }
        moveToNextPlayer();

    }

    /**
     * Attempts to add a specified tile to an existing set on the board.
     * The input command should follow the format: "on set X add COLOR NUMBER",
     * where X is the set index (1-based), and COLOR NUMBER represents the tile.
     * If the addition is valid, the tile is removed from the player's hand and added to the set.
     *
     * If the addition is invalid (e.g., tile doesn't fit the set's rules or isn't in the player's hand),
     * an error message is printed, and no changes are made.
     *
     * @param input         the command specifying the set and tile to add.
     * @param currentPlayer the player attempting the action.
     * @return true if the tile was successfully added, false otherwise.
     */
    private boolean handleAddToSet(String input, Player currentPlayer) {
        try {
            String[] parts = input.split(" ", 5);
            int setIndex = Integer.parseInt(parts[2]) - 1;
            Tile tileToAdd = parseTiles(parts[4]).get(0).getTiles().get(0);

            if (boardController.addTileToSet(board,setIndex, tileToAdd)) {
                if (!playerController.removeTilesFromHand(currentPlayer, List.of(tileToAdd))) {
                    System.out.println("Tile: " + tileToAdd + " not in hande");
                    return false;
                }
                System.out.println("Tile " + tileToAdd + " successfully added to set " + (setIndex + 1));
                return true;
            } else {
                System.out.println("Invalid addition. Tile " + tileToAdd + " cannot be added to set " + (setIndex + 1));
                return false;
            }
        } catch (Exception e) {
            System.out.println("Error processing command: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks if it's the given player's turn.
     *
     * @param player the player to check
     * @return true if it's the player's turn, false otherwise.
     */
    public boolean isPlayerTurn(Player player) {
        System.out.println("Current player: " + players.get(currentPlayerIndex).getName());
        System.out.println("Checking turn for player: " + player.getName());
        return players.get(currentPlayerIndex).equals(player);
    }

    /**
     * Sets the game instance.
     *
     * @param game the game instance
     */
    public void setGame(Game game) {
        this.game = game;
    }

    /**
     * Adds a player to the game.
     *
     * @param player the player to add
     */
    public synchronized void addPlayer(Player player) {
        if (!players.contains(player)) {
            players.add(player);
            System.out.println("Player " + player.getName() + " added to the game");
        }
    }

    /**
     * Moves to the next player in the turn order.
     */
    public void moveToNextPlayer() {
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        System.out.println("Turn advanced. Current player index: " + currentPlayerIndex + ", Player: " + players.get(currentPlayerIndex).getName());
    }

    /**
     * Converts a formatted string into a list of tile sets.
     * The input string represents sets separated by '|', and tiles within a set
     * are separated by ',' (e.g., "RED 5,BLUE 6|YELLOW 2,RED 2,BLACK 2").
     * Each tile is described by its color and number, while Jokers are represented as "JOKER".
     * If the input is empty or incorrectly formatted, an error message is printed,
     * and parsing continues for valid parts.
     *
     * @param input the formatted string representing sets of tiles.
     * @return a list of sets containing the parsed tiles.
     */
    private List<Set> parseTiles(String input) {
        List<Set> sets = new ArrayList<>();
        if (input == null || input.isBlank()) {
            return sets;
        }
        List<String> stringSets = Arrays.stream(input.split("\\|")).toList();
        try {
            for (String stringSet : stringSets) {
                List<Tile> set = new ArrayList<>();
                String[] tileDescriptions = stringSet.trim().split(",");
                for (String desc : tileDescriptions) {
                    String[] parts = desc.split(" ");
                    String color = parts[0];
                    if (color.equalsIgnoreCase("JOKER")) {
                        set.add(new Joker());
                    } else {
                        int number = Integer.parseInt(parts[1]);
                        set.add(new Tile(number, color));
                    }
                }
                sets.add(new Set(set));
            }
        } catch (Exception e) {
            System.out.println("Error parsing tiles: " + e.getMessage());
        }
        return sets;
    }

    /**
     * Executes a sequence of moves for a player, modifying the board and their hand accordingly.
     *
     * Preconditions:
     * - The player must be in the game and it must be their turn.
     * - The move list must be a valid sequence of actions.
     * - If the player has not played their initial meld, they cannot manipulate existing sets.
     *
     * Postconditions:
     * - If all moves are valid, the board and player’s hand are updated.
     * - If any move is invalid, the board and hand state are reverted.
     * - If the player has not played their initial meld, they must complete it successfully.
     * - The function returns a protocol status string indicating success or the specific error.
     *
     * @param moveList the list of moves to execute.
     * @param player   the player making the moves.
     * @return a protocol status string indicating success or failure.
     */
    public String executeMoves(String[] moveList,Player player){
        String success = "1";
        String deckEmpty = "0";
        if(!isPlayerTurn(player)){
            System.out.println("Not your turn");
            return Protocol.INVALID_ILLEGAL_ACTION;
        }
        if(moveList[0].equals("[]")) {
            if(game.getDeck().isEmpty()){
                game.incrementSkipCount();
                return deckEmpty;
            }
            System.out.println(moveList);
            playerController.drawTile(player,game.getDeck());
            return success;
        }
        List<Set> originalBoard = boardController.deepCopyBoardSets(board.getSets());
        List<Tile> originalHand = playerController.deepCopyHand(player.getHand().getTiles());
        HashSet<Integer> setsManipulatedIndexes = new HashSet<>();
        for(String move:moveList){
            String[] parts = move.split(",");
            String action = parts[0];
            System.out.println(action);
            if(action.equals("P")){
                String tileData = parts[1];
                int toSetIndex = Integer.parseInt(parts[2]);
                int toIndex = Integer.parseInt(parts[3].replaceAll("^\\[|\\]$", ""));
                Tile tile = parseTile(tileData);
                setsManipulatedIndexes.add(toSetIndex);
                if(!player.getHand().contains(tile)){
                    revertState(originalBoard,player,originalHand);
                    return Protocol.INVALID_TILE_NOT_OWNED;
                }
                if(!player.hasPlayedInitialMeld() && board.getSets().size()-1 > toSetIndex){
                    return Protocol.INVALID_ILLEGAL_ACTION;
                }
                if(!boardController.placeTile(toSetIndex,tile,toIndex)){
                    revertState(originalBoard,player,originalHand);
                    return Protocol.INVALID_TILE_ALREADY_EXISTS;
                }
                playerController.removeTilesFromHand(player,List.of(tile));

            } else{
                if(!player.hasPlayedInitialMeld()){
                    return Protocol.INVALID_ILLEGAL_ACTION;
                }
                int fromSetIndex = Integer.parseInt(parts[1]);
                String tileData = parts[2];
                int toSetIndex = Integer.parseInt(parts[3]);
                int toIndex = Integer.parseInt(parts[4].replaceAll("^\\[|\\]$", ""));
                Tile tile = parseTile(tileData);
                if(!boardController.moveTile(fromSetIndex,tile,toSetIndex,toIndex)){
                    revertState(originalBoard,player,originalHand);
                    return Protocol.INVALID_TILE_ALREADY_EXISTS;
                }

            }
        }
        List<Set> setsManipulated = setsManipulatedIndexes.stream().map(board.getSets()::get).collect(Collectors.toList());
        if(!player.hasPlayedInitialMeld() && !board.isValidInitialMeld(setsManipulated)){
            revertState(originalBoard,player,originalHand);
            return Protocol.INVALID_INSUFFICIENT_POINTS;
        }
        System.out.println(board.toProtocolFormat());
        if(!boardController.validateBoard(board)){
            revertState(originalBoard,player,originalHand);
            return Protocol.INVALID_ILLEGAL_ACTION;
        }
        player.setPlayedInitialMeld(true);
        return success;
    }

    /**
     * Reverts the board and player state to the original state.
     *
     * @param originalBoard the original board state
     * @param player        the player instance
     * @param originalHand  the original hand of the player
     */
    private void revertState(List<Set> originalBoard,Player player,List<Tile> originalHand){
        boardController.revertState(this.board,originalBoard);
        player.getHand().setTiles(originalHand);
    }

    /**
     * Parses a tile from a string representation.
     *
     * @param tileData the string representation of the tile
     * @return the parsed tile instance
     */
    private Tile parseTile(String tileData){
        if(tileData.equals("J")){
            return new Joker();
        }
        char color = tileData.charAt(0);
        int number = Integer.parseInt(tileData.substring(1));
        Tile tile = switch (color){
            case 'R' -> new Tile(number,"RED");
            case 'B' -> new Tile(number,"BLACK");
            case 'b' -> new Tile(number,"BLUE");
            default -> new Tile(number,"YELLOW");
        };
        return tile;
    }
}
