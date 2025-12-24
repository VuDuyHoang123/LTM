package B4;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.net.Socket;
public class Client {
    
public static void main(String[] args) {
        try {
            // Tạo giao diện để xem video
            JFrame frame = new JFrame("Client - Video Stream");
            JLabel label = new JLabel();
            frame.add(label);
            frame.setSize(800, 600);
            frame.setVisible(true);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // 1. Kết nối tới Server (Thay "localhost" bằng IP máy Server nếu chạy khác máy)
            Socket socket = new Socket("localhost", 9999);
            DataInputStream dis = new DataInputStream(socket.getInputStream());

            while (true) {
                // 2. Đọc kích thước ảnh
                int len = dis.readInt();
                
                // 3. Đọc dữ liệu ảnh dựa trên kích thước
                byte[] imageBytes = new byte[len];
                dis.readFully(imageBytes);

                // 4. Chuyển byte thành ảnh và hiển thị
                ByteArrayInputStream bais = new ByteArrayInputStream(imageBytes);
                BufferedImage image = ImageIO.read(bais);
                
                // Cập nhật lên giao diện
                label.setIcon(new ImageIcon(image));
                frame.repaint(); // Vẽ lại khung hình
            }
        } catch (Exception e) {
            System.out.println("Mat ket noi hoac Server da tat.");
        }
    }
}
