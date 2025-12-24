package B2;

import java.net.*;      // Thư viện mạng (ServerSocket, Socket)
import java.util.*;     // List, ArrayList
import java.io.*;       // Input/Output

public class FileServer {

    // Danh sách các client đang kết nối
    static List<ClientHandler> clients = new ArrayList<>();

    public static void main(String[] args) {
        int port = 5000; // Cổng server lắng nghe
        System.out.println("File Server dang chay...");

        try {
            // Tạo ServerSocket để chờ client kết nối
            ServerSocket serverSocket = new ServerSocket(port);

            while (true) {
                // Chấp nhận một client kết nối
                Socket socket = serverSocket.accept();

                // Tạo thread xử lý client
                ClientHandler client = new ClientHandler(socket);

                // Lưu client vào danh sách
                clients.add(client);

                // Chạy thread
                client.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Hàm broadcast: gửi file cho tất cả client (trừ người gửi)
    static void broadcastFile(String fileName, byte[] data, ClientHandler sender) {
        for (ClientHandler c : clients) {
            // Không gửi lại cho client đã gửi file
            if (c != sender) {
                c.sendFile(fileName, data);
            }
        }
    }
}

