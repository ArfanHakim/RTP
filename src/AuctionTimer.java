
public class AuctionTimer implements Runnable {

    private final Auction auction;
    private volatile int remainingSeconds;

    public AuctionTimer(Auction auction, int durationSeconds) {
        this.auction = auction;
        this.remainingSeconds = durationSeconds;
    }

    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    @Override
    public void run() {

        while (remainingSeconds > 0 && auction.isOpen()) {

            try {
                // Wait for one second.
                Thread.sleep(1000);

                // Reduce the remaining time.
                if (auction.isOpen()) {
                    remainingSeconds--;
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        // Automatically close the auction when time runs out.
        if (remainingSeconds == 0 && auction.isOpen()) {
            auction.closeAuction();

            System.out.println("Auction time is over!");
            System.out.println("Winner: " + auction.getHighestBidder());
            System.out.println("Final price: RM "
                    + auction.getHighestPrice());
        }
    }
}
