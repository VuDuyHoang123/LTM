public class CubbyHole {
    private int contents;
    private boolean available = false;

    // Consumer lấy giá trị
    public synchronized int get(int who) {
        if (!available) {
            try {
                wait();
            } catch (InterruptedException ie) { }
        }

        System.out.println("Customer #" + who + " got: " + contents);
        available = false;
        notifyAll();
        return contents;
    }

    public synchronized void put(int who, int value) {
        if (available) {
            try {
                wait();
            } catch (InterruptedException ie) { }
        }

        contents = value;
        System.out.println("Producer #" + who + " put: " + contents);
        available = true;
        notifyAll();
    }
}