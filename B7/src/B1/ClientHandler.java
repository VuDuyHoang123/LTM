package B1;
import java.io.*;
import java.net.*;
public class ClientHandler extends Thread {
    
    Socket socket;
    BufferedReader in;
    PrintWriter out;
    String name;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    public void sendMessage(String msg) {
        out.println(msg);
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // Nhận tên user
            out.println("Nhap ten cua ban:");
            name = in.readLine();
            
            System.out.println(name + " da tham gia!");

            ChatServer.broadcast(name + " da vao phong!", this);

            String msg;
            while ((msg = in.readLine()) != null) {
                System.out.println(name + ": " + msg);
                ChatServer.broadcast(name + ": " + msg, this);
            }
        } catch (IOException e) {
            System.out.println(name + " da roi khoi!");
        }
    }
}
