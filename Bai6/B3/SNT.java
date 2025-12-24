package B3;

public class SNT extends Thread {
  private PrimeBuffer buffer;

    public SNT(PrimeBuffer buffer) {
        this.buffer = buffer;
    }

    private boolean isPrime(int n) {
        if (n < 2) return false;
        for (int i = 2; i * i <= n; i++) {
            if (n % i == 0) return false;
        }
        return true;
    }

    @Override
    public void run() {
        for (int i = 1; i <= 1_000_000; i++) {
            if (isPrime(i)) {
                buffer.put(i);
            }
        }
        buffer.setFinished();
        System.out.println("Producer: DONE!");
    }
}
