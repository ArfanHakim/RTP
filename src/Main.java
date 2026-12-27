
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Create the vehicle.
            Vehicle vehicle = new Vehicle(
                    "V001",
                    "Toyota",
                    "Camry",
                    2022,
                    50000.00
            );

            // Create the auction.
            Auction auction = new Auction(vehicle);

            // Set auction duration to 60 seconds.
            AuctionTimer auctionTimer =
                    new AuctionTimer(auction, 60);

            // Start countdown in a separate thread.
            Thread timerThread = new Thread(auctionTimer);
            timerThread.start();

            // Open both dashboards.
            new AdminGUI(auction, auctionTimer);
            new BidderGUI(auction, auctionTimer);

        });
    }
}
