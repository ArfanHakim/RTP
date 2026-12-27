
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class Auction {

    private final Vehicle vehicle;
    private double highestPrice;
    private String highestBidder;
    private final List<Bid> bidHistory;
    private boolean open;

    // Fair lock for multiple bidders
    private final ReentrantLock lock = new ReentrantLock(true);

    public Auction(Vehicle vehicle) {

        this.vehicle = vehicle;
        this.highestPrice = vehicle.getStartingPrice();
        this.highestBidder = "No bidder yet";
        this.bidHistory = new ArrayList<>();
        this.open = true;
    }

    // Place bid safely
    public boolean placeBid(Bid bid) {

        lock.lock();

        try {

            if (!open) {
                System.out.println("Auction is closed.");
                return false;
            }

            if (bid.getBidAmount() > highestPrice) {

                highestPrice = bid.getBidAmount();
                highestBidder = bid.getBidderId();

                bidHistory.add(bid);

                System.out.println("New highest bid!");
                System.out.println("Bidder: " + highestBidder);
                System.out.println("Price: RM " + highestPrice);

                return true;
            }

            System.out.println("Bid rejected! Bid must be higher.");
            return false;

        } finally {

            // Release lock after bidding
            lock.unlock();
        }
    }

    // Place bid using bidder ID and amount
    public boolean placeBid(String bidderId, double amount) {

        Bid bid = new Bid(bidderId, amount);

        return placeBid(bid);
    }

    // Get current highest bid
    public double getHighestPrice() {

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

    // Get highest bidder
    public String getHighestBidder() {

        lock.lock();

        try {
            return highestBidder;
        } finally {
            lock.unlock();
        }
    }

    // Check auction status
    public boolean isOpen() {

        lock.lock();

        try {
            return open;
        } finally {
            lock.unlock();
        }
    }

    // Close auction
    public void closeAuction() {

        lock.lock();

        try {
            open = false;
            System.out.println("Auction closed!");
        } finally {
            lock.unlock();
        }
    }

    // Get bidding history safely
    public List<Bid> getBidHistory() {

        lock.lock();

        try {
            return new ArrayList<>(bidHistory);
        } finally {
            lock.unlock();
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
}
