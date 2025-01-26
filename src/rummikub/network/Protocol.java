package rummikub.network;

/**
 * Protocol for implementing the game Rummikub for the BIT Programming Project 2024-2025.
 * This class defines all commands, separators, and error codes required for server-client communication.
 * It also contains some trivial helper methods that might aid your implementation.
 */
public class Protocol {

    //------------------- General Implementation -------------------//

    /** Separator used for splitting commands and arguments. */
    public static final String COMMAND_SEPARATOR = "~";

    /** Separator for lists and enumerations. */
    public static final String LIST_SEPARATOR = ",";

    /** Maximum allowed characters in a player name. */
    public static final int MAX_NAME_CHARACTERS = 15;

    /** Prohibited characters in player names. */
    public static final String[] INVALID_NAME_CHARACTERS = {COMMAND_SEPARATOR, LIST_SEPARATOR};

    /** Mapping of tile colors to their corresponding character.
     * You can use this so you can keep the colors consistent throughout your code.
     * Example usage:
     *
     * TileColor color = TileColor.RED; // = Natural language representation of a red tile
     * String message = "PLACE~" + color.getCode() + "10"; // Preparing protocol command "PLACE~R10"
     * System.out.println(message); // Output = "PLACE~R10"
     *
     * !Using this is fully optional and is only meant to help you organize your code better.!*/
    public enum TileColor {
        RED('R'), BLACK('B'), YELLOW('Y'), BLUE('b'), JOKER('J');

        private final char code;

        TileColor(char code) {
            this.code = code;
        }

        public char getCode() {
            return code;
        }
    }


    //------------------- Server-Side Commands -------------------//

    public static final String SERVER_HELLO = "HELLO";
    public static final String SERVER_WELCOME = "WELCOME";
    public static final String SERVER_START = "START";
    public static final String SERVER_HAND = "HAND";
    public static final String SERVER_TURN = "TURN";
    public static final String SERVER_BOARD = "BOARD";
    public static final String SERVER_ROUND = "ROUND";
    public static final String SERVER_ENDGAME = "ENDGAME";
    public static final String SERVER_TIMEOUT = "TIMEOUT";
    public static final String SERVER_INVALID = "INVALID";
    public static final String SERVER_ERROR = "ERROR";
    public static final String SERVER_DISCONNECTED = "DISCONNECTED";

    //------------------- Client-Side Commands -------------------//

    public static final String CLIENT_HELLO = "HELLO";
    public static final String CLIENT_READY = "READY";
    public static final String CLIENT_MOVES = "MOVES";
    public static final String CLIENT_BOARD = "BOARD";
    public static final String CLIENT_HAND = "HAND";
    public static final String CLIENT_PLAYAGAIN = "PLAYAGAIN";
    public static final String CLIENT_DISCONNECT = "DISCONNECT";

    //------------------- Player Actions -------------------//

    /** Action types for moves. */
    public static final String ACTION_MOVE = "M"; // Move a tile
    public static final String ACTION_PLACE = "P"; // Place a tile
    public static final String ACTION_DRAW = ""; // Draw a tile

    //------------------- Optional Features -------------------//

    public static final String FEATURE_CHAT = "C";
    public static final String FEATURE_MULTI_GAME = "M";
    public static final String FEATURE_LOBBY = "L";
    public static final String FEATURE_TWIST = "T";

    //------------------- Error and Invalid Codes -------------------//

    /** Error codes. */
    public static final String ERROR_CONNECTION_REFUSED = "000";
    public static final String ERROR_PLAYER_UNKNOWN = "001";
    public static final String ERROR_INVALID_NAME = "002";
    public static final String ERROR_UNSUPPORTED_FLAG = "003";

    /** Invalid action codes. */
    public static final String INVALID_UNKNOWN_COMMAND = "004";
    public static final String INVALID_ILLEGAL_ACTION = "005";
    public static final String INVALID_TILE_NOT_OWNED = "006";
    public static final String INVALID_TILE_ALREADY_EXISTS = "007";
    public static final String INVALID_INSUFFICIENT_POINTS = "008";

    //------------------- Utility Methods -------------------//

    /**
     * Validates a player name against protocol rules.
     * @param name The name to validate.
     * @return True if the name is valid, false otherwise.
     */
    public static boolean isValidName(String name) {
        if (name == null || name.length() > MAX_NAME_CHARACTERS) {
            return false;
        }
        for (String invalidChar : INVALID_NAME_CHARACTERS) {
            if (name.contains(invalidChar)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Encodes multiple String arguments or a String[] into a protocol-compliant string.
     * @param args The arguments to encode.
     * @return Encoded string.
     */
    public static String encodeArgs(String... args) {
        return String.join(COMMAND_SEPARATOR, args);
    }

    /**
     * Decodes a protocol-compliant string into an array of arguments.
     * @param message The string to decode.
     * @return Decoded arguments as an array.
     */
    public static String[] decodeArgs(String message) {
        return message.split(COMMAND_SEPARATOR);
    }
    /**
     * Decodes a protocol-compliant substring of the MOVES command which contains multiple moves.
     * This will split String "[P,R11,1,0],[P,B11,1,1],[P,b11,1,2]" into a String[] that contains elements:
     * (Element 1) P,R11,1,0
     * (Element 2) ,
     * (Element 3) P,B11,1,1
     * (Element 4) ,
     * (Element 5) P,b11,1,2
     * @param message The string to decode.
     * @return Decoded arguments as an array.
     */
    public static String[] splitMoves(String message) {
        String[] parts = message.split("\\[|\\]");
        return parts;
    }

}


