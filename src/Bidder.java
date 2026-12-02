import java.util.Random;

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
        for (int i = 0; i < numberOfBids; i++) {
            if (!auction.isOpen()) {
                System.out.println(name + " berhenti: auction dah tutup.");
                return;
            }
            try {
                Thread.sleep(100 + random.nextInt(400));
                double amount = auction.getHighestBid() + 100 + random.nextInt(900);
                auction.placeBid(name, amount);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println(name + " diganggu (interrupted).");
                return;
            }
        }
        System.out.println(name + " selesai bida.");
    }
}