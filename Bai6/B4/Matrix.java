package B4;

public class Matrix {
 
    public static final int SIZE = 1000;

    public static int[][] createRandomMatrix() {
        int[][] m = new int[SIZE][SIZE];
        java.util.Random rand = new java.util.Random();

        for (int i = 0; i < SIZE; i++)
            for (int j = 0; j < SIZE; j++)
                m[i][j] = rand.nextInt(10);   // 0..9

        return m;
    }


}
