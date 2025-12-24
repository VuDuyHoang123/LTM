package B3;

public class TinhTong extends Thread {
   private PrimeBuffer buffer;
    private long sum = 0;

    public TinhTong(PrimeBuffer buffer) {
        this.buffer = buffer;
    }

    @Override
    public void run() {
        int value;
        while ((value = buffer.get()) != -1) {
            sum += value;
        }
        System.out.println("Consumer: Total sum = " + sum);
    }
}
