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
    private JLabel livenessBadgeLabel;

    private JTextArea historyArea;
    private JButton closeAuctionButton;
    private JButton parallelAnalysisButton;

    // Liveness problem trigger buttons (unlocked only after demo bidders start)
    private JButton deadlockButton;
    private JButton starvationButton;
    private JButton livelockButton;

    private final Color NAVY = new Color(23, 37, 84);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color LIGHT_BACKGROUND = new Color(241, 245, 249);
    private final Color DARK_TEXT = new Color(30, 41, 59);
    private final Color GREEN = new Color(21, 128, 61);
    private final Color RED = new Color(220, 38, 38);
    private final Color DARK_RED = new Color(153, 27, 27);
    private final Color AMBER = new Color(180, 83, 9);
    private final Color PURPLE = new Color(109, 40, 217);
    private final Color SLATE = new Color(100, 116, 139);

    public AdminGUI(Auction auction, AuctionTimer auctionTimer) {

        this.auction = auction;
        this.auctionTimer = auctionTimer;

        setTitle("Car Auction - Admin Dashboard");
        setSize(820, 790);
        setMinimumSize(new Dimension(760, 700));
        setLocation(50, 50);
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
        header.setBorder(new EmptyBorder(18, 25, 18, 25));

        JLabel title = new JLabel("CAR AUCTION - ADMIN");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Start demo bidders first to unlock liveness triggers using those bidder threads"
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(191, 219, 254));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);

        textPanel.add(title);
        textPanel.add(subtitle);

        livenessBadgeLabel = new JLabel("WAITING FOR DEMO");
        livenessBadgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        livenessBadgeLabel.setForeground(Color.WHITE);
        livenessBadgeLabel.setOpaque(true);
        livenessBadgeLabel.setBackground(SLATE);
        livenessBadgeLabel.setBorder(new EmptyBorder(8, 12, 8, 12));

        JPanel badgeWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        badgeWrapper.setOpaque(false);
        badgeWrapper.add(livenessBadgeLabel);

        header.add(textPanel, BorderLayout.WEST);
        header.add(badgeWrapper, BorderLayout.EAST);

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

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setBackground(LIGHT_BACKGROUND);
        bottom.setBorder(new EmptyBorder(5, 18, 18, 18));

        // Row 1: Normal Admin Controls
        closeAuctionButton = createStyledButton("CLOSE AUCTION", RED, 15);
        closeAuctionButton.addActionListener(e -> closeAuction());

        parallelAnalysisButton = createStyledButton("RUN PARALLEL ANALYSIS", BLUE, 15);
        parallelAnalysisButton.addActionListener(e -> runParallelAnalysis());

        JPanel mainButtonPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        mainButtonPanel.setBackground(LIGHT_BACKGROUND);
        mainButtonPanel.add(closeAuctionButton);
        mainButtonPanel.add(parallelAnalysisButton);

        // Row 2: Liveness Problem Triggers (enabled only after demo bidders start)
        JPanel livenessContainer = new JPanel(new BorderLayout(0, 6));
        livenessContainer.setBackground(LIGHT_BACKGROUND);
        livenessContainer.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                "LIVENESS TRIGGERS (REUSES DEMO BIDDER THREADS — START DEMO FIRST)"
        ));

        deadlockButton = createStyledButton("TRIGGER DEADLOCK", DARK_RED, 13);
        deadlockButton.setEnabled(false);
        deadlockButton.setToolTipText("Start Demo Bidders in BidderGUI first");
        deadlockButton.addActionListener(e -> triggerDeadlock());

        starvationButton = createStyledButton("TRIGGER STARVATION", AMBER, 13);
        starvationButton.setEnabled(false);
        starvationButton.setToolTipText("Start Demo Bidders in BidderGUI first");
        starvationButton.addActionListener(e -> triggerStarvation());

        livelockButton = createStyledButton("TRIGGER LIVELOCK", PURPLE, 13);
        livelockButton.setEnabled(false);
        livelockButton.setToolTipText("Start Demo Bidders in BidderGUI first");
        livelockButton.addActionListener(e -> triggerLivelock());

        JPanel livenessButtons = new JPanel(new GridLayout(1, 3, 10, 0));
        livenessButtons.setBackground(LIGHT_BACKGROUND);
        livenessButtons.setBorder(new EmptyBorder(4, 8, 8, 8));
        livenessButtons.add(deadlockButton);
        livenessButtons.add(starvationButton);
        livenessButtons.add(livelockButton);

        livenessContainer.add(livenessButtons, BorderLayout.CENTER);

        bottom.add(mainButtonPanel, BorderLayout.NORTH);
        bottom.add(livenessContainer, BorderLayout.SOUTH);

        return bottom;
    }

    private JButton createStyledButton(String text, Color bg, int fontSize) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        button.setForeground(Color.WHITE);
        button.setBackground(bg);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 14, 12, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void closeAuction() {

        if (!auction.isDisplayOpen()) {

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
            if (auction.isDeadlockActive()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Cannot close auction — DEADLOCK is holding the real auction locks.\n"
                                + "Check the console to see the deadlocked demo bidder threads.",
                        "Auction Stalled",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            // Run on background thread so a stalled lock won't freeze the Swing EDT
            new Thread(() -> {
                auction.closeAuction();
                SwingUtilities.invokeLater(() -> {
                    refreshDashboard();
                    JOptionPane.showMessageDialog(
                            this,
                            "Auction successfully closed!\n\n"
                                    + "Winner: " + auction.getDisplayHighestBidder()
                                    + "\nFinal Price: RM "
                                    + String.format("%,.2f", auction.getDisplayHighestPrice()),
                            "Auction Result",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                });
            }, "Admin-CloseAuction").start();
        }
    }

    private void runParallelAnalysis() {

        if (auction.isDeadlockActive()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Parallel analysis stalled — historyLock is held by DEADLOCK.",
                    "Auction Stalled",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        new Thread(() -> {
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

            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    this,
                    "Parallel stream analysis completed.\nCheck the Java console for the results.",
                    "Analysis Complete",
                    JOptionPane.INFORMATION_MESSAGE
            ));
        }, "Admin-ParallelAnalysis").start();
    }

    private void triggerDeadlock() {
        if (!auction.triggerDeadlock()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Start Demo Bidders in BidderGUI first before triggering deadlock.",
                    "Demo Not Started",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        refreshDashboard();

        JOptionPane.showMessageDialog(
                this,
                "DEADLOCK mode enabled using the existing demo bidder threads!\n\n"
                        + "• No extra threads were created.\n"
                        + "• The next odd demo bidder will hold auctionLock and wait for historyLock.\n"
                        + "• The next even demo bidder will hold historyLock and wait for auctionLock.\n"
                        + "• The remaining demo bidders, manual bids, and timer will stall behind them.\n"
                        + "• Check the Java console for logs. Restart the app to reset.",
                "Deadlock Triggered",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void triggerStarvation() {
        if (!auction.triggerStarvation()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Start Demo Bidders in BidderGUI first before triggering starvation.",
                    "Demo Not Started",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        refreshDashboard();

        JOptionPane.showMessageDialog(
                this,
                "STARVATION mode enabled using the existing demo bidder threads!\n\n"
                        + "• No extra threads were created.\n"
                        + "• Auction lock switched to UNFAIR mode (fair=false).\n"
                        + "• Existing MAX_PRIORITY bidders (BIDDER001-010) skip sleep and hog the lock.\n"
                        + "• Existing MIN_PRIORITY bidders (BIDDER011-100) and manual bids get starved.\n"
                        + "• Check the Java console for greedy holds vs. victim wait times.",
                "Starvation Triggered",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void triggerLivelock() {
        if (!auction.triggerLivelock()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Start Demo Bidders in BidderGUI first before triggering livelock.",
                    "Demo Not Started",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        refreshDashboard();

        JOptionPane.showMessageDialog(
                this,
                "LIVELOCK mode enabled using the existing demo bidder threads!\n\n"
                        + "• No extra threads were created.\n"
                        + "• Existing odd/even demo bidders now use tryLock(), detect conflict,\n"
                        + "  politely release their lock, yield, and retry forever.\n"
                        + "• Threads stay active without making bidding progress.\n"
                        + "• Check the Java console for retry logs.",
                "Livelock Triggered",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void refreshDashboard() {

        highestBidLabel.setText(
                String.format(
                        "RM %,.2f",
                        auction.getDisplayHighestPrice()
                )
        );

        highestBidderLabel.setText(
                auction.getDisplayHighestBidder()
        );

        String issue = auction.getActiveLivenessIssue();
        boolean demoRunning = auction.isDemoRunning();
        boolean isOpen = auction.isDisplayOpen();

        // Enable liveness buttons only while demo bidders are running and no issue is active
        boolean canTrigger = demoRunning && isOpen && "NONE".equals(issue);
        deadlockButton.setEnabled(canTrigger);
        starvationButton.setEnabled(canTrigger);
        livelockButton.setEnabled(canTrigger);

        if ("DEADLOCK".equals(issue)) {
            livenessBadgeLabel.setText("STALLED: DEADLOCK");
            livenessBadgeLabel.setBackground(DARK_RED);
        } else if ("STARVATION".equals(issue)) {
            livenessBadgeLabel.setText("STALLED: STARVATION");
            livenessBadgeLabel.setBackground(AMBER);
        } else if ("LIVELOCK".equals(issue)) {
            livenessBadgeLabel.setText("STALLED: LIVELOCK");
            livenessBadgeLabel.setBackground(PURPLE);
        } else if (demoRunning) {
            livenessBadgeLabel.setText("DEMO ACTIVE: READY");
            livenessBadgeLabel.setBackground(GREEN);
        } else {
            livenessBadgeLabel.setText("WAITING FOR DEMO");
            livenessBadgeLabel.setBackground(SLATE);
        }

        if (isOpen) {

            if ("DEADLOCK".equals(issue)) {
                statusLabel.setText("STALLED (DEADLOCK)");
                statusLabel.setForeground(DARK_RED);
            } else if (!"NONE".equals(issue)) {
                statusLabel.setText("STALLED (" + issue + ")");
                statusLabel.setForeground(RED);
            } else {
                statusLabel.setText("OPEN");
                statusLabel.setForeground(GREEN);
            }
            closeAuctionButton.setEnabled(true);

        } else {

            statusLabel.setText("CLOSED");
            statusLabel.setForeground(RED);
            closeAuctionButton.setEnabled(false);
        }

        // Update bidding history using non-blocking snapshot
        StringBuilder history = new StringBuilder();

        for (Bid bid : auction.getDisplayBidHistory()) {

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