package rummikub.network.client;

import rummikub.network.Protocol;

import java.io.PrintWriter;

/**
 * The ClientTUI (Text-based User Interface) class handles user interaction in the Rummikub game.
 * It displays messages, board updates, hand information, and game status updates to the user.
 */
public class ClientTUI{
    private PrintWriter console;
    private StringBuilder latestHand;
    private final String MENU = """
            ====================================== Available Commands ==================================================
            READY                            - Indicate that you are ready to start the game.
            MOVES <moveList>                 - Send your moves to the server. Example: MOVES [P,R11,1,0],[P,B11,1,1].
            BOARD                            - Request the current board state from the server.
            HAND                             - Request your current hand from the server.
            PLAYAGAIN <YES/NO>               - Indicate if you want to play another game after the current one ends.
            DISCONNECT                       - Disconnect from the server and exit the game.
            HELP                             - Display this list of available commands.
            ============================================================================================================
            """;

    /**
     * Constructs a ClientTUI instance, initializing console output and hand storage.
     */
    public ClientTUI(){
        console = new PrintWriter(System.out,true);
        latestHand = new StringBuilder();
    }

    /**
     * Formats a tile for display by applying color coding and readable text.
     *
     * @param tile The tile in raw format, e.g., "R11".
     * @return A formatted tile string with color codes.
     */
    private String formatTile(String tile) {
        String[] parts = tile.trim().split(",");
        if (tile == null || tile.isEmpty()) {
            return "\u001B[0mUNKNOWN " + tile + "\u001B[0m";
        }

        char code = tile.charAt(0);
        String value = tile.substring(1);
        String colorName;
        String colorCode;
        switch (code){
            case 'R' -> { colorName = "RED"; colorCode = "\u001B[31m"; }
            case 'B' -> { colorName = "BLACK"; colorCode = "\u001B[37m"; }
            case 'Y' -> { colorName = "YELLOW"; colorCode = "\u001B[33m"; }
            case 'b' -> { colorName = "BLUE"; colorCode = "\u001B[34m"; }
            case 'J' -> { colorName = "JOKER"; colorCode = "\u001B[35m"; }
            default -> {colorName = "UNKNOWN"; colorCode = "\u001B[0m";}
        }


        String formattedTile = colorCode + colorName + " "+value + "\u001B[0m";
        return formattedTile;
    }

    /**
     * Prints the available commands menu.
     */
    public void printMenu(){
        console.println(MENU);
    }

    /**
     * Displays a welcome message with player names and server features.
     *
     * @param players  The list of players currently in the game.
     * @param features Extra features available on the server.
     */
    public void displayHello(String players, String features){
        console.println("========== Welcome To Rummikub ===========");
        if (features == null || features.isEmpty()) {
            features = "no extra features available";
        }
        console.println("Players currently in Game: "+players+"\nServer extra features are: "+features);
        console.println("===================================");
        printMenu();
    }

    /**
     * Announces when a new player joins the game.
     *
     * @param playerName The name of the player who joined.
     */
    public void announceNewPlayer(String playerName){
        console.println("========== New Player ===========");
        console.println(playerName+" has joined the game.");
        console.println("===================================");
    }

    /**
     * Announces the start of the game.
     */
    public void announceGameStart(){
        console.println("========== Game Starting ===========");
        console.println("The game is starting, get ready for some fun!");
        console.println("===================================");
    }

    /**
     * Announces whose turn it is.
     *
     * @param playerName The name of the player whose turn it is.
     */
    public void announceTurn(String playerName){
        if(playerName.equals("YOUR")){
            console.println("========== YOUR TURN ===========");
            console.println(MENU);
        } else {
            console.println("===================================");
            console.println(playerName.toUpperCase()+"'s turn");
        }
    }

    /**
     * Displays the player's hand.
     *
     * @param handData The string representation of the hand.
     */
    public void displayHand(String handData) {
        handData = handData.replaceAll("\u001B\\[[;\\d]*m", "");
        StringBuilder formattedHand = new StringBuilder("Your hand: [");
        if (handData.equals("[]")) {
            formattedHand.append("] --> Your hand is empty");
            latestHand = formattedHand;
            displayLatestHand();
            return;
        }

        String[] hand = handData.replace("[", "").replace("]", "").split(",");
        for (int i = 0; i < hand.length; i++) {
            String cleanedTile = hand[i].replaceAll("\u001B\\[[;\\d]*m", "").trim();
            String formattedTile = formatTile(cleanedTile);
            formattedHand.append(formattedTile);
            if (i < hand.length - 1) {
                formattedHand.append(", ");
            }
        }

        formattedHand.append("]");
        latestHand = formattedHand;
        displayLatestHand();
    }

    /**
     * Displays the latest hand of the player.
     */
    public void displayLatestHand(){
        console.println("========== Current Hand ===========");
        console.println(latestHand);
        console.println("===================================");
    }

    /**
     * Announces that a player has timed out.
     * Displays a timeout message and informs that a card will be drawn.
     *
     * @param playerName The name of the player who has timed out.
     */
    public void announceTimeOut(String playerName) {
        console.println("========== TIMEOUT ===========");
        console.println("Sorry "+playerName.toUpperCase()+" you have ran out of time");
        console.println("Drawing a card...");
    }

    /**
     * Displays an updated view of the board after a player's turn.
     * Shows the last player's move history and the updated board state.
     *
     * @param boardData   The current state of the board as a string.
     * @param playerName  The name of the player who just completed their turn.
     * @param moveHistory The list of moves made by the player during their turn.
     */
    public void displayBoardUpdate(String boardData,String playerName,String moveHistory){
        console.println("========== Board Update ===========");
        console.println(playerName+" just finished their turn.");
        switch (moveHistory) {
            case "[TIMEOUT]" -> console.println("Move history: Player timed out");
            case "[]" -> console.println("Move history: Player drew a tile and made no moves");
            default -> console.println("Move history: "+moveHistory);
        }
        console.println("========== Current Board ==========");
        if (boardData.equals("[]")) {
            console.println("The board is currently empty. No sets to display.");
        } else {
            String [] sets = boardData.split("\\],\\[");
            int setNumber = 1;
            for (String set : sets) {
                set = set.replace("[","").replace("]","");
                console.print("Set " + setNumber + ": ");
                String[] tiles = set.split(Protocol.LIST_SEPARATOR);
                for (int i = 0; i < tiles.length;i++) {
                    console.print(formatTile(tiles[i]));
                    if (i < tiles.length - 1) {
                        console.print(", ");
                    }
                }
                console.println();
                setNumber++;
            }
        }
        console.println("===================================");
    }

    /**
     * Announces the end of a round and displays the scores of all players.
     *
     * @param playerScores A string containing the scores of all players in the format "[player1,score1,player2,score2,...]".
     */
    public void announceRoundEnd(String playerScores){
        console.println("========== Round Has Ended ===========");
        console.println("\n========== Score Board ===========\"");
        String scores = playerScores.replace("[","").replace("]","");
        String[] individualScores = scores.split(",");
        for(int i = 0; i < individualScores.length;i+=2){
            String playerName = individualScores[i];
            String playerScore = individualScores[i+1];
            console.println(playerName+": "+playerScore);
        }
        console.println("===================================");
    }

    /**
     * Announces the end of the game and displays the winner's name.
     * Prompts the user to decide whether they want to start a new game.
     *
     * @param winner The name of the player who won the game.
     */
    public void announceGameEnd(String winner){
        console.println("========== Game Has Ended ===========");
        console.println("The winner is "+winner.toUpperCase());
        console.println("===================================");
        console.println("\n Would you like to start a new game? (YES or NO)");
    }

    /**
     * Announces that a player has disconnected from the game.
     *
     * @param playerName The name of the player who disconnected.
     */
    public void announceDisconnected(String playerName){
        console.println("===================================");
        console.println(playerName+" has disconnected from the game");
        console.println("===================================");
    }

//    public static void main(String[] args) {
//        // Example Rummikub data
//        String handData = "[R10,B10,Y10,J]";
//        String emptyHandData = "[]";
//        String boardData = "[R10,B10,Y10],[B11,Y11,R11]";
//        String emptyBoardData = "[]";
//
//        // Test displayHand
//        System.out.println("=== Testing displayHand ===");
//        System.out.println("Hand with tiles:");
//        new ClientTUI().displayHand(handData);
//
//        System.out.println("\nEmpty hand:");
//        new ClientTUI().displayHand(emptyHandData);
//
//        // Test displayBoard
//        System.out.println("\n=== Testing displayBoard ===");
//        System.out.println("Board with tiles:");
//        new ClientTUI().displayBoardUpdate(boardData,"JACK","[]");
//
//        System.out.println("\nEmpty board:");
//        new ClientTUI().displayBoardUpdate(emptyBoardData,"JACK","[TIMEOUT]");
//        System.out.println("\n board with moves");
//        new ClientTUI().displayBoardUpdate(boardData,"JACK","[P,R11,1,0],[P,B11,1,1],[P,b11,1,2]");
//
//        new ClientTUI().printMenu();
//    }

    /**
     * Displays a generic message to the console.
     *
     * @param message The message to be displayed.
     */
    public void showMessage(String message){
        console.println(message);
    }


    /**
     * A test main method to display colored tile output.
     *
     * @param args Command-line arguments (not used).
     */
        public static void main(String[] args) {
            System.out.println("\u001B[31mRED\u001B[0m, \u001B[34mBLUE\u001B[0m, \u001B[33mYELLOW\u001B[0m, \u001B[30mBLACK\u001B[0m, \u001B[35mJOKER\u001B[0m");
        }



}
