import java.io.*;
import java.net.*;

public class server {
    public static void main(String[] args) {
        int port = 8888;

        // File lưu tại server
        String savePath = "C:\\Users\\Hoang\\OneDrive\\Desktop\\LTM\\Bai4\\Bai4_1\\Server\\received_file.txt";

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server đang chờ client kết nối...");

            Socket socket = serverSocket.accept();
            System.out.println("Client đã kết nối!");

            // Nhận dữ liệu từ client
            InputStream in = socket.getInputStream();
            FileOutputStream fos = new FileOutputStream(savePath);

            byte[] buffer = new byte[4096];
            int bytesRead;

            while ((bytesRead = in.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }

            fos.close();
            socket.close();

            System.out.println("Đã nhận file và lưu tại: " + savePath);

        } catch (Exception e) {
            System.out.println("Lỗi server: " + e.getMessage());
        }
    }
}
