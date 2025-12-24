package B1;
import java.io.*;
import java.net.*;
import java.util.*; 

public class ChatServer {
    static List<ClientHandler> clients = new ArrayList<>();

    public static void main(String[] args) {
        int port = 1234;
        System.out.println("Server dang chay...");

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler client = new ClientHandler(socket);
                clients.add(client);
                client.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Gửi tin nhắn cho tất cả client (trừ người gửi)
    static void broadcast(String message, ClientHandler sender) {
        for (ClientHandler c : clients) {
            if (c != sender) {
                c.sendMessage(message);
            }
        }
    }
}