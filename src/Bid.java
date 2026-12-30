import java.time.LocalDateTime;

public class Bid {
    private final String bidderId;
    private final double bidAmount;
    private final LocalDateTime bidTime;

    public Bid(String bidderId, double bidAmount) {
        this.bidderId = bidderId;
        this.bidAmount = bidAmount;
        this.bidTime = LocalDateTime.now();
    }

    public String getBidderId() {
        return bidderId;
    }

    public double getBidAmount() {
        return bidAmount;
    }

    public LocalDateTime getBidTime() {
        return bidTime;
    }

    public void displayBid() {
        System.out.println("Bidder ID: " + bidderId);
        System.out.println("Bid Amount: RM " + bidAmount);
        System.out.println("Bid Time: " + bidTime);
    }
}