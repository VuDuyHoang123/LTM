import java.io.Serializable;

public class FileInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String destinationDirectory;
    private String sourceDirectory;
    private String filename;
    private long fileSize;
    private int piecesOfFile;
    private int lastByteLength;
    private String status;

    // Constructor mặc định
    public FileInfo() {
    }

    // Constructor đầy đủ
    public FileInfo(String filename, long fileSize, int piecesOfFile, int lastByteLength) {
        this.filename = filename;
        this.fileSize = fileSize;
        this.piecesOfFile = piecesOfFile;
        this.lastByteLength = lastByteLength;
        this.status = "INIT";
    }

    // Getters và Setters
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }

    public int getPiecesOfFile() { return piecesOfFile; }
    public void setPiecesOfFile(int piecesOfFile) { this.piecesOfFile = piecesOfFile; }

    public int getLastByteLength() { return lastByteLength; }
    public void setLastByteLength(int lastByteLength) { this.lastByteLength = lastByteLength; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    // Bạn có thể thêm getter/setter cho destinationDirectory và sourceDirectory nếu cần
}