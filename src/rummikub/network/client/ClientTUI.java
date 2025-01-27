package rummikub.network.client;

import rummikub.game.model.Set;
import rummikub.game.model.Tile;
import rummikub.network.Protocol;

import java.io.PrintWriter;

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
    public ClientTUI(){
        console = new PrintWriter(System.out,true);
        latestHand = new StringBuilder();
    }
    private String formatTile(String tile) {
        char colorCode = tile.charAt(0);
        String value = tile.substring(1);
        Protocol.TileColor tileColor = null;
        String ansiColor = "\u001B[0m";

        for (Protocol.TileColor color : Protocol.TileColor.values()) {
            if (color.getCode() == colorCode) {
                tileColor = color;
                ansiColor = switch (color.name()) {
                    case "RED" -> "\u001B[31m";
                    case "BLUE" -> "\u001B[34m";
                    case "YELLOW" -> "\u001B[33m";
                    case "BLACK" -> "\u001B[0m";
                    case "JOKER" -> "\u001B[35m";
                    default -> "\u001B[0m";
                };
                break;
            }
        }

        if (tileColor == null) {
            return ansiColor + "UNKNOWN " + value + "\u001B[0m";
        }

        return ansiColor + tileColor.name() + " " + value + "\u001B[0m";
    }

    public void printMenu(){
        console.println(MENU);
    }
    public void displayHello(String players, String features){
        console.println("========== Welcome To Rummikub ===========");
        if (features == null || features.isEmpty()) {
            features = "no extra features available";
        }
        console.println("Players currently in Game: "+players+"\nServer extra features are: "+features);
        console.println("===================================");
        printMenu();
    }
    public void announceNewPlayer(String playerName){
        console.println("========== New Player ===========");
        console.println(playerName+" has joined the game.");
        console.println("===================================");
    }
    public void announceGameStart(){
        console.println("========== Game Starting ===========");
        console.println("The game is starting, get ready for some fun!");
        console.println("===================================");
    }
    public void announceTurn(String playerName){
        if(playerName.equals("YOUR")){
            console.println("========== YOUR TURN ===========");
            console.println(MENU);
        } else {
            console.println("===================================");
            console.println(playerName.toUpperCase()+"'s turn");
        }
    }
    public void displayHand(String handData){
        StringBuilder formattedHand = new StringBuilder("your hand: [");
        if (handData.equals("[]")) {
            formattedHand.append("] --> your hand is empty");
            latestHand = formattedHand;
            displayLatestHand();
            return;
        }

        String[] hand = handData.replace("[", "").replace("]", "").split(",");
        for (int i = 0; i < hand.length; i++) {
            formattedHand.append(formatTile(hand[i]));
            if (i < hand.length - 1) {
                formattedHand.append(", ");
            }
        }
        formattedHand.append("]");
        latestHand = formattedHand;
        displayLatestHand();
    }
    public void displayLatestHand(){
        console.println("========== Current Hand ===========");
        console.println(latestHand);
        console.println("===================================");
    }
    public void announceTimeOut(String playerName) {
        console.println("========== TIMEOUT ===========");
        console.println("Sorry "+playerName.toUpperCase()+" you have ran out of time");
        console.println("Drawing a card...");
    }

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
    public void announceGameEnd(String winner){
        console.println("========== Game Has Ended ===========");
        console.println("The winner is "+winner.toUpperCase());
        console.println("===================================");
        console.println("\n Would you like to start a new game? (YES or NO)");
    }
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

    public void showMessage(String message){
        console.println(message);
    }

}
