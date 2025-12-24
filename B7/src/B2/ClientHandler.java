package B2;

import java.net.*;
import java.io.*;

class ClientHandler extends Thread {

    Socket socket;                 // Socket kết nối với client
    DataInputStream in;            // Nhận dữ liệu từ client
    DataOutputStream out;          // Gửi dữ liệu tới client

    public ClientHandler(Socket socket) {
        this.socket = socket;      // Gán socket cho client
    }

    // Hàm gửi file tới client
    void sendFile(String fileName, byte[] data) {
        try {
            out.writeUTF(fileName);      // Gửi tên file
            out.writeInt(data.length);   // Gửi kích thước file
            out.write(data);             // Gửi dữ liệu file
            out.flush();                 // Đẩy dữ liệu đi ngay
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        try {
            // Tạo luồng nhập/xuất
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());

            while (true) {
                // Nhận tên file từ client
                String fileName = in.readUTF();

                // Nhận kích thước file
                int size = in.readInt();

                // Tạo mảng byte để chứa dữ liệu file
                byte[] data = new byte[size];

                // Đọc đầy đủ dữ liệu file
                in.readFully(data);

                System.out.println("Server nhan file: " + fileName);

                // Gửi file cho các client khác
                FileServer.broadcastFile(fileName, data, this);
            }
        } catch (IOException e) {
            System.out.println("Mot client da ngat ket noi");
        }
    }
}

