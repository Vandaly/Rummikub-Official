package rummikub.client;

public class Client implements Runnable {
    public static void main(String[] args) {
        Client client = new Client();
        new Thread(client).start();
    }

    @Override
    public void run() {

    }
}
