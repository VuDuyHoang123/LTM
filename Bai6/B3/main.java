package B3;

public class main {
    public static void main(String[] args) {
        PrimeBuffer buffer = new PrimeBuffer();

        SNT producer = new SNT(buffer);
        TinhTong consumer = new TinhTong(buffer);

        long start = System.currentTimeMillis();

        producer.start();
        consumer.start();

        try {
            producer.join();
            consumer.join();
        } catch (InterruptedException e) { }

        long end = System.currentTimeMillis();

        System.out.println("Finished in " + (end - start) + "ms");
    }
}
