
package B3;
import java.io.*;
import java.net.*;
import java.util.*;

public class VideoServer {
// Danh sách client an toàn cho đa luồng
    static List<ClientHandler> clients = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) {
        int port = 5000;
        System.out.println("Video Server dang chay...");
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

    // Gửi dữ liệu (Header hoặc Chunk) cho tất cả client khác
    public static void broadcast(byte[] data, int length, ClientHandler sender) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != sender) {
                    client.sendData(data, length);
                }
            }
        }
    }
}
