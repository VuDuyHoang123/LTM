package Bai4_2;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {

        String saveFile = "C:\\Users\\Hoang\\OneDrive\\Desktop\\LTM\\Bai4\\Bai4_2\\ClientSave\\test.jpg";
        int controlPort = 2121;
        int dataPort = 2024;

        Scanner sc = new Scanner(System.in);
        System.out.print("Nhập tên file cần tải: ");
        String fileName = sc.nextLine();

        try {
            // Control connection
            Socket control = new Socket("localhost", controlPort);
            PrintWriter pw = new PrintWriter(control.getOutputStream(), true);
            BufferedReader br = new BufferedReader(new InputStreamReader(control.getInputStream()));

            pw.println("DOWNLOAD " + fileName);

            String response = br.readLine();
            if (response.equals("READY")) {
                // Data connection
                Socket data = new Socket("localhost", dataPort);

                InputStream is = data.getInputStream();
                FileOutputStream fos = new FileOutputStream(saveFile);

                byte[] buffer = new byte[4096];
                int bytesRead;

                while ((bytesRead = is.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }

                fos.close();
                is.close();
                data.close();

                System.out.println("Tải file thành công!");
            }

            control.close();
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }
}

