import java.io.*;
import java.net.*;
import java.util.Scanner;

public class client {
    public static void main(String[] args) {

        String serverIP = "127.0.0.1";   // Server chạy trên máy local
        int port = 8888;

        Scanner sc = new Scanner(System.in);
        System.out.print("Nhập đường dẫn file muốn gửi: ");
        String filePath = sc.nextLine();

        try {
            File file = new File(filePath);

            if (!file.exists()) {
                System.out.println("File không tồn tại!");
                return;
            }

            Socket socket = new Socket(serverIP, port);
            System.out.println("Đã kết nối server!");

            FileInputStream fis = new FileInputStream(file);
            OutputStream out = socket.getOutputStream();

            byte[] buffer = new byte[4096];
            int bytesRead;

            while ((bytesRead = fis.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }

            fis.close();
            socket.close();

            System.out.println("Đã gửi file thành công!");

        } catch (Exception e) {
            System.out.println("Lỗi client: " + e.getMessage());
        }
    }
}

