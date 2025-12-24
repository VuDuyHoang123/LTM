package B4;

public class MatrixWorker extends Thread {
    private int[][] A, B, C;
    private int startRow, endRow;

    public MatrixWorker(int[][] A, int[][] B, int[][] C, int startRow, int endRow) {
        this.A = A;
        this.B = B;
        this.C = C;
        this.startRow = startRow;
        this.endRow = endRow;
    }

    @Override
    public void run() {
        for (int i = startRow; i < endRow; i++) {
            for (int j = 0; j < B[0].length; j++) {

                int sum = 0;
                for (int k = 0; k < A[0].length; k++) {
                    sum += A[i][k] * B[k][j];
                }

                C[i][j] = sum;
            }
        }

        System.out.println(
            "Thread xử lý từ hàng " + startRow + " đến hàng " + (endRow - 1) + " xong."
        );
    }
}

