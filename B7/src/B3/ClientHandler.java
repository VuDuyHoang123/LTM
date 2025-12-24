package B3;
import java.io.*;
import java.net.*;
public class ClientHandler extends Thread {
    
    Socket socket;
    DataInputStream in;
    DataOutputStream out;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    // Hàm hỗ trợ gửi dữ liệu thô (cho việc broadcast)
    public void sendData(byte[] data, int length) {
        try {
            out.write(data, 0, length);
            out.flush();
        } catch (IOException e) {
            // Client ngắt kết nối thì bỏ qua
        }
    }

    @Override
    public void run() {
        try {
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());

            while (true) {
                // 1. Đọc cờ hiệu lệnh (Ví dụ: 1 là bắt đầu gửi file)
                // Để đơn giản bài tập này, ta mặc định cứ có dữ liệu là file mới
                
                // Đọc tên file
                String fileName = in.readUTF();
                // Đọc kích thước file (Dùng long vì video rất lớn)
                long fileSize = in.readLong();

                System.out.println("Server nhan video: " + fileName + " (" + fileSize + " bytes)");

                // Gửi thông tin Header cho các client khác trước
                // Gửi tên file
                ByteArrayOutputStream headerBuffer = new ByteArrayOutputStream();
                DataOutputStream headerOut = new DataOutputStream(headerBuffer);
                headerOut.writeUTF(fileName);
                headerOut.writeLong(fileSize);
                
                // Broadcast header
                byte[] headerBytes = headerBuffer.toByteArray();
                VideoServer.broadcast(headerBytes, headerBytes.length, this);

                // 2. Bắt đầu chuyển tiếp nội dung file (Streaming)
                byte[] buffer = new byte[4096]; // Bộ đệm 4KB
                long totalRead = 0;
                int count;

                while (totalRead < fileSize && (count = in.read(buffer)) > 0) {
                    // Đọc được bao nhiêu, gửi đi bấy nhiêu ngay lập tức
                    VideoServer.broadcast(buffer, count, this);
                    totalRead += count;
                }
                
                System.out.println("Da chuyen tiep xong video: " + fileName);
            }
        } catch (IOException e) {
            System.out.println("Client da ngat ket noi.");
            VideoServer.clients.remove(this);
        }
    }
}
