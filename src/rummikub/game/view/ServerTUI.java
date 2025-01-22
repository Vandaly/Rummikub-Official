package rummikub.game.view;

import java.io.PrintWriter;
import java.util.Scanner;


/**
 * Hotel Server TUI for user input and user messages
 *
 * @author Wim Kamerman
 */
public class ServerTUI {

	/** The PrintWriter to write messages to */
	private PrintWriter console;

	/**
	 * Constructs a new HotelServerTUI. Initializes the console.
	 */
	public ServerTUI() {
		console = new PrintWriter(System.out, true);
	}

	public void showMessage(String message) {
		console.println(message);
	}

	public String getString(String question) {
		// To be implemented
		showMessage(question);
		Scanner scanner = new Scanner(System.in);
		return scanner.nextLine();
	}

	public int getInt(String question) {
		// To be implemented
		showMessage(question);
		Scanner scanner = new Scanner(System.in);
		return Integer.parseInt(scanner.next());
	}

	public boolean getBoolean(String question) {
		// To be implemented
		showMessage(question);
		Scanner scanner = new Scanner(System.in);
		return scanner.nextBoolean();

	}
	public void handleClientInput(String input){




	}

}
