import java.util.Random;

public class Bidder implements Runnable {

    private final String name;
    private final Auction auction;
    private final int numberOfBids;
    private final int bidderIndex;
    private final boolean highPriority;
    private final Random random = new Random();

    public Bidder(String name, Auction auction, int numberOfBids) {
        this(name, auction, numberOfBids, 1, false);
    }

    public Bidder(String name, Auction auction, int numberOfBids,
                  int bidderIndex, boolean highPriority) {
        this.name = name;
        this.auction = auction;
        this.numberOfBids = numberOfBids;
        this.bidderIndex = bidderIndex;
        this.highPriority = highPriority;
    }

    public String getName() {
        return name;
    }

    @Override
    public void run() {
        int livelockAttempt = 0;

        while (auction.isDisplayOpen()) {

            String issue = auction.getActiveLivenessIssue();

            if ("DEADLOCK".equals(issue)) {
                double amount = auction.getDisplayHighestPrice()
                        + 10 + random.nextInt(40);
                auction.performDeadlockStep(name, bidderIndex, amount);
                continue;
            }

            if ("STARVATION".equals(issue)) {
                double amount = auction.getDisplayHighestPrice()
                        + 10 + random.nextInt(40);
                auction.performStarvationStep(name, highPriority, amount);
                continue;
            }

            if ("LIVELOCK".equals(issue)) {
                livelockAttempt++;
                auction.performLivelockStep(name, bidderIndex, livelockAttempt);
                continue;
            }

            // Normal bidding behavior
            try {
                // Wait for a random interval before bidding
                Thread.sleep(1000 + random.nextInt(4000));

                // Re-check liveness mode right after waking up
                if (!"NONE".equals(auction.getActiveLivenessIssue())) {
                    continue;
                }

                // Check again in case the auction closed during the delay
                if (!auction.isOpen()) {
                    break;
                }

                // Generate a bid higher than the current highest bid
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