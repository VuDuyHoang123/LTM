package B4;

public class main {
    public static void main(String[] args) throws Exception {

        int[][] A = Matrix.createRandomMatrix();
        int[][] B = Matrix.createRandomMatrix();
        int[][] C = new int[Matrix.SIZE][Matrix.SIZE];

        long start = System.currentTimeMillis();

        MatrixThreadManager.multiply(A, B, C);

        long end = System.currentTimeMillis();

        System.out.println("Hoàn thành trong: " + (end - start) + " ms");
    }
}

