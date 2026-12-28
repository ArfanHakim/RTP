import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class Bidder implements Runnable {

    private final String name;
    private final Auction auction;
    private final int numberOfBids;
    private final Random random = new Random();

    public Bidder(String name, Auction auction, int numberOfBids) {
        this.name = name;
        this.auction = auction;
        this.numberOfBids = numberOfBids;
    }

    public String getName() {
        return name;
    }

    @Override
    public void run() {
        while (auction.isOpen()) {
            try {
                // Wait for a random interval before bidding
                //Slowed down the bidding interval
                Thread.sleep(1000 + random.nextInt(4000));

                // Check again in case the auction closed during the delay
                if (!auction.isOpen()) {
                    break;
                }

                // Generate a bid higher than the current highest bid
                // change it to lower bidding price, because it's kinda ridiculous bidding 1 million for 50k car
                double amount = auction.getHighestBid()
                        + 10 + random.nextInt(40);

                // Attempt to place the bid
                auction.placeBid(name, amount);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println(name + " interrupted.");
                return;
            }
        }

        System.out.println(name + " stopped: auction closed.");
    }
}