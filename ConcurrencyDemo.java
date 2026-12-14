import java.util.concurrent.*;

class Buffer<T> {
    private final BlockingQueue<T> queue;
    public Buffer(int capacity) { this.queue = new LinkedBlockingQueue<>(capacity); }
    public void put(T item) throws InterruptedException { queue.put(item); }
    public T take() throws InterruptedException { return queue.take(); }
}

class Producer implements Runnable {
    private final Buffer<Integer> buffer;
    private final int count;
    public Producer(Buffer<Integer> buffer, int count) {
        this.buffer = buffer; this.count = count;
    }
    public void run() {
        try {
            for (int i = 1; i <= count; i++) {
                buffer.put(i);
                System.out.println("Produced: " + i);
                Thread.sleep(50);
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}

class Consumer implements Runnable {
    private final Buffer<Integer> buffer;
    private final int count;
    public Consumer(Buffer<Integer> buffer, int count) {
        this.buffer = buffer; this.count = count;
    }
    public void run() {
        try {
            for (int i = 0; i < count; i++) {
                int v = buffer.take();
                System.out.println("Consumed: " + v);
                Thread.sleep(80);
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}

public class ConcurrencyDemo {
    public static void main(String[] args) throws InterruptedException {
        Buffer<Integer> buffer = new Buffer<>(3);
        Thread p = new Thread(new Producer(buffer, 5), "Producer");
        Thread c = new Thread(new Consumer(buffer, 5), "Consumer");
        p.start(); c.start();
        p.join(); c.join();
        System.out.println("Done.");
    }
}