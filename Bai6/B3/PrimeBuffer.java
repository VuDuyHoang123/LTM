package B3;

public class PrimeBuffer {
    private int primeNumber;
    private boolean available = false;
    private boolean finished = false;

    public synchronized int get() {
        while (!available && !finished) {
            try {
                wait();
            } catch (InterruptedException e) { }
        }

        if (available) {
            available = false;
            notifyAll();
            return primeNumber;
        }

        return -1; // báo hết dữ liệu
    }

    public synchronized void put(int value) {
        while (available) {
            try {
                wait();
            } catch (InterruptedException e) { }
        }

        primeNumber = value;
        available = true;
        notifyAll();
    }

    public synchronized void setFinished() {
        finished = true;
        notifyAll();
    }
}

