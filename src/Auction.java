import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

public class Auction {

    // Longest time a normal bid waits for the auction lock
    private static final long BID_LOCK_TIMEOUT_MS = 200;

    private final Vehicle vehicle;
    private double highestPrice;
    private String highestBidder;
    private final List<Bid> bidHistory;
    private boolean open;

    // Real auction locks:
    // Normal order everywhere is ALWAYS: activeAuctionLock -> historyLock
    private final ReentrantLock fairAuctionLock = new ReentrantLock(true);
    private final ReentrantLock unfairAuctionLock = new ReentrantLock(false);
    private volatile ReentrantLock activeAuctionLock = fairAuctionLock;
    private final ReentrantLock historyLock = new ReentrantLock(true);

    // Non-blocking volatile snapshot fields so Swing GUIs can repaint
    // and show "STALLED" status instead of freezing the Event Dispatch Thread.
    private volatile double displayHighestPrice;
    private volatile String displayHighestBidder;
    private volatile boolean displayOpen;
    private volatile List<Bid> displayBidHistory;

    // Demo & liveness state tracking
    private volatile boolean demoRunning = false;
    private volatile String activeLivenessIssue = "NONE";
    private final AtomicBoolean deadlockActive = new AtomicBoolean(false);
    private final AtomicBoolean starvationActive = new AtomicBoolean(false);
    private final AtomicBoolean livelockActive = new AtomicBoolean(false);

    // Deadlock coordination used directly by the existing Bidder demo threads
    private final CountDownLatch deadlockLatch = new CountDownLatch(2);
    private final CountDownLatch oddHoldsAuctionLock = new CountDownLatch(1);
    private final AtomicBoolean oddDeadlockClaimed = new AtomicBoolean(false);
    private final AtomicBoolean evenDeadlockClaimed = new AtomicBoolean(false);

    // Starvation counter used directly by the existing Bidder demo threads
    private final AtomicLong greedyAcquisitions = new AtomicLong(0);

    public Auction(Vehicle vehicle) {

        this.vehicle = vehicle;
        this.highestPrice = vehicle.getStartingPrice();
        this.highestBidder = "No bidder yet";
        this.bidHistory = new ArrayList<>();
        this.open = true;

        // Initialize non-blocking UI snapshots
        this.displayHighestPrice = this.highestPrice;
        this.displayHighestBidder = this.highestBidder;
        this.displayOpen = this.open;
        this.displayBidHistory = new ArrayList<>();
    }

    // Update non-blocking display snapshots (caller must hold activeAuctionLock)
    private void updateAuctionSnapshot() {
        this.displayHighestPrice = this.highestPrice;
        this.displayHighestBidder = this.highestBidder;
        this.displayOpen = this.open;
    }

    // Update non-blocking history snapshot (caller must hold historyLock)
    private void updateHistorySnapshot() {
        this.displayBidHistory = new ArrayList<>(this.bidHistory);
    }

    // Non-blocking getters strictly for GUI rendering (prevents EDT freeze)
    public double getDisplayHighestPrice() {
        return displayHighestPrice;
    }

    public String getDisplayHighestBidder() {
        return displayHighestBidder;
    }

    public boolean isDisplayOpen() {
        return displayOpen;
    }

    public List<Bid> getDisplayBidHistory() {
        return displayBidHistory;
    }

    public boolean isDemoRunning() {
        return demoRunning;
    }

    public void setDemoRunning(boolean demoRunning) {
        this.demoRunning = demoRunning;
    }

    public String getActiveLivenessIssue() {
        return activeLivenessIssue;
    }

    public boolean isDeadlockActive() {
        return deadlockActive.get();
    }

    public boolean isStarvationActive() {
        return starvationActive.get();
    }

    public boolean isLivelockActive() {
        return livelockActive.get();
    }

    // Normal bidding gives up after BID_LOCK_TIMEOUT_MS instead of waiting forever.
    // During a liveness demo it blocks, so the stall stays visible.
    private boolean acquireForBid(ReentrantLock lock) {

        if (!"NONE".equals(activeLivenessIssue)) {
            lock.lock();
            return true;
        }

        try {
            return lock.tryLock(BID_LOCK_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    // Place bid safely (acquires activeAuctionLock -> historyLock)
    public boolean placeBid(Bid bid) {

        ReentrantLock lock = activeAuctionLock;

        if (!acquireForBid(lock)) {
            System.out.println("Bid not placed: auction lock busy or thread interrupted ("
                    + bid.getBidderId() + ").");
            return false;
        }

        try {

            if (!open) {
                System.out.println("Auction is closed.");
                return false;
            }

            if (bid.getBidAmount() > highestPrice) {

                highestPrice = bid.getBidAmount();
                highestBidder = bid.getBidderId();
                updateAuctionSnapshot();

                // Second lock: bid history
                historyLock.lock();
                try {
                    bidHistory.add(bid);
                    updateHistorySnapshot();
                } finally {
                    historyLock.unlock();
                }

                System.out.println("New highest bid!");
                System.out.println("Bidder: " + highestBidder);
                System.out.println("Price: RM " + highestPrice);

                return true;
            }

            System.out.println("Bid rejected! Bid must be higher.");
            return false;

        } finally {
            lock.unlock();
        }
    }

    // Place bid using bidder ID and amount
    public boolean placeBid(String bidderId, double amount) {

        Bid bid = new Bid(bidderId, amount);
        return placeBid(bid);
    }

    // Get current highest bid (blocking, uses real auction lock)
    public double getHighestPrice() {

        ReentrantLock lock = activeAuctionLock;
        lock.lock();

        try {
            return highestPrice;
        } finally {
            lock.unlock();
        }
    }

    // Used by Bidder class
    public double getHighestBid() {
        return getHighestPrice();
    }

    // Get highest bidder (blocking, uses real auction lock)
    public String getHighestBidder() {

        ReentrantLock lock = activeAuctionLock;
        lock.lock();

        try {
            return highestBidder;
        } finally {
            lock.unlock();
        }
    }

    // Check auction status (blocking, uses real auction lock)
    public boolean isOpen() {

        ReentrantLock lock = activeAuctionLock;
        lock.lock();

        try {
            return open;
        } finally {
            lock.unlock();
        }
    }

    // Close auction (acquires activeAuctionLock -> historyLock)
    public void closeAuction() {

        ReentrantLock lock = activeAuctionLock;
        lock.lock();

        try {
            historyLock.lock();
            try {
                open = false;
                updateAuctionSnapshot();
                System.out.println("Auction closed! Total bids: " + bidHistory.size());
            } finally {
                historyLock.unlock();
            }
        } finally {
            lock.unlock();
        }
    }

    // Get bidding history safely (blocking, uses real history lock)
    public List<Bid> getBidHistory() {

        historyLock.lock();

        try {
            return new ArrayList<>(bidHistory);
        } finally {
            historyLock.unlock();
        }
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    // Display bidding history
    public void displayBidHistory() {

        System.out.println("\n===== BID HISTORY =====");

        for (Bid bid : getBidHistory()) {
            bid.displayBid();
            System.out.println("-------------------");
        }
    }

    // =========================================================
    // MODE TRIGGERS (NO EXTRA THREADS — REUSES DEMO BIDDERS)
    // =========================================================

    /**
     * Switches the auction into DEADLOCK mode.
     * No new threads are created: existing demo Bidder threads themselves
     * will acquire activeAuctionLock and historyLock in opposite order.
     */
    public boolean triggerDeadlock() {

        if (!demoRunning) {
            System.out.println("[DEADLOCK] Start demo bidders first.");
            return false;
        }

        if (!deadlockActive.compareAndSet(false, true)) {
            System.out.println("[DEADLOCK] Deadlock is already active.");
            return false;
        }

        activeLivenessIssue = "DEADLOCK";
        System.out.println("\n===== DEADLOCK MODE ENABLED (USING EXISTING DEMO BIDDERS) =====");
        System.out.println("[DEADLOCK] Waiting for the next odd and even demo bidder threads to collide...");
        return true;
    }

    /**
     * Switches the auction into STARVATION mode.
     * No new threads are created: switches to the unfair lock so existing
     * MAX_PRIORITY demo bidders (BIDDER001-010) hog it without sleeping,
     * starving MIN_PRIORITY demo bidders (BIDDER011-100).
     */
    public boolean triggerStarvation() {

        if (!demoRunning) {
            System.out.println("[STARVATION] Start demo bidders first.");
            return false;
        }

        if (!starvationActive.compareAndSet(false, true)) {
            System.out.println("[STARVATION] Starvation is already active.");
            return false;
        }

        activeAuctionLock = unfairAuctionLock;
        activeLivenessIssue = "STARVATION";
        System.out.println("\n===== STARVATION MODE ENABLED (USING EXISTING DEMO BIDDERS) =====");
        System.out.println("[STARVATION] Switched to UNFAIR lock (fair=false). MAX_PRIORITY demo bidders will hog it.");
        return true;
    }

    /**
     * Switches the auction into LIVELOCK mode.
     * No new threads are created: existing demo Bidder threads switch to
     * tryLock() with polite backoff and keep retrying without progress.
     */
    public boolean triggerLivelock() {

        if (!demoRunning) {
            System.out.println("[LIVELOCK] Start demo bidders first.");
            return false;
        }

        if (!livelockActive.compareAndSet(false, true)) {
            System.out.println("[LIVELOCK] Livelock is already active.");
            return false;
        }

        activeLivenessIssue = "LIVELOCK";
        System.out.println("\n===== LIVELOCK MODE ENABLED (USING EXISTING DEMO BIDDERS) =====");
        System.out.println("[LIVELOCK] Existing demo bidder threads will now repeatedly collide, release, and retry.");
        return true;
    }

    // =========================================================
    // LIVENESS STEPS EXECUTED DIRECTLY BY EXISTING BIDDER THREADS
    // =========================================================

    /**
     * Executed by existing Bidder demo threads when DEADLOCK mode is active.
     * The first odd bidder locks auctionLock -> waits for historyLock.
     * The first even bidder locks historyLock -> waits for auctionLock.
     * All other demo bidders call placeBid() and naturally block behind them.
     */
    public void performDeadlockStep(String bidderName, int bidderIndex, double bidAmount) {

        final ReentrantLock lockA = activeAuctionLock;
        final ReentrantLock lockB = historyLock;

        if (bidderIndex % 2 == 1 && oddDeadlockClaimed.compareAndSet(false, true)) {
            lockA.lock();
            try {
                System.out.println("[DEADLOCK][" + bidderName + "] Acquired auctionLock.");
                oddHoldsAuctionLock.countDown();
                deadlockLatch.countDown();
                deadlockLatch.await();

                System.out.println("[DEADLOCK][" + bidderName + "] Waiting forever for historyLock...");
                lockB.lock(); // DEADLOCK
                try {
                    System.out.println("[DEADLOCK][" + bidderName + "] Completed (unreachable).");
                } finally {
                    lockB.unlock();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lockA.unlock();
            }
            return;
        }

        if (bidderIndex % 2 == 0 && evenDeadlockClaimed.compareAndSet(false, true)) {
            // Take historyLock only after the odd bidder holds auctionLock. Otherwise
            // another bidder could hold auctionLock and block the odd bidder.
            try {
                oddHoldsAuctionLock.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            lockB.lock();
            try {
                System.out.println("[DEADLOCK][" + bidderName + "] Acquired historyLock.");
                deadlockLatch.countDown();
                deadlockLatch.await();

                System.out.println("[DEADLOCK][" + bidderName + "] Waiting forever for auctionLock...");
                lockA.lock(); // DEADLOCK
                try {
                    System.out.println("[DEADLOCK][" + bidderName + "] Completed (unreachable).");
                } finally {
                    lockA.unlock();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lockB.unlock();
            }
            return;
        }

        // Remaining demo bidders block normally behind the deadlocked pair
        System.out.println("[DEADLOCK][" + bidderName + "] Attempting bid (will block behind deadlocked bidders)...");
        placeBid(bidderName, bidAmount);
    }

    /**
     * Executed by existing Bidder demo threads when STARVATION mode is active.
     * Existing MAX_PRIORITY bidders hog unfairAuctionLock continuously with
     * no sleep; existing MIN_PRIORITY bidders wait and get starved.
     */
    public void performStarvationStep(String bidderName, boolean highPriority, double bidAmount) {

        if (highPriority) {
            unfairAuctionLock.lock();
            try {
                long count = greedyAcquisitions.incrementAndGet();
                long holdUntil = System.nanoTime() + 15_000_000L; // 15 ms hold
                while (System.nanoTime() < holdUntil) {
                    Thread.onSpinWait();
                }
                if (count % 50 == 0) {
                    System.out.println("[STARVATION][" + bidderName + " - MAX_PRIORITY] Hogged unfair auctionLock (total greedy holds: " + count + ")");
                }
            } finally {
                unfairAuctionLock.unlock();
            }
            // No sleep: immediately re-competes unfairly on the next iteration
        } else {
            long startMs = System.currentTimeMillis();
            placeBid(bidderName, bidAmount);
            long waitedMs = System.currentTimeMillis() - startMs;
            System.out.println("[STARVATION][" + bidderName + " - MIN_PRIORITY] Waited " + waitedMs + " ms (greedy holds so far: " + greedyAcquisitions.get() + ")");
        }
    }

    /**
     * Executed by existing Bidder demo threads when LIVELOCK mode is active.
     * Odd and even demo bidders grab one real lock via tryLock(), detect the
     * second lock is busy, politely release, yield, and retry with no progress.
     */
    public void performLivelockStep(String bidderName, int bidderIndex, int attempt) {

        final ReentrantLock lockA = activeAuctionLock;
        final ReentrantLock lockB = historyLock;

        boolean gotA = false;
        boolean gotB = false;

        try {
            if (bidderIndex % 2 == 1) {
                gotA = lockA.tryLock(50, TimeUnit.MILLISECONDS);
                if (gotA) {
                    Thread.sleep(40);
                    gotB = lockB.tryLock();
                    if (!gotB) {
                        if (attempt <= 10 || attempt % 25 == 0) {
                            System.out.println("[LIVELOCK][" + bidderName + "] Attempt #" + attempt + ": holds auctionLock, historyLock busy -> politely releasing & retrying!");
                        }
                    } else if (attempt <= 10 || attempt % 25 == 0) {
                        System.out.println("[LIVELOCK][" + bidderName + "] Attempt #" + attempt + ": conflict detected -> backing off without placing bid!");
                    }
                }
            } else {
                gotB = lockB.tryLock(50, TimeUnit.MILLISECONDS);
                if (gotB) {
                    Thread.sleep(40);
                    gotA = lockA.tryLock();
                    if (!gotA) {
                        if (attempt <= 10 || attempt % 25 == 0) {
                            System.out.println("[LIVELOCK][" + bidderName + "] Attempt #" + attempt + ": holds historyLock, auctionLock busy -> politely releasing & retrying!");
                        }
                    } else if (attempt <= 10 || attempt % 25 == 0) {
                        System.out.println("[LIVELOCK][" + bidderName + "] Attempt #" + attempt + ": conflict detected -> backing off without placing bid!");
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (bidderIndex % 2 == 1) {
                if (gotB) lockB.unlock();
                if (gotA) lockA.unlock();
            } else {
                if (gotA) lockA.unlock();
                if (gotB) lockB.unlock();
            }
        }

        Thread.yield();
        try {
            Thread.sleep(30);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // =========================================================
    // PARALLEL STREAM ANALYSIS
    // =========================================================

    // PARALLEL STREAM: Calculate total bid value
    public double calculateTotalBidValueParallel() {

        return getBidHistory()
                .parallelStream()
                .mapToDouble(Bid::getBidAmount)
                .sum();
    }

    // PARALLEL STREAM: Calculate average bid
    public double calculateAverageBidParallel() {

        return getBidHistory()
                .parallelStream()
                .mapToDouble(Bid::getBidAmount)
                .average()
                .orElse(0.0);
    }

    // PARALLEL STREAM: Count bids from each bidder
    public Map<String, Long> countBidsPerBidderParallel() {

        return getBidHistory()
                .parallelStream()
                .collect(Collectors.groupingBy(
                        Bid::getBidderId,
                        Collectors.counting()
                ));
    }

    // PARALLEL STREAM: Find highest bid from history
    public Bid findHighestBidParallel() {

        return getBidHistory()
                .parallelStream()
                .max((b1, b2) ->
                        Double.compare(
                                b1.getBidAmount(),
                                b2.getBidAmount()
                        )
                )
                .orElse(null);
    }

    // PERFORMANCE: Compare sequential and parallel processing
    public void compareStreamPerformance() {

        List<Bid> bids = getBidHistory();

        long startSequential = System.nanoTime();

        double sequentialTotal = bids.stream()
                .mapToDouble(Bid::getBidAmount)
                .sum();

        long sequentialTime =
                System.nanoTime() - startSequential;

        long startParallel = System.nanoTime();

        double parallelTotal = bids.parallelStream()
                .mapToDouble(Bid::getBidAmount)
                .sum();

        long parallelTime =
                System.nanoTime() - startParallel;

        System.out.println("\n===== STREAM PERFORMANCE =====");
        System.out.printf("Sequential Total: RM %,.2f%n", sequentialTotal);
        System.out.printf("Parallel Total: RM %,.2f%n", parallelTotal);
        System.out.println("Sequential Time: " + sequentialTime + " ns");
        System.out.println("Parallel Time: " + parallelTime + " ns");
        System.out.println("Results Match: " + (sequentialTotal == parallelTotal));
    }
}