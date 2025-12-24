import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.ArrayList;

public class ClientGUI extends JFrame {
    private static final String SERVER_IP = "localhost";
    private static final int SERVER_PORT = 9999;
    private static final int PIECE_SIZE = 32 * 1024;
    
    // ĐƯỜNG DẪN CỐ ĐỊNH CỦA CLIENT (Đã sửa theo yêu cầu)
    private static final String CLIENT_FOLDER = "C:\\Users\\Hoang\\OneDrive\\Desktop\\LTM\\Bai5\\client_folder\\";

    private JTextField txtFilePath;
    private JButton btnBrowseFile, btnSendFile, btnUpload, btnDownload;
    private JList<String> listLocal, listServer;
    private DefaultListModel<String> modelLocal, modelServer;
    private File selectedFileToUpload;

    public ClientGUI() {
        // Tạo thư mục nếu chưa có
        new File(CLIENT_FOLDER).mkdirs();

        setTitle("Client - File Transfer (Bai 5)");
        setSize(800, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- HEADER ---
        JPanel panelTop = new JPanel(new BorderLayout(5, 5));
        panelTop.setBorder(new EmptyBorder(10, 10, 0, 10));

        txtFilePath = new JTextField();
        txtFilePath.setEditable(false);
        txtFilePath.setPreferredSize(new Dimension(500, 60));
        panelTop.add(txtFilePath, BorderLayout.CENTER);

        JPanel panelTopRight = new JPanel(new GridLayout(2, 1, 0, 5));
        btnBrowseFile = new JButton("File");
        btnSendFile = new JButton("Send");
        panelTopRight.add(btnBrowseFile);
        panelTopRight.add(btnSendFile);
        panelTop.add(panelTopRight, BorderLayout.EAST);
        add(panelTop, BorderLayout.NORTH);

        // --- BODY ---
        JPanel panelBody = new JPanel(new GridBagLayout());
        panelBody.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();

        // Cột Trái: Local
        modelLocal = new DefaultListModel<>();
        listLocal = new JList<>(modelLocal);
        listLocal.setBorder(BorderFactory.createTitledBorder("Local (Client)"));
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.45; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH;
        panelBody.add(new JScrollPane(listLocal), gbc);

        // Cột Giữa: Nút
        JPanel panelButtons = new JPanel(new GridLayout(2, 1, 0, 20));
        btnUpload = new JButton("Upload");
        btnDownload = new JButton("Download");
        btnUpload.setPreferredSize(new Dimension(100, 40));
        btnDownload.setPreferredSize(new Dimension(100, 40));
        
        JPanel containerBtn = new JPanel(new GridBagLayout());
        panelButtons.add(btnUpload);
        panelButtons.add(btnDownload);
        containerBtn.add(panelButtons);
        
        gbc.gridx = 1; gbc.weightx = 0.1; gbc.fill = GridBagConstraints.NONE;
        panelBody.add(containerBtn, gbc);

        // Cột Phải: Server
        modelServer = new DefaultListModel<>();
        listServer = new JList<>(modelServer);
        listServer.setBorder(BorderFactory.createTitledBorder("Server Data"));
        gbc.gridx = 2; gbc.weightx = 0.45; gbc.fill = GridBagConstraints.BOTH;
        panelBody.add(new JScrollPane(listServer), gbc);

        add(panelBody, BorderLayout.CENTER);

        // Load dữ liệu
        refreshLocalList();
        requestServerList();

        // --- SỰ KIỆN ---
        
        // 1. Nút File: Chọn file bất kỳ
        btnBrowseFile.addActionListener(e -> {
            JFileChooser fc = new JFileChooser(CLIENT_FOLDER); // Mở ngay tại folder client cho tiện
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                selectedFileToUpload = fc.getSelectedFile();
                txtFilePath.setText(selectedFileToUpload.getAbsolutePath());
            }
        });

        // 2. Nút Send: Gửi file vừa chọn ở ô File
        btnSendFile.addActionListener(e -> {
            if (selectedFileToUpload != null && selectedFileToUpload.exists()) {
                new Thread(() -> uploadFileLogic(selectedFileToUpload)).start();
            } else {
                JOptionPane.showMessageDialog(this, "Chưa chọn file hợp lệ!");
            }
        });

        // 3. Nút Upload: Gửi file trong danh sách Local
        btnUpload.addActionListener(e -> {
            String name = listLocal.getSelectedValue();
            if (name != null) {
                File f = new File(CLIENT_FOLDER + name);
                new Thread(() -> uploadFileLogic(f)).start();
            } else {
                JOptionPane.showMessageDialog(this, "Chọn file bên Local để upload!");
            }
        });

        // 4. Nút Download: Tải file từ Server
        btnDownload.addActionListener(e -> {
            String name = listServer.getSelectedValue();
            if (name != null) {
                new Thread(() -> downloadFileLogic(name)).start();
            } else {
                JOptionPane.showMessageDialog(this, "Chọn file bên Server để download!");
            }
        });
    }

    // --- LOGIC ---

    private void uploadFileLogic(File file) {
        try {
            DatagramSocket socket = new DatagramSocket();
            InetAddress ip = InetAddress.getByName(SERVER_IP);
            
            long fileSize = file.length();
            int pieces = (int)(fileSize / PIECE_SIZE);
            int lastByte = (int)(fileSize % PIECE_SIZE);
            if (lastByte > 0) pieces++; else lastByte = PIECE_SIZE;

            FileInfo info = new FileInfo(file.getName(), fileSize, pieces, lastByte);
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(info);
            byte[] data = baos.toByteArray();
            socket.send(new DatagramPacket(data, data.length, ip, SERVER_PORT));

            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[PIECE_SIZE];
            while (fis.read(buffer) != -1) {
                socket.send(new DatagramPacket(buffer, buffer.length, ip, SERVER_PORT));
                Thread.sleep(2);
            }
            fis.close();
            socket.close();

            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this, "Upload xong: " + file.getName());
                requestServerList();
            });
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void downloadFileLogic(String filename) {
        try {
            DatagramSocket socket = new DatagramSocket();
            InetAddress ip = InetAddress.getByName(SERVER_IP);

            String cmd = "DOWNLOAD:" + filename;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(cmd);
            byte[] data = baos.toByteArray();
            socket.send(new DatagramPacket(data, data.length, ip, SERVER_PORT));

            byte[] buf = new byte[64 * 1024];
            DatagramPacket pkg = new DatagramPacket(buf, buf.length);
            socket.receive(pkg);
            ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(pkg.getData()));
            FileInfo info = (FileInfo) ois.readObject();

            File f = new File(CLIENT_FOLDER + info.getFilename());
            FileOutputStream fos = new FileOutputStream(f);
            for (int i = 0; i < info.getPiecesOfFile(); i++) {
                byte[] bData = new byte[PIECE_SIZE + 100];
                DatagramPacket pData = new DatagramPacket(bData, bData.length);
                socket.receive(pData);
                int size = (i == info.getPiecesOfFile() - 1) ? info.getLastByteLength() : PIECE_SIZE;
                fos.write(pData.getData(), 0, size);
            }
            fos.close();
            socket.close();

            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this, "Download xong!");
                refreshLocalList();
            });
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void refreshLocalList() {
        modelLocal.clear();
        File folder = new File(CLIENT_FOLDER);
        File[] files = folder.listFiles();
        if (files != null) for (File f : files) if (f.isFile()) modelLocal.addElement(f.getName());
    }

    private void requestServerList() {
        new Thread(() -> {
            try {
                DatagramSocket socket = new DatagramSocket();
                InetAddress ip = InetAddress.getByName(SERVER_IP);
                
                String cmd = "LIST";
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ObjectOutputStream oos = new ObjectOutputStream(baos);
                oos.writeObject(cmd);
                byte[] data = baos.toByteArray();
                socket.send(new DatagramPacket(data, data.length, ip, SERVER_PORT));

                byte[] buf = new byte[64*1024];
                DatagramPacket pkg = new DatagramPacket(buf, buf.length);
                socket.receive(pkg);
                
                ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(pkg.getData()));
                ArrayList<String> list = (ArrayList<String>) ois.readObject();

                SwingUtilities.invokeLater(() -> {
                    modelServer.clear();
                    for(String s : list) modelServer.addElement(s);
                });
                socket.close();
            } catch (Exception ex) { ex.printStackTrace(); }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientGUI().setVisible(true));
    }
}