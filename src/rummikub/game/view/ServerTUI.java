package rummikub.game.view;

import java.io.PrintWriter;
import java.util.Scanner;


/**
 * A Text-Based User Interface (TUI) for the Rummikub game server.
 * This class handles user input and displays messages to the console.
 * It provides methods for retrieving different types of user input.
 */
public class ServerTUI {

	/** The PrintWriter to write messages to the console. */
	private PrintWriter console;

	/**
	 * Constructs a new ServerTUI and initializes the console output.
	 */
	public ServerTUI() {
		console = new PrintWriter(System.out, true);
	}

	/**
	 * Displays a message to the console.
	 *
	 * @param message The message to display.
	 */
	public void showMessage(String message) {
		console.println(message);
	}

	/**
	 * Prompts the user with a question and retrieves their response as a string.
	 *
	 * @param question The question to display to the user.
	 * @return The user's input as a string.
	 */
	public String getString(String question) {
		// To be implemented
		showMessage(question);
		Scanner scanner = new Scanner(System.in);
		return scanner.nextLine();
	}

	/**
	 * Prompts the user with a question and retrieves their response as an integer.
	 *
	 * @param question The question to display to the user.
	 * @return The user's input as an integer.
	 */
	public int getInt(String question) {
		// To be implemented
		showMessage(question);
		Scanner scanner = new Scanner(System.in);
		return Integer.parseInt(scanner.next());
	}

	/**
	 * Prompts the user with a question and retrieves their response as a boolean.
	 *
	 * @param question The question to display to the user.
	 * @return The user's input as a boolean.
	 */
	public boolean getBoolean(String question) {
		// To be implemented
		showMessage(question);
		Scanner scanner = new Scanner(System.in);
		return scanner.nextBoolean();

	}

	/**
	 * Handles client input received from the server.
	 * This method is currently unimplemented.
	 *
	 * @param input The input received from a client.
	 */
	public void handleClientInput(String input){

	}

}
