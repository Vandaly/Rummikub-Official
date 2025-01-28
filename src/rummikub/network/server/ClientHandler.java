package rummikub.network.server;

import rummikub.game.model.*;
import rummikub.network.Protocol;

import javax.smartcardio.Card;
import java.io.*;
import java.net.Socket;
import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


public class ClientHandler implements Runnable{
    private BufferedReader in;
    private BufferedWriter out;
    private Socket socket;
    private Server server;
    private String clientName;
    private HumanPlayer player;

    public ClientHandler(Socket socket, Server server,String clientName) {
        try {
            this.socket = socket;
            this.server = server;
            this.clientName = clientName;
            this.player=new HumanPlayer(clientName);
            in = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
            out = new BufferedWriter(new OutputStreamWriter(this.socket.getOutputStream()));
        } catch (IOException e) {
            System.out.println("Error connecting with: "+clientName);
            shutDown();
        }
    }
    public Player getPlayer() {
        return this.player;
    }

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
    private void handleCommand(String message){
        String[] parts = message.split(Protocol.COMMAND_SEPARATOR);
        String action = parts[0];
        System.out.println("handleing commmammmmand");

        switch(action){
            case "READY":
                System.out.println("Handling READY command from: " + clientName);
                server.handleReady();

                if (server.isGameStarted()) {
                    System.out.println("Game has started. Sending hands to all players...");

                    for (ClientHandler clientHandler : server.getClients()) {
                        Player player = clientHandler.getPlayer();
                        StringBuilder handDataBuilder = new StringBuilder();
                        handDataBuilder.append("[");
                        for (Tile tile : player.getHand().getTiles()) {
                            if (handDataBuilder.length() > 1) {
                                handDataBuilder.append(",");
                            }

                            String normalizedTile = tile.toString().toUpperCase();
                            handDataBuilder.append(normalizedTile);
                        }
                        handDataBuilder.append("]");

                        String handData = handDataBuilder.toString();

                        clientHandler.sendResponse(Protocol.SERVER_HAND + Protocol.COMMAND_SEPARATOR + handData);
                        System.out.println("Hand sent to client: " + clientHandler.getClientName());
                    }
                }
                break;
            case "DISCONNECT":
                this.shutDown();
                break;
            case "MOVES":
                if (parts[1].equals("[]")) {
                    Player currentPlayer = this.player;
//                    if (!server.getGameManager().isPlayerTurn(this.player)) {
//                        sendResponse(Protocol.SERVER_INVALID + Protocol.COMMAND_SEPARATOR + Protocol.INVALID_ILLEGAL_ACTION);
//                        return;
//                    }
                    server.getGameManager().getPlayerController().drawTile(currentPlayer,server.getGameManager().getGame().getDeck());
                    sendResponse(Protocol.SERVER_HAND + Protocol.COMMAND_SEPARATOR + this.player.getHand().toString());
                    server.getGameManager().moveToNextPlayer();
                    //server.getGameManager().moveToNextPlayer();

                } else {
                    break;
                }
                break;
        }
    }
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
    public String getClientName() {
        return clientName;
    }




}
