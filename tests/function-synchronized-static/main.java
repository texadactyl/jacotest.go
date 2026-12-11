/*Jacotest-Catalogue
name: function-synchronized-static
desc: Multithreaded stress test exercising static synchronized methods with 64 threads.
keywords: synchronized, static, multithreading, Thread, concurrency, stress-test
*/

/*
Synchronized Stress Test
*/

public class main {

    private static final int THREAD_COUNT = 64;
    private static final int ITERATIONS = 1000;
    private static final int YIELD_CONTROL = 0xF;

    public static void main(String[] args) throws InterruptedException {
        int errorCount = 0;
        
        Counter counter = new Counter();
        Worker[] workers = new Worker[THREAD_COUNT];
        
        long start = System.currentTimeMillis();
        for (int i = 0; i < THREAD_COUNT; i++) {
            workers[i] = new Worker(counter, i, ITERATIONS, YIELD_CONTROL);
            workers[i].start();
        }
        for (Worker w : workers) {
            w.join();
        }
        long elapsed = System.currentTimeMillis() - start;
        System.out.printf("Elapsed time (ms): %d\n", elapsed);

        errorCount += Checkers.checker("Expected instance count", (long) (THREAD_COUNT * ITERATIONS), counter.get());
        errorCount += Checkers.checker("Expected value2 count", (long) (THREAD_COUNT * ITERATIONS), Counter.getStatic());

        Checkers.theEnd(errorCount);
    }
}

/**
 * Shared object with synchronized methods
 */
class Counter {
    private long value = 0;
    private static long staticValue = 0;

    public synchronized void increment() {
        value++;

        if ((value & 0xFF) == 0) {
            try {
                wait(1);
            } catch (InterruptedException ignored) {
            }
        }
    }

    public synchronized long get() {
        return value;
    }

    public static synchronized void incrementStatic() {
        staticValue++;

        if ((staticValue & 0xFF) == 0) {
            try {
                Counter.class.wait(1);
            } catch (InterruptedException ignored) {
            }
        }
    }

    public static synchronized long getStatic() {
        return staticValue;
    }
}

/**
 * Thread subclass
 */
class Worker extends Thread {

    private final Counter counter;
    private final int id;
    private final int iterations;
    private final int yield_control;

    Worker(Counter counter, int id, int iterations, int yield_control) {
        this.counter = counter;
        this.id = id;
        this.iterations = iterations;
        this.yield_control = yield_control;
        setName(String.format("Worker-%d", id));
    }

    @Override
    public void run() {
        for (int ix = 0; ix < iterations; ix++) {
            counter.increment();
            Counter.incrementStatic();

            /*
            Calling Thread.yield() too often would:
            - Kill throughput
            - Turn the benchmark into a scheduler test instead of a lock test

            Calling it occasionally:
            - Forces context switches
            - Increases lock contention
            - Exercises monitor enter/exit paths more aggressively

            This line ensures:
            - Yield happens regularly
            - Yield happens rarely enough to keep the test meaningful
            */
            if ((ix & yield_control) == 0) {
                Thread.yield();
            }
        }
    }
}

