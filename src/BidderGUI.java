import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class BidderGUI extends JFrame {

    private final Auction auction;
    private final AuctionTimer auctionTimer;

    private JLabel highestBidLabel;
    private JLabel highestBidderLabel;
    private JLabel statusLabel;
    private JLabel countdownLabel;

    private JTextField bidderIdField;
    private JTextField amountField;
    private JTextArea historyArea;

    private JButton placeBidButton;
    private JButton demoButton;

    private final Color DARK_GREEN = new Color(22, 78, 59);
    private final Color GREEN = new Color(21, 128, 61);
    private final Color LIGHT_BACKGROUND = new Color(241, 245, 249);
    private final Color DARK_TEXT = new Color(30, 41, 59);

    public BidderGUI(Auction auction, AuctionTimer auctionTimer) {

        this.auction = auction;
        this.auctionTimer = auctionTimer;

        setTitle("Car Auction - Bidder Dashboard");
        setSize(820, 720);
        setMinimumSize(new Dimension(760, 650));
        setLocation(880, 50);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        getContentPane().setBackground(LIGHT_BACKGROUND);
        setLayout(new BorderLayout(12, 12));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        // All components are initialized before refreshing.
        refreshDashboard();

        // Update dashboard every 300 milliseconds.
        Timer timer = new Timer(300, e -> refreshDashboard());
        timer.start();

        setVisible(true);
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DARK_GREEN);
        header.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("CAR AUCTION - BIDDER");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Place your bid and compete with other bidders"
        );

        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(209, 250, 229));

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

        main.add(createAuctionInfoPanel(), BorderLayout.NORTH);
        main.add(createHistoryPanel(), BorderLayout.CENTER);

        return main;
    }

    private JPanel createAuctionInfoPanel() {

        JPanel panel = new JPanel(new GridLayout(1, 3, 12, 0));
        panel.setBackground(LIGHT_BACKGROUND);
        panel.setPreferredSize(new Dimension(750, 125));

        // Highest Bid Card.
        JPanel bidCard = createInfoCard("HIGHEST BID", DARK_GREEN);

        highestBidLabel = new JLabel("RM 0.00");
        highestBidLabel.setFont(new Font("Segoe UI", Font.BOLD, 25));
        highestBidLabel.setForeground(GREEN);

        bidCard.add(highestBidLabel);

        // Highest Bidder Card.
        JPanel bidderCard = createInfoCard(
                "HIGHEST BIDDER",
                new Color(30, 64, 175)
        );

        highestBidderLabel = new JLabel("No bidder yet");
        highestBidderLabel.setFont(new Font("Segoe UI", Font.BOLD, 19));
        highestBidderLabel.setForeground(new Color(30, 64, 175));

        bidderCard.add(highestBidderLabel);

        // Auction Status Card.
        JPanel statusCard = createInfoCard(
                "AUCTION STATUS",
                new Color(71, 85, 105)
        );

        statusLabel = new JLabel("OPEN");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        statusLabel.setForeground(GREEN);

        JLabel timerTitle = new JLabel("TIME REMAINING");
        timerTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        timerTitle.setForeground(Color.GRAY);

        countdownLabel = new JLabel("01:00");
        countdownLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        countdownLabel.setForeground(new Color(220, 38, 38));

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

        JLabel title = new JLabel("BIDDING HISTORY");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(DARK_TEXT);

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

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        panel.add(title, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBottomPanel() {

        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.setBackground(LIGHT_BACKGROUND);
        bottom.setBorder(new EmptyBorder(8, 18, 18, 18));

        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 12, 8));
        inputPanel.setBackground(LIGHT_BACKGROUND);

        JLabel bidderLabel = new JLabel("Bidder ID");
        bidderLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel amountLabel = new JLabel("Bid Amount (RM)");
        amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        bidderIdField = new JTextField();
        amountField = new JTextField();

        bidderIdField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        bidderIdField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(148, 163, 184)
                ),
                new EmptyBorder(8, 10, 8, 10)
        ));

        amountField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(148, 163, 184)
                ),
                new EmptyBorder(8, 10, 8, 10)
        ));

        inputPanel.add(bidderLabel);
        inputPanel.add(amountLabel);
        inputPanel.add(bidderIdField);
        inputPanel.add(amountField);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        buttonPanel.setBackground(LIGHT_BACKGROUND);

        placeBidButton = createButton("PLACE BID", GREEN);

        demoButton = createButton(
                "START DEMO BIDDERS",
                new Color(37, 99, 235)
        );

        placeBidButton.addActionListener(e -> placeBid());
        demoButton.addActionListener(e -> startDemoBidders());

        buttonPanel.add(placeBidButton);
        buttonPanel.add(demoButton);

        bottom.add(inputPanel, BorderLayout.CENTER);
        bottom.add(buttonPanel, BorderLayout.SOUTH);

        return bottom;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(13, 15, 13, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void placeBid() {

        String bidderId = bidderIdField.getText().trim();
        String amountText = amountField.getText().trim();

        if (bidderId.isEmpty() || amountText.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your bidder ID and bid amount.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            double amount = Double.parseDouble(amountText);

            // Disable button temporarily while submitting on a worker thread
            // so a stalled auction lock doesn't freeze the Swing EDT.
            placeBidButton.setEnabled(false);
            placeBidButton.setText("WAITING FOR LOCK...");

            Thread bidThread = new Thread(() -> {
                long startMs = System.currentTimeMillis();
                System.out.println("[Manual-Bid] " + bidderId + " attempting to place RM " + amount + "...");
                boolean accepted = auction.placeBid(bidderId, amount);
                long waitedMs = System.currentTimeMillis() - startMs;

                SwingUtilities.invokeLater(() -> {
                    placeBidButton.setText("PLACE BID");
                    if (auction.isDisplayOpen()) {
                        placeBidButton.setEnabled(true);
                    }

                    if (accepted) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Your bid has been accepted! (Lock wait: " + waitedMs + " ms)",
                                "Bid Successful",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        amountField.setText("");

                    } else {

                        JOptionPane.showMessageDialog(
                                this,
                                "Your bid was rejected.\n"
                                        + "The auction may be closed, your bid may not be\n"
                                        + "higher than the current bid, or the system "
                                        + "is busy (try again).",
                                "Bid Rejected",
                                JOptionPane.WARNING_MESSAGE
                        );
                    }

                    refreshDashboard();
                });
            }, "Manual-Bid-" + bidderId);

            bidThread.setDaemon(true);
            bidThread.start();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid numeric bid amount.",
                    "Invalid Amount",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void startDemoBidders() {

        if (!auction.isDisplayOpen()) {

            JOptionPane.showMessageDialog(
                    this,
                    "The auction is already closed.",
                    "Auction Closed",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (auction.isDemoRunning()) {
            return;
        }

        final int bidderCount = 100;
        Thread[] bidders = new Thread[bidderCount];

        // Mark demo as running so AdminGUI enables the liveness buttons
        auction.setDemoRunning(true);
        demoButton.setEnabled(false);

        for (int i = 0; i < bidderCount; i++) {
            String name = String.format("BIDDER%03d", i + 1);
            boolean highPriority = (i < 10);
            bidders[i] = new Thread(
                    new Bidder(name, auction, 5, i + 1, highPriority),
                    name
            );

            if (highPriority) {
                bidders[i].setPriority(Thread.MAX_PRIORITY);
            } else {
                bidders[i].setPriority(Thread.MIN_PRIORITY);
            }

            bidders[i].setDaemon(true);
            bidders[i].start();
        }

        Thread watcher = new Thread(() -> {
            try {
                for (Thread bidder : bidders) {
                    bidder.join();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            auction.setDemoRunning(false);
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    this,
                    "Demo finished. Leader: " + auction.getDisplayHighestBidder()));
        }, "Demo-Watcher");
        watcher.setDaemon(true);
        watcher.start();

        JOptionPane.showMessageDialog(
                this,
                bidderCount + " demo bidders have started!\n"
                        + "The liveness trigger buttons on AdminGUI are now unlocked.",
                "Demo Started",
                JOptionPane.INFORMATION_MESSAGE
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

        if (auction.isDisplayOpen()) {

            if (!"NONE".equals(issue)) {
                statusLabel.setText("STALLED (" + issue + ")");
                statusLabel.setForeground(new Color(220, 38, 38));
            } else {
                statusLabel.setText("OPEN");
                statusLabel.setForeground(GREEN);
            }

        } else {

            statusLabel.setText("CLOSED");
            statusLabel.setForeground(new Color(220, 38, 38));

            placeBidButton.setEnabled(false);
            demoButton.setEnabled(false);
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