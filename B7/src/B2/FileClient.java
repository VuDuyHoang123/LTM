package B2;

import java.net.*;
import java.io.*;

public class FileClient {

    public static void main(String[] args) {
        String host = "localhost"; // Địa chỉ server
        int port = 5000;           // Cổng server

        try {
            // Kết nối tới server
            Socket socket = new Socket(host, port);
            System.out.println("Da ket noi toi server");

            // Tạo luồng nhập/xuất
            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            // Thread nhận file từ server
            new Thread(() -> {
                try {
                    while (true) {
                        // Nhận tên file
                        String fileName = in.readUTF();

                        // Nhận kích thước file
                        int size = in.readInt();

                        // Tạo mảng byte để nhận dữ liệu
                        byte[] data = new byte[size];

                        // Đọc đầy đủ dữ liệu
                        in.readFully(data);

                        // Lưu file xuống máy
                        FileOutputStream fos =
                                new FileOutputStream("recv_" + fileName);
                        fos.write(data);
                        fos.close();

                        System.out.println("Da nhan file: " + fileName);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }).start();

            // Nhập đường dẫn file cần gửi
            BufferedReader keyboard =
                    new BufferedReader(new InputStreamReader(System.in));
            System.out.print("Nhap duong dan file can gui: ");
            String path = keyboard.readLine();

            // Đọc file từ máy
            File file = new File(path);
            FileInputStream fis = new FileInputStream(file);

            // Đọc toàn bộ file vào mảng byte
            byte[] data = fis.readAllBytes();
            fis.close();

            // Gửi file lên server
            out.writeUTF(file.getName());  // Gửi tên file
            out.writeInt(data.length);     // Gửi kích thước
            out.write(data);               // Gửi dữ liệu
            out.flush();

            System.out.println("Da gui file thanh cong!");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

