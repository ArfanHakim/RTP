# RTP

# Car Auction System

A Java-based car auction application developed using Java Swing. The system allows an administrator to monitor and manage an auction while bidders compete by placing bids. It also demonstrates multithreading through concurrent demo bidders and an automatic auction countdown.

## 1. Project Overview

The Car Auction System provides two graphical user interfaces:

- **Admin Dashboard** – Allows the administrator to monitor auction information, view bidding history, and close the auction.
- **Bidder Dashboard** – Allows bidders to submit bids manually or simulate multiple bidders running concurrently.

Both dashboards share the same Auction object, ensuring that auction information is synchronized and updated in real time.

## 2. What Has Changed

The application has been enhanced with a graphical user interface and additional auction management features.

### GUI Improvements

- Replaced console-based interaction with Java Swing dashboards.
- Added separate Admin and Bidder dashboards.
- Improved the GUI appearance using different colours, panels, borders, and readable fonts.
- Added vehicle information to the Admin Dashboard.
- Added a Toyota Camry image to the vehicle information panel.
- Added highest bid, highest bidder, and auction status displays.
- Added a live bidding history section.
- Added scrollable bidding history to prevent numerous bids from pushing the interface buttons out of view.
- Added manual bid input fields and action buttons.

### Auction Features

- Added a countdown timer with a default duration of 60 seconds.
- Displayed the countdown on both dashboards.
- Implemented automatic auction closure when the countdown reaches zero.
- Added an administrator option to close the auction manually.
- Added a demo bidding feature that starts three concurrent bidder threads.
- Updated dashboard information periodically to reflect bidding activity.
- Prevented further bidding after the auction is closed.

## 3. Files Modified and Added

| File | Status | Description |
|---|---|---|
| `Vehicle.java` | Existing | Stores vehicle information such as ID, brand, model, year, and starting price. |
| `Bid.java` | Existing | Stores bidder ID, bid amount, and bid timestamp. |
| `Bidder.java` | Existing | Implements Runnable to simulate concurrent bidders. |
| `Auction.java` | Existing | Manages bidding operations, highest bid, bid history, and auction status. |
| `AuctionTimer.java` | Added | Manages the countdown and automatically closes the auction when time expires. |
| `AdminGUI.java` | Added / Modified | Provides the administrator dashboard and auction management functions. |
| `BidderGUI.java` | Added / Modified | Provides the bidder dashboard, manual bidding, and demo bidder controls. |
| `Main.java` | Modified | Initializes the vehicle, auction, countdown timer, and both GUI dashboards. |

**Note:** The four original Java classes (`Vehicle`, `Bid`, `Bidder`, and `Auction`) remain the foundation of the application. The GUI and timer features extend the existing system.

## 4. GUI Application Flow

### 4.1 Application Initialization

When `Main.java` is executed:

1. A vehicle object is created with its details.
2. An Auction object is initialized using the vehicle.
3. An AuctionTimer object is created with a 60-second duration.
4. A separate thread starts the countdown timer.
5. The Admin Dashboard and Bidder Dashboard are displayed.
6. Both dashboards use the same Auction and AuctionTimer objects.

### 4.2 Admin Dashboard

The administrator can:

1. View vehicle information and its image.
2. Monitor the current highest bid.
3. View the highest bidder.
4. Monitor the auction status.
5. View the remaining auction time.
6. Monitor live bidding history.
7. Manually close the auction.

When the administrator closes the auction, the system updates its status to CLOSED and prevents additional bids.

### 4.3 Bidder Dashboard

Bidders can:

1. Enter their bidder ID.
2. Enter their desired bid amount.
3. Click **PLACE BID** to submit a bid.
4. Receive a message indicating whether the bid was accepted or rejected.
5. View the current highest bid and bidder.
6. Monitor the remaining auction time.
7. View the bidding history.

A bid is accepted only when the auction is open and the submitted amount is higher than the current highest bid.

### 4.4 Demo Bidders

The **START DEMO BIDDERS** button simulates multiple bidders using Java threads.

When clicked:

1. Three bidder objects are created.
2. Each bidder is assigned a unique bidder ID.
3. Each bidder runs independently in its own thread.
4. Each bidder attempts to submit five bids.
5. Random delays and bid increments simulate concurrent bidding activity.
6. The Auction class manages access to shared auction data using `ReentrantLock`.

The bidding history is updated automatically on both dashboards.

### 4.5 Auction Closure

The auction can close in two ways:

**Manual Closure**
- The administrator clicks CLOSE AUCTION.
- A confirmation message is displayed.
- Once confirmed, the auction is closed.

**Automatic Closure**
- The countdown timer runs in a separate thread.
- The remaining time decreases every second.
- When the timer reaches zero, the auction closes automatically.

After closure:
- Auction status changes to CLOSED.
- Further bids are rejected.
- The winner is the bidder with the highest accepted bid.
- The final bid amount remains displayed.

## 5. GUI Flow Diagram

```mermaid
flowchart TD
    A([Run Main.java]) --> B[Create Vehicle]
    B --> C[Initialize Auction]
    C --> D[Start Auction Timer]
    D --> E[Display Admin and Bidder Dashboards]

    E --> F[Admin Dashboard]
    E --> G[Bidder Dashboard]

    F --> H[Monitor Auction]
    F --> I[Close Auction Manually]

    G --> J[Enter Bid Details]
    G --> K[Start Demo Bidders]

    J --> L[Submit Bid]
    K --> M[Start Concurrent Bidder Threads]

    L --> N{Auction Open and Bid Higher?}
    M --> N

    N -->|Yes| O[Update Highest Bid and History]
    N -->|No| P[Reject Bid]

    O --> H
    O --> G
    P --> G

    H --> Q{Time Expired or Admin Closes?}
    I --> R[Close Auction]
    Q -->|Yes| R
    Q -->|No| H

    R --> S[Display Final Auction Result]
    S --> T([Auction Ended])
```

## 6. Project Structure

```text
CarAuctionSystem/
│
├── src/
│   ├── images/
│   │   └── camry.png
│   │
│   ├── Vehicle.java
│   ├── Bid.java
│   ├── Bidder.java
│   ├── Auction.java
│   ├── AuctionTimer.java
│   ├── AdminGUI.java
│   ├── BidderGUI.java
│   └── Main.java
│
└── README.md
```

## 7. How to Run the Application

### Requirements

- Java Development Kit (JDK)
- IntelliJ IDEA or another Java IDE
- Java Swing (included in standard JDK)

### Running Instructions

1. Open the project in IntelliJ IDEA.
2. Ensure all Java files are inside the same source directory.
3. Ensure `camry.png` is inside `src/images/`.
4. Verify that all required Java classes are available.
5. Open `Main.java`.
6. Run the `main()` method.
7. Both Admin and Bidder dashboards should appear.

**Important:** Run `Main.java` only. It initializes the complete application.

## 8. Concurrency and Synchronization

The application demonstrates Java concurrency through multiple bidder threads and a separate countdown thread.

The `Bidder` class implements `Runnable`, allowing multiple bidder instances to execute concurrently.

The `Auction` class uses `ReentrantLock` to protect shared auction data during bid submission. This prevents multiple threads from updating the highest bid simultaneously without synchronization.

The countdown operates independently from the GUI, while Swing timers periodically refresh the dashboard components.

## 9. Summary

The Car Auction System has been enhanced from a basic Java auction implementation into a GUI-based application.

The improvements include separate administrator and bidder dashboards, real-time auction information, concurrent demo bidders, a countdown timer, automatic auction closure, and a scrollable bidding history.

The application demonstrates object-oriented programming, multithreading, synchronization, and Java Swing GUI development.
