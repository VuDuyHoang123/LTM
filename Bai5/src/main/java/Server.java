import java.io.*;
import java.net.*;
import java.util.ArrayList;

public class Server {
    private static final int PORT = 9999;
    private static final int PIECE_SIZE = 32 * 1024;
    
    // ĐƯỜNG DẪN CỐ ĐỊNH (Đã sửa theo yêu cầu của bạn)
    // Lưu ý: Dùng dấu \\ để ngăn cách thư mục trong Java
    private static final String SERVER_DIR = "C:\\Users\\Hoang\\OneDrive\\Desktop\\LTM\\Bai5\\server_folder\\";

    public static void main(String[] args) {
        // Tạo thư mục nếu chưa có
        new File(SERVER_DIR).mkdirs();
        
        System.out.println("Server đang chạy...");
        System.out.println("Lưu trữ tại: " + SERVER_DIR);

        try (DatagramSocket serverSocket = new DatagramSocket(PORT)) {
            byte[] receiveData = new byte[64 * 1024];

            while (true) {
                DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
                serverSocket.receive(receivePacket);

                InetAddress clientIP = receivePacket.getAddress();
                int clientPort = receivePacket.getPort();

                ByteArrayInputStream bais = new ByteArrayInputStream(receivePacket.getData());
                ObjectInputStream ois = new ObjectInputStream(bais);
                Object receivedObj = ois.readObject();

                if (receivedObj instanceof String) {
                    String command = (String) receivedObj;
                    System.out.println("Nhận lệnh: " + command);

                    if (command.equals("LIST")) {
                        handleListRequest(serverSocket, clientIP, clientPort);
                    } else if (command.startsWith("DOWNLOAD:")) {
                        String filename = command.split(":")[1];
                        handleDownloadRequest(serverSocket, clientIP, clientPort, filename);
                    }
                } else if (receivedObj instanceof FileInfo) {
                    FileInfo fileInfo = (FileInfo) receivedObj;
                    handleUploadReceive(serverSocket, fileInfo);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Xử lý gửi danh sách file
    private static void handleListRequest(DatagramSocket socket, InetAddress ip, int port) throws IOException {
        File folder = new File(SERVER_DIR);
        File[] files = folder.listFiles();
        ArrayList<String> fileNames = new ArrayList<>();
        
        if (files != null) {
            for (File f : files) if (f.isFile()) fileNames.add(f.getName());
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(fileNames);
        byte[] data = baos.toByteArray();
        
        socket.send(new DatagramPacket(data, data.length, ip, port));
        System.out.println("Đã gửi danh sách file về Client.");
    }

    // Xử lý Client tải file về
    private static void handleDownloadRequest(DatagramSocket socket, InetAddress ip, int port, String filename) {
        File file = new File(SERVER_DIR + filename);
        if (!file.exists()) return;

        try {
            long fileSize = file.length();
            int piecesOfFile = (int) (fileSize / PIECE_SIZE);
            int lastByteLength = (int) (fileSize % PIECE_SIZE);
            if (lastByteLength > 0) piecesOfFile++;
            else lastByteLength = PIECE_SIZE;

            FileInfo fileInfo = new FileInfo(filename, fileSize, piecesOfFile, lastByteLength);
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(fileInfo);
            byte[] infoData = baos.toByteArray();
            socket.send(new DatagramPacket(infoData, infoData.length, ip, port));

            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[PIECE_SIZE];
            while (fis.read(buffer) != -1) {
                socket.send(new DatagramPacket(buffer, buffer.length, ip, port));
                Thread.sleep(2);
            }
            fis.close();
            System.out.println("Đã gửi file: " + filename);
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Xử lý nhận file từ Client upload lên
    private static void handleUploadReceive(DatagramSocket socket, FileInfo fileInfo) throws IOException {
        File file = new File(SERVER_DIR + fileInfo.getFilename());
        FileOutputStream fos = new FileOutputStream(file);
        
        System.out.println("Đang nhận file: " + fileInfo.getFilename());
        
        for (int i = 0; i < fileInfo.getPiecesOfFile(); i++) {
            int size = (i == fileInfo.getPiecesOfFile() - 1) ? fileInfo.getLastByteLength() : PIECE_SIZE;
            byte[] buffer = new byte[PIECE_SIZE + 100];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);
            fos.write(packet.getData(), 0, size);
        }
        fos.close();
        System.out.println("Nhận file hoàn tất.");
    }
}