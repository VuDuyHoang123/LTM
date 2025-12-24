package B4;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
public class StreamServer {
public static void main(String[] args) {
        try {
            // 1. Mở cổng 9999
            ServerSocket serverSocket = new ServerSocket(9999);
            System.out.println("Server dang chay... Cho ket noi...");

            // 2. Chấp nhận kết nối
            Socket socket = serverSocket.accept();
            System.out.println("Client da ket noi!");

            // Luồng gửi dữ liệu
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            // Robot dùng để chụp màn hình
            Robot robot = new Robot();
            // Lấy kích thước màn hình
            Rectangle screenRect = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());

            while (true) {
                // 3. Chụp màn hình
                BufferedImage image = robot.createScreenCapture(screenRect);

                // 4. Nén ảnh thành dạng JPG để gửi cho nhẹ
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(image, "jpg", baos);
                byte[] imageBytes = baos.toByteArray();

                // 5. Gửi kích thước ảnh trước (để Client biết ảnh to bao nhiêu)
                dos.writeInt(imageBytes.length);
                
                // 6. Gửi dữ liệu ảnh
                dos.write(imageBytes);
                dos.flush();

                // Nghỉ 1 chút để giảm tải CPU (khoảng 24 hình/giây)
                Thread.sleep(40); 
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
