import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class Auction {
    private final ReentrantLock bidLock = new ReentrantLock(true);
    private final Object statusMonitor = new Object();

    private double highestBid;
    private String highestBidder;
    private volatile boolean open;

    public Auction(double startingPrice) {
        this.highestBid = startingPrice;
        this.highestBidder = null;
        this.open = true;
    }

    public boolean isOpen() {
        return open;
    }

    public double getHighestBid() {
        bidLock.lock();
        try {
            return highestBid;
        } finally {
            bidLock.unlock();
        }
    }

    public String getHighestBidder() {
        bidLock.lock();
        try {
            return highestBidder;
        } finally {
            bidLock.unlock();
        }
    }

    public boolean placeBid(String bidder, double amount) {
        if (!open || bidder == null || bidder.isBlank()) {
            return false;
        }

        try {
            if (!bidLock.tryLock(200, TimeUnit.MILLISECONDS)) {
                return false;
            }
            try {
                if (!open || amount <= highestBid) {
                    return false;
                }

                this.highestBid = amount;
                this.highestBidder = bidder;

                synchronized (statusMonitor) {
                    System.out.println("[NEW HIGHEST BID] " + bidder + " -> RM " + amount);
                }
                return true;
            } finally {
                bidLock.unlock();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    public void closeAuction() {
        bidLock.lock();
        try {
            this.open = false;
        } finally {
            bidLock.unlock();
        }
    }
}