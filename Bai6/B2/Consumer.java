public class Consumer extends Thread {
    private CubbyHole cub;
    private int num;

    public Consumer(CubbyHole cub, int num) {
        this.cub = cub;
        this.num = num;
    }

    @Override
    public void run() {
        int value;
        for (int i = 0; i < 10; i++) {
            value = cub.get(num);
        }
    }
}