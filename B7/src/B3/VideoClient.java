package B3;
import java.io.*;
import java.net.*;
public class VideoClient {
    
public static void main(String[] args) {
        String host = "localhost";
        int port = 5000;

        try {
            Socket socket = new Socket(host, port);
            System.out.println("Da ket noi toi Server.");

            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            // --- LUỒNG NHẬN VIDEO (Download) ---
            new Thread(() -> {
                try {
                    while (true) {
                        // 1. Nhận tên file
                        String fileName = in.readUTF();
                        // 2. Nhận kích thước file
                        long fileSize = in.readLong();
                        
                        System.out.println("\nDang nhan video: " + fileName + "...");

                        // Tạo file để lưu
                        File file = new File("received_" + fileName);
                        FileOutputStream fos = new FileOutputStream(file);

                        // 3. Vòng lặp nhận từng miếng (Buffer)
                        byte[] buffer = new byte[4096];
                        long totalRead = 0;
                        int count;

                        // Chỉ đọc đủ kích thước file là dừng vòng lặp này
                        while (totalRead < fileSize) {
                            // Tính toán để không đọc lố sang file tiếp theo (nếu có)
                            int remaining = (int) (fileSize - totalRead);
                            int readSize = (remaining < buffer.length) ? remaining : buffer.length;
                            
                            count = in.read(buffer, 0, readSize);
                            if (count < 0) break; // EOF

                            fos.write(buffer, 0, count);
                            totalRead += count;
                        }
                        
                        fos.close();
                        System.out.println("Da tai xong: " + file.getAbsolutePath());
                        System.out.print("Nhap duong dan video can gui: "); // Nhắc lại
                    }
                } catch (IOException e) {
                    System.out.println("Mat ket noi voi server.");
                }
            }).start();

            // --- LUỒNG GỬI VIDEO (Upload) ---
            BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in));
            
            while(true) {
                System.out.print("Nhap duong dan video can gui: ");
                // Fix lỗi dấu ngoặc kép " "
                String path = keyboard.readLine().replace("\"", "");

                File file = new File(path);
                if (!file.exists()) {
                    System.out.println("File khong ton tai!");
                    continue;
                }

                // Gửi thông tin Header
                out.writeUTF(file.getName());
                out.writeLong(file.length()); // Dùng long cho file lớn

                // Gửi nội dung file (Chia nhỏ)
                FileInputStream fis = new FileInputStream(file);
                byte[] buffer = new byte[4096]; // 4KB mỗi lần gửi
                int count;
                
                System.out.println("Dang gui video...");
                while ((count = fis.read(buffer)) > 0) {
                    out.write(buffer, 0, count);
                }
                out.flush();
                fis.close();
                
                System.out.println("Gui video thanh cong!");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
