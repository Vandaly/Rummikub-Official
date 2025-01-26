package rummikub.network.server;

import rummikub.game.model.Board;
import rummikub.game.model.HumanPlayer;
import rummikub.game.model.Player;
import rummikub.game.model.Set;
import rummikub.network.Protocol;

import java.io.*;
import java.net.Socket;
import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.List;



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
                break;
            case "DISCONNECT":
                this.shutDown();
                break;
            case "MOVES":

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
