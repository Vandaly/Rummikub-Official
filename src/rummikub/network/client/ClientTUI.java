package rummikub.network.client;

import java.io.PrintWriter;

public class ClientTUI{
    private PrintWriter console;
    public ClientTUI(){
        console = new PrintWriter(System.out,true);
    }
    public void showMessage(String message){
        console.println(message);
    }

}
