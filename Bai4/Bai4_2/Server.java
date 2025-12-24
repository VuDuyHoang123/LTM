package Bai4_2;
import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) {
        int controlPort = 2121;
        int dataPort = 2024;

        try {
            ServerSocket controlSocket = new ServerSocket(controlPort);
            System.out.println("Server control running on port " + controlPort);

            while (true) {
                Socket control = controlSocket.accept();
                System.out.println("Client connected.");

                BufferedReader br = new BufferedReader(new InputStreamReader(control.getInputStream()));
                PrintWriter pw = new PrintWriter(control.getOutputStream(), true);

                String command = br.readLine();
                System.out.println("Received: " + command);

                if (command.startsWith("DOWNLOAD")) {
                    String filename = command.split(" ")[1];

                    // Gửi tín hiệu cho client mở data socket
                    pw.println("READY");

                    // Mở data connection
                    ServerSocket dataSocket = new ServerSocket(dataPort);
                    Socket data = dataSocket.accept();
                    System.out.println("Data connection established.");

                    FileInputStream fis = new FileInputStream("C:\\Users\\Hoang\\OneDrive\\Desktop\\LTM\\Bai4\\Bai4_2\\ServerData\\" + filename);
                    OutputStream os = data.getOutputStream();

                    byte[] buffer = new byte[4096];
                    int bytesRead;

                    while ((bytesRead = fis.read(buffer)) != -1) {
                        os.write(buffer, 0, bytesRead);
                    }

                    fis.close();
                    os.close();
                    data.close();
                    dataSocket.close();
                    System.out.println("File sent!");
                }

                control.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
