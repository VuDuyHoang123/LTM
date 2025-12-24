package B4;

public class MatrixThreadManager {

    public static void multiply(int[][] A, int[][] B, int[][] C) throws InterruptedException {

        int part = Matrix.SIZE / 4;

        MatrixWorker t1 = new MatrixWorker(A, B, C, 0, part);
        MatrixWorker t2 = new MatrixWorker(A, B, C, part, part * 2);
        MatrixWorker t3 = new MatrixWorker(A, B, C, part * 2, part * 3);
        MatrixWorker t4 = new MatrixWorker(A, B, C, part * 3, Matrix.SIZE);

        // Start 4 thread
        t1.start();
        t2.start();
        t3.start();
        t4.start();

        // Chờ 4 thread kết thúc
        t1.join();
        t2.join();
        t3.join();
        t4.join();
    }
}
