
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AdminGUI extends JFrame {

    private final Auction auction;
    private final AuctionTimer auctionTimer;

    private JLabel highestBidLabel;
    private JLabel highestBidderLabel;
    private JLabel statusLabel;
    private JLabel countdownLabel;

    private JTextArea historyArea;
    private JButton closeAuctionButton;
    private JButton parallelAnalysisButton;

    private final Color NAVY = new Color(23, 37, 84);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color LIGHT_BACKGROUND = new Color(241, 245, 249);
    private final Color DARK_TEXT = new Color(30, 41, 59);
    private final Color GREEN = new Color(21, 128, 61);
    private final Color RED = new Color(220, 38, 38);

    public AdminGUI(Auction auction, AuctionTimer auctionTimer) {

        this.auction = auction;
        this.auctionTimer = auctionTimer;

        setTitle("Car Auction - Admin Dashboard");
        setSize(820, 720);
        setMinimumSize(new Dimension(760, 650));
        setLocation(50, 80);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        getContentPane().setBackground(LIGHT_BACKGROUND);
        setLayout(new BorderLayout(12, 12));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        // Refresh after all components have been initialized.
        refreshDashboard();

        // Update dashboard every 300 milliseconds.
        Timer timer = new Timer(300, e -> refreshDashboard());
        timer.start();

        setVisible(true);
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("CAR AUCTION - ADMIN");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Monitor bidding activity and manage the auction"
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(191, 219, 254));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);

        textPanel.add(title);
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);

        return header;
    }

    private JPanel createMainPanel() {

        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBackground(LIGHT_BACKGROUND);
        main.setBorder(new EmptyBorder(5, 18, 5, 18));

        main.add(createVehiclePanel(), BorderLayout.NORTH);
        main.add(createHistoryPanel(), BorderLayout.CENTER);

        return main;
    }

    private JPanel createVehiclePanel() {

        Vehicle vehicle = auction.getVehicle();

        JPanel container = new JPanel(new BorderLayout(0, 10));
        container.setBackground(LIGHT_BACKGROUND);

        JPanel vehiclePanel = new JPanel(new GridLayout(2, 2, 12, 8));
        vehiclePanel.setBackground(Color.WHITE);

        vehiclePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)
                ),
                new EmptyBorder(12, 15, 12, 15)
        ));

        JLabel vehicleTitle = new JLabel("VEHICLE INFORMATION");
        vehicleTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        vehicleTitle.setForeground(NAVY);

        JLabel vehicleId = createVehicleLabel(
                "Vehicle ID: " + vehicle.getVehicleId()
        );

        JLabel brandModel = createVehicleLabel(
                "Vehicle: " + vehicle.getBrand() + " "
                        + vehicle.getModel()
        );

        JLabel year = createVehicleLabel(
                "Year: " + vehicle.getYear()
        );

        JLabel startingPrice = createVehicleLabel(
                String.format(
                        "Starting Price: RM %,.2f",
                        vehicle.getStartingPrice()
                )
        );

        vehiclePanel.add(vehicleId);
        vehiclePanel.add(brandModel);
        vehiclePanel.add(year);
        vehiclePanel.add(startingPrice);

        JPanel informationPanel = new JPanel(new BorderLayout(0, 8));
        informationPanel.setOpaque(false);

        informationPanel.add(vehicleTitle, BorderLayout.NORTH);
        informationPanel.add(vehiclePanel, BorderLayout.CENTER);

        // Car image and vehicle details.
        JPanel vehicleContent = new JPanel(new BorderLayout(12, 0));
        vehicleContent.setBackground(Color.WHITE);

        JLabel carImage = createCarImage();
        vehicleContent.add(carImage, BorderLayout.WEST);
        vehicleContent.add(informationPanel, BorderLayout.CENTER);

        container.add(vehicleContent, BorderLayout.NORTH);
        container.add(createAuctionInfoPanel(), BorderLayout.SOUTH);

        return container;
    }

    private JLabel createVehicleLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(DARK_TEXT);

        return label;
    }

    // Load the car image from src/images/camry.png.
    private JLabel createCarImage() {

        ImageIcon icon = new ImageIcon("src/images/camry.png");

        JLabel imageLabel;

        if (icon.getIconWidth() > 0) {

            Image image = icon.getImage().getScaledInstance(
                    190,
                    115,
                    Image.SCALE_SMOOTH
            );

            imageLabel = new JLabel(new ImageIcon(image));

        } else {

            imageLabel = new JLabel("Car image not found");
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        }

        imageLabel.setPreferredSize(new Dimension(200, 120));

        return imageLabel;
    }

    private JPanel createAuctionInfoPanel() {

        JPanel panel = new JPanel(new GridLayout(1, 3, 12, 0));
        panel.setBackground(LIGHT_BACKGROUND);
        panel.setPreferredSize(new Dimension(750, 125));

        // Highest Bid Card.
        JPanel bidCard = createInfoCard("HIGHEST BID", NAVY);

        highestBidLabel = new JLabel("RM 0.00");
        highestBidLabel.setFont(new Font("Segoe UI", Font.BOLD, 23));
        highestBidLabel.setForeground(GREEN);

        bidCard.add(highestBidLabel);

        // Highest Bidder Card.
        JPanel bidderCard = createInfoCard("HIGHEST BIDDER", BLUE);

        highestBidderLabel = new JLabel("No bidder yet");
        highestBidderLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        highestBidderLabel.setForeground(BLUE);

        bidderCard.add(highestBidderLabel);

        // Auction Status Card.
        JPanel statusCard = createInfoCard("AUCTION STATUS", NAVY);

        statusLabel = new JLabel("OPEN");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 21));
        statusLabel.setForeground(GREEN);

        JLabel timerTitle = new JLabel("TIME REMAINING");
        timerTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        timerTitle.setForeground(Color.GRAY);

        countdownLabel = new JLabel("01:00");
        countdownLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        countdownLabel.setForeground(RED);

        statusCard.add(statusLabel);
        statusCard.add(timerTitle);
        statusCard.add(countdownLabel);

        panel.add(bidCard);
        panel.add(bidderCard);
        panel.add(statusCard);

        return panel;
    }

    private JPanel createInfoCard(String heading, Color headingColor) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)
                ),
                new EmptyBorder(12, 15, 12, 15)
        ));

        JLabel title = new JLabel(heading);
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        title.setForeground(headingColor);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(8));

        return card;
    }

    private JPanel createHistoryPanel() {

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)
                ),
                new EmptyBorder(12, 15, 12, 15)
        ));

        JLabel title = new JLabel("LIVE BIDDING HISTORY");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(NAVY);

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        historyArea.setBackground(new Color(248, 250, 252));
        historyArea.setForeground(DARK_TEXT);
        historyArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(historyArea);

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        panel.add(title, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBottomPanel() {

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(LIGHT_BACKGROUND);
        bottom.setBorder(new EmptyBorder(5, 18, 18, 18));

        closeAuctionButton = new JButton("CLOSE AUCTION");

        closeAuctionButton.setFont(
                new Font("Segoe UI", Font.BOLD, 16)
        );

        closeAuctionButton.setForeground(Color.WHITE);
        closeAuctionButton.setBackground(RED);
        closeAuctionButton.setFocusPainted(false);
        closeAuctionButton.setBorder(
                new EmptyBorder(14, 15, 14, 15)
        );

        closeAuctionButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        closeAuctionButton.addActionListener(e -> closeAuction());

        parallelAnalysisButton = new JButton("RUN PARALLEL ANALYSIS");
        parallelAnalysisButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        parallelAnalysisButton.setForeground(Color.WHITE);
        parallelAnalysisButton.setBackground(BLUE);
        parallelAnalysisButton.setFocusPainted(false);
        parallelAnalysisButton.setBorder(new EmptyBorder(14, 15, 14, 15));
        parallelAnalysisButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        parallelAnalysisButton.addActionListener(e -> runParallelAnalysis());
        // Keep this button enabled even after the auction closes.

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        buttonPanel.setBackground(LIGHT_BACKGROUND);
        buttonPanel.add(closeAuctionButton);
        buttonPanel.add(parallelAnalysisButton);

        bottom.add(buttonPanel, BorderLayout.CENTER);

        return bottom;
    }

    private void closeAuction() {

        if (!auction.isOpen()) {

            JOptionPane.showMessageDialog(
                    this,
                    "The auction is already closed.",
                    "Auction Closed",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to close this auction?",
                "Confirm Auction Closure",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {

            auction.closeAuction();

            refreshDashboard();

            JOptionPane.showMessageDialog(
                    this,
                    "Auction successfully closed!\n\n"
                            + "Winner: " + auction.getHighestBidder()
                            + "\nFinal Price: RM "
                            + String.format(
                            "%,.2f",
                            auction.getHighestPrice()
                    ),
                    "Auction Result",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void runParallelAnalysis() {

        System.out.println("\n===== PARALLEL STREAM ANALYSIS =====");

        System.out.println("Total Bid Value: RM " +
                auction.calculateTotalBidValueParallel());

        System.out.println("Average Bid: RM " +
                auction.calculateAverageBidParallel());

        System.out.println("Bids Per Bidder: " +
                auction.countBidsPerBidderParallel());

        Bid highest = auction.findHighestBidParallel();

        if (highest != null) {
            highest.displayBid();
        } else {
            System.out.println("No bids available to analyse.");
        }

        auction.compareStreamPerformance();

        JOptionPane.showMessageDialog(
                this,
                "Parallel stream analysis completed.\nCheck the Java console for the results.",
                "Analysis Complete",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void refreshDashboard() {

        highestBidLabel.setText(
                String.format(
                        "RM %,.2f",
                        auction.getHighestPrice()
                )
        );

        highestBidderLabel.setText(
                auction.getHighestBidder()
        );

        if (auction.isOpen()) {

            statusLabel.setText("OPEN");
            statusLabel.setForeground(GREEN);
            closeAuctionButton.setEnabled(true);

        } else {

            statusLabel.setText("CLOSED");
            statusLabel.setForeground(RED);
            closeAuctionButton.setEnabled(false);
        }

        // Update bidding history.
        StringBuilder history = new StringBuilder();

        for (Bid bid : auction.getBidHistory()) {

            history.append("Bidder: ")
                    .append(bid.getBidderId())
                    .append("\n");

            history.append("Amount: RM ")
                    .append(String.format(
                            "%,.2f",
                            bid.getBidAmount()
                    ))
                    .append("\n");

            history.append("Time: ")
                    .append(bid.getBidTime())
                    .append("\n");

            history.append("----------------------------------------\n");
        }

        if (history.length() == 0) {
            history.append("No bids have been placed yet.");
        }

        historyArea.setText(history.toString());

        historyArea.setCaretPosition(
                historyArea.getDocument().getLength()
        );

        // Update countdown.
        int seconds = auctionTimer.getRemainingSeconds();

        int minutes = seconds / 60;
        int remaining = seconds % 60;

        countdownLabel.setText(
                String.format("%02d:%02d", minutes, remaining)
        );
    }
}
