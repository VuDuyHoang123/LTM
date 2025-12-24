package B1;

import java.io.*;
import java.net.*;

public class ChatClient {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 1234;

        try {
            Socket socket = new Socket(host, port);
            System.out.println("Da ket noi toi server!");

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            BufferedReader keyboard =
                    new BufferedReader(new InputStreamReader(System.in));

            // Nhận yêu cầu nhập tên
            System.out.println(in.readLine());
            String name = keyboard.readLine();
            out.println(name);

            // Thread nhận tin nhắn
            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }).start();

            // Gửi tin nhắn
          System.out.println("Moi ban nhap tin nhan (go 'exit' de thoat):");

            String text;
            while ((text = keyboard.readLine()) != null) {
                if (text.equalsIgnoreCase("exit")) {
                    break;
                }
                out.println(text);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

