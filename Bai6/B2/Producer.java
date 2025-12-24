public class Producer extends Thread {

    private CubbyHole cub;
    private int num;
    

    public Producer(CubbyHole cub, int num) {
        this.cub = cub;
        this.num = num;
    }

    @Override
    public void run() {
        for (int i = 0; i < 10; i++) {
            cub.put(num, i);
            try {
                sleep((int) (Math.random() * 1000)); // Simulate time taken to produce an item
            } catch (InterruptedException e) {
            }
        }
    }

    
}