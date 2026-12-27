import java.util.ArrayList;
import java.util.List;

public class Auction {
    private Vehicle vehicle;
    private double highestPrice;
    private String highestBidder;
    private List<Bid> bidHistory;

    public Auction(Vehicle vehicle) {
        this.vehicle = vehicle;
        this.highestPrice = vehicle.getStartingPrice();
        this.highestBidder = "No bidder yet";
        this.bidHistory = new ArrayList<>();
    }

    // Synchronized method to ensure safe bidding
    public synchronized boolean placeBid(Bid bid) {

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
    }

    public synchronized void displayBidHistory() {
        System.out.println("\n===== BID HISTORY =====");

        for (Bid bid : bidHistory) {
            bid.displayBid();
            System.out.println("-------------------");
        }
    }

    public synchronized double getHighestPrice() {
        return highestPrice;
    }

    public synchronized String getHighestBidder() {
        return highestBidder;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }
}