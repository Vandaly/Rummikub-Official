package rummikub.network.server;

import rummikub.game.model.*;
import rummikub.network.Protocol;

import java.io.*;
import java.net.Socket;

/**
 * Handles communication between the server and a connected client.
 * This class manages input and output streams, processes client commands,
 * and maintains the player's information.
 */
public class ClientHandler implements Runnable{
    private BufferedReader in;
    private BufferedWriter out;
    private Socket socket;
    private Server server;
    private String clientName;
    private HumanPlayer player;

    /**
     * Constructs a ClientHandler instance to manage communication with a specific client.
     *
     * @param socket     The socket connected to the client.
     * @param server     The server managing the game.
     * @param clientName The name of the connected client.
     */
    public ClientHandler(Socket socket, Server server,String clientName) {
        try {
            this.socket = socket;
            this.server = server;
            this.clientName = clientName;
            in = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
            out = new BufferedWriter(new OutputStreamWriter(this.socket.getOutputStream()));
        } catch (IOException e) {
            System.out.println("Error connecting with: "+clientName);
            shutDown();
        }
    }


    /**
     * Gets the player associated with this client.
     *
     * @return The HumanPlayer instance representing this client.
     */
    public Player getPlayer() {
        return this.player;
    }
    public void setPlayer(HumanPlayer humanPlayer){this.player = humanPlayer;}

    /**
     * Listens for incoming messages from the client and processes them.
     * The method continuously reads input from the client and delegates
     * the handling of commands accordingly.
     */
    @Override
    public void run() {
        String message;
        try {
            while ((message = in.readLine()) != null) {
                System.out.println("Received from " + clientName + ": " + message);
                handleCommand(message);
//                out.newLine();
//                out.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error communicating with " + clientName+" error: "+e.getMessage());
        } finally {
            shutDown();
        }
    }

    /**
     * Handles a command received from the client.
     * Parses the message and delegates the command to the appropriate server method.
     *
     * @param message The message received from the client.
     */
    private void handleCommand(String message){
        String[] parts = message.split(Protocol.COMMAND_SEPARATOR);
        if (!message.contains(Protocol.COMMAND_SEPARATOR) && parts.length>2) {
            server.doInvalid(Protocol.INVALID_UNKNOWN_COMMAND,this);
            return;
        }
        String action = parts[0];
        System.out.println("handleing commmammmmand");
        switch(action){
            case "READY"-> {
                System.out.println("Handling READY command from: " + clientName);
                server.handleReady();
            }
            case "MOVES"-> {
                System.out.println("Handling MOVES command form: "+clientName);
                server.handleMoves(parts[1],this);
            }
            case "DISCONNECT"-> {
                server.doDisconnected(clientName);
                this.shutDown();
            }
            case "PLAYAGAIN" -> {
                if (parts.length < 2 || (!parts[1].equalsIgnoreCase("YES") && !parts[1].equalsIgnoreCase("NO"))) {
                    server.doInvalid(Protocol.INVALID_UNKNOWN_COMMAND, this);
                } else {
                    server.handlePlayAgain( parts[1]);
                }
            }



        }
    }

    /**
     * Sends a response message to the client.
     *
     * @param message The message to be sent to the client.
     */
    public void sendResponse(String message){
        try {
            out.write(message);
            out.newLine();
            out.flush();
        } catch (IOException e){
            System.out.println("Error sending response to " + clientName + ": " + e.getMessage());
            shutDown();
        }
    }

    /**
     * Closes all connections and removes the client from the server.
     * This method ensures that input and output streams, as well as the socket,
     * are properly closed to prevent resource leaks.
     */
    public void shutDown(){
        try{
            if(in != null) in.close();
            if(out != null) out.close();
            if(socket != null) socket.close();
        } catch (IOException e){
            e.printStackTrace();
        }
        server.removeClient(this);
        System.out.println(clientName+" disconnected");
    }

    /**
     * Retrieves the name of the client.
     *
     * @return The name of the client.
     */
    public String getClientName() {
        return clientName;
    }

}
