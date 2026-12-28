
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class LivenessDemo {

    // DEMO 1: DEADLOCK
    static void runDeadlockDemo() {

        System.out.println("\n===== DEADLOCK DEMO =====");

        Lock lockA = new ReentrantLock();
        Lock lockB = new ReentrantLock();
        CountDownLatch ready = new CountDownLatch(2);

        Thread t1 = new Thread(() -> {
            lockA.lock();
            try {
                System.out.println("Thread 1 holds Lock A");
                ready.countDown();
                ready.await();

                System.out.println("Thread 1 waiting for Lock B");
                lockB.lock();

                try {
                    System.out.println("Thread 1 completed");
                }
                finally {
                    lockB.unlock();
                }

            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            finally {
                lockA.unlock();
            }
        });

        Thread t2 = new Thread(() -> {
            lockB.lock();

            try {
                System.out.println("Thread 2 holds Lock B");
                ready.countDown();
                ready.await();

                System.out.println("Thread 2 waiting for Lock A");
                lockA.lock();

                try {
                    System.out.println("Thread 2 completed");
                }
                finally {
                    lockA.unlock();
                }

            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            finally {
                lockB.unlock();
            }
        });

        // Daemon threads prevent the demo from keeping the application alive forever.

        t1.setDaemon(true);
        t2.setDaemon(true);

        t1.start();
        t2.start();
    }

    // DEMO 2: STARVATION
    static void runStarvationDemo() {
        System.out.println("\n===== STARVATION DEMO =====");

        Lock sharedLock = new ReentrantLock(false);

        Thread greedyThread = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                sharedLock.lock();

                try {
                    System.out.println(
                            "Greedy thread accessing resource"
                    );
                }
                finally {
                    sharedLock.unlock();
                }
            }
        });

        Thread waitingThread = new Thread(() -> {
            for (int i = 0; i < 10; i++) {
                sharedLock.lock();

                try {
                    System.out.println(
                            "Waiting thread accessing resource"
                    );
                }
                finally {
                    sharedLock.unlock();
                }
            }
        });

        greedyThread.start();
        waitingThread.start();
    }

    // DEMO 3: LIVELOCK
    static void runLivelockDemo() {

        System.out.println("\n===== LIVELOCK DEMO =====");
        final int attempts = 5;

        Thread t1 = new Thread(() -> {
            for (int i = 0; i < attempts; i++) {
                System.out.println(
                        "Thread 1 detects conflict and backs off"
                );

                Thread.yield();
            }
            System.out.println(
                    "Thread 1 stopped retrying"
            );
        });

        Thread t2 = new Thread(() -> {
            for (int i = 0; i < attempts; i++) {
                System.out.println(
                        "Thread 2 detects conflict and backs off"
                );
                Thread.yield();
            }
            System.out.println(
                    "Thread 2 stopped retrying"
            );
        });

        t1.start();
        t2.start();
    }

    public static void main(String[] args) {

        runDeadlockDemo();
        runStarvationDemo();
        runLivelockDemo();
    }
}
