package rummikub.network.server;

import java.io.*;
import java.net.Socket;
import java.util.List;



public class ClientHandler implements Runnable{
    private BufferedReader in;
    private BufferedWriter out;
    private Socket socket;
    private Server server;
    private String clientName;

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

    @Override
    public void run() {
        server.doWelcome(clientName);
        String message;
        try {
            message = in.readLine();
            while ((message != null)) {
                System.out.println("Received from " + clientName + ": " + message);
                handleCommand(message);
                out.newLine();
                out.flush();
                message = in.readLine();
            }
        } catch (IOException e) {
            System.out.println("Error communicating with " + clientName+" error: "+e.getMessage());
        } finally {
            shutDown();
        }
    }
    private void handleCommand(String message){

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
