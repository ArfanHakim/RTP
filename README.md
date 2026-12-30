# RTP

# Car Auction System

A Java-based car auction application developed using Java Swing. The system allows an administrator to monitor and manage an auction while bidders compete by placing bids. It demonstrates multithreading, lock synchronization, Java parallel streams, and real liveness problems (deadlock, starvation, and livelock) using concurrent demo bidder threads and an automatic auction countdown.

## 1. Project Overview

The Car Auction System provides two graphical user interfaces that share the same `Auction` and `AuctionTimer` instances:

- **Admin Dashboard (`AdminGUI`)** – Monitors live auction data, views bidding history, closes the auction manually, runs parallel stream analysis, and triggers intentional liveness problems using the active demo bidder threads.
- **Bidder Dashboard (`BidderGUI`)** – Allows bidders to submit bids manually or launch 100 concurrent demo bidder threads.

Both dashboards periodically refresh using non-blocking volatile display snapshots so the Swing UI remains responsive even when the real auction locks stall during a liveness demo.

## 2. Key Features

### GUI & Monitoring

- Separate **Admin** and **Bidder** Java Swing dashboards.
- Vehicle information panel with a Toyota Camry image (`src/images/camry.png`).
- Real-time highest bid, highest bidder, auction status, and countdown displays.
- Scrollable live bidding history on both dashboards.
- Live system status badge on `AdminGUI` (`WAITING FOR DEMO`, `DEMO ACTIVE: READY`, `STALLED: DEADLOCK`, `STALLED: STARVATION`, `STALLED: LIVELOCK`).

### Auction & Analysis Features

- 60-second countdown timer (`AuctionTimer`) running in its own thread with automatic closure when time reaches zero.
- Manual auction closure via **CLOSE AUCTION** on `AdminGUI`.
- **100 concurrent demo bidders** (`BIDDER001`–`BIDDER100`) launched from `BidderGUI`:
  - `BIDDER001`–`BIDDER010` run at `Thread.MAX_PRIORITY`.
  - `BIDDER011`–`BIDDER100` run at `Thread.MIN_PRIORITY`.
- **RUN PARALLEL ANALYSIS** button on `AdminGUI` (available even after the auction closes) that executes Java parallel stream calculations and compares sequential vs. parallel performance in the console:
  - Total bid value
  - Average bid amount
  - Bid count per bidder
  - Highest bid
  - Sequential vs. parallel execution time (in nanoseconds)

### Intentional Liveness Problem Triggers

`AdminGUI` includes three separate buttons that stall the **actual auction locks** by reusing the **existing demo bidder threads** (no extra liveness threads are spawned):

- **TRIGGER DEADLOCK** – Enables deadlock mode. The next odd and even demo bidders acquire `activeAuctionLock` and `historyLock` in opposite order using a `CountDownLatch(2)`, causing a permanent deadlock that blocks the remaining demo bidders, manual bids, and `AuctionTimer`.
- **TRIGGER STARVATION** – Switches `activeAuctionLock` from fair (`ReentrantLock(true)`) to unfair (`ReentrantLock(false)`). Existing `MAX_PRIORITY` demo bidders (`BIDDER001`–`BIDDER010`) skip their sleep interval and continuously hold the lock, starving `MIN_PRIORITY` bidders (`BIDDER011`–`BIDDER100`) and delaying manual bids.
- **TRIGGER LIVELOCK** – Existing odd and even demo bidders switch to `tryLock()` on both real locks. When they detect contention, they politely release the lock they hold, yield, and retry repeatedly without placing bids.

All three buttons stay **disabled** until **START DEMO BIDDERS** is clicked in `BidderGUI`.

## 3. Project Files

| File | Status | Description |
|---|---|---|
| `Vehicle.java` | Existing | Stores vehicle ID, brand, model, year, and starting price. |
| `Bid.java` | Existing | Stores bidder ID, bid amount, and bid timestamp. |
| `Bidder.java` | Modified | Implements `Runnable` for demo bidders; switches between normal bidding and `DEADLOCK`, `STARVATION`, or `LIVELOCK` behavior on mode change. |
| `Auction.java` | Modified | Manages shared auction state with two real locks (`activeAuctionLock` + `historyLock`), unfair lock mode, non-blocking UI snapshot getters, parallel stream analytics, and liveness mode triggers. |
| `AuctionTimer.java` | Existing | Runs a 60-second countdown thread and automatically closes the auction when time expires. |
| `AdminGUI.java` | Modified | Admin dashboard with vehicle details, live history, **CLOSE AUCTION**, **RUN PARALLEL ANALYSIS**, status badge, and gated liveness trigger buttons. |
| `BidderGUI.java` | Modified | Bidder dashboard with manual bidding (background worker thread), **START DEMO BIDDERS** (100 threads), and non-blocking dashboard updates. |
| `Main.java` | Existing | Entry point that initializes the vehicle, auction, timer thread, and both dashboards. |


## 4. Application Flow

### 4.1 Initialization

When `Main.java` runs:

1. A `Vehicle` object (`Toyota Camry`, 2022, starting price RM 50,000.00) is created.
2. An `Auction` object is initialized with both real locks (`fairAuctionLock` active by default, plus `historyLock`).
3. An `AuctionTimer` starts a 60-second countdown in a separate thread.
4. Both `AdminGUI` and `BidderGUI` open, sharing the same `Auction` and `AuctionTimer` objects.

### 4.2 Admin Dashboard

The administrator can:

1. View vehicle details, image, highest bid, highest bidder, auction status, and time remaining.
2. Monitor the scrollable live bidding history.
3. Click **CLOSE AUCTION** to manually close the auction (executed on a background thread so a deadlocked lock does not freeze the window).
4. Click **RUN PARALLEL ANALYSIS** to print parallel stream statistics and sequential-vs-parallel timing to the console.
5. Once demo bidders are running in `BidderGUI`, click **TRIGGER DEADLOCK**, **TRIGGER STARVATION**, or **TRIGGER LIVELOCK** to stall the live auction using those existing bidder threads.

### 4.3 Bidder Dashboard

Bidders can:

1. Enter a Bidder ID and Bid Amount (RM) and click **PLACE BID** (submitted on a background thread so lock stalls report waiting state instead of freezing the UI).
2. Click **START DEMO BIDDERS** to start 100 concurrent `Bidder` daemon threads (`BIDDER001`–`BIDDER010` at `MAX_PRIORITY`, `BIDDER011`–`BIDDER100` at `MIN_PRIORITY`), which sets `demoRunning = true` and unlocks the liveness buttons on `AdminGUI`.
3. View real-time highest bid, leader, status (`OPEN`, `STALLED (<ISSUE>)`, or `CLOSED`), countdown, and bidding history.

### 4.4 Auction Closure

The auction closes in either of two ways:

- **Manual Closure** – Admin clicks **CLOSE AUCTION** and confirms.
- **Automatic Closure** – `AuctionTimer` reaches `00:00` and calls `auction.closeAuction()`.

Once closed, further bids are rejected, bidder controls are disabled, and the final winner and price remain displayed. *(If a deadlock is active, `closeAuction()` and the timer also stall until the application is restarted.)*

## 5. System Flow Diagram

```mermaid
flowchart TD
    A([Run Main.java]) --> B[Create Vehicle]
    B --> C[Initialize Auction]
    C --> D[Start AuctionTimer Thread]
    D --> E[Display AdminGUI and BidderGUI]

    E --> F[AdminGUI]
    E --> G[BidderGUI]

    G --> H[Place Manual Bid]
    G --> I[Start 100 Demo Bidders]
    I --> J[Set demoRunning = true]
    J --> K[Unlock Liveness Buttons on AdminGUI]

    K --> L{Liveness Trigger Clicked?}
    L -->|None| M[Normal Bidding Loop]
    L -->|Deadlock| N[Opposite Lock Order on Real Locks]
    L -->|Starvation| O[Unfair Lock + MAX_PRIORITY Hogs]
    L -->|Livelock| P[tryLock Conflict + Polite Retry]

    H --> Q{Auction Open and Higher Bid?}
    M --> Q
    Q -->|Yes| R[Update Highest Bid and History]
    Q -->|No| S[Reject Bid]

    N --> T[Auction Stalled - Restart to Reset]
    O --> T
    P --> T

    F --> U[Run Parallel Analysis]
    F --> V[Close Auction Manually]
    D --> W{Timer Reaches 0?}
    V --> X[Close Auction]
    W -->|Yes| X

    X --> Y([Auction Ended])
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

## 7. How to Run

### Requirements

- **Java Development Kit (JDK 9+)** *(required for `Thread.onSpinWait()` in `Auction.java`)*
- IntelliJ IDEA or any Java IDE (or command line `javac` / `java`)
- Java Swing (included in standard JDK)

### Running the Main Application

1. Open the project in IntelliJ IDEA (or your IDE).
2. Ensure all `.java` files are in the same source folder and `camry.png` is at `src/images/camry.png`.
3. Run `Main.java` to open both `AdminGUI` and `BidderGUI`.
4. To test liveness problems:
   - Click **START DEMO BIDDERS** on `BidderGUI` first.
   - Wait for `AdminGUI`'s badge to turn **DEMO ACTIVE: READY**.
   - Click **TRIGGER DEADLOCK**, **TRIGGER STARVATION**, or **TRIGGER LIVELOCK** on `AdminGUI` and watch both the dashboards and the Java console.

## 8. Concurrency & Synchronization Notes

- **Dual real locks:** `Auction` protects price/leader/status with `activeAuctionLock` (fair by default, switched to unfair for starvation) and bid history with `historyLock`. Normal code always acquires locks in the order `activeAuctionLock` → `historyLock`.
- **Timed bid lock:** In normal mode, `placeBid()` uses `tryLock(200 ms)` and rejects the bid if the auction lock is still busy. While a liveness demo is active it uses a blocking `lock()` so the stall remains visible.
- **Non-blocking GUI updates:** `AdminGUI` and `BidderGUI` refresh every 300 ms using `volatile` display snapshot getters (`getDisplayHighestPrice()`, `getDisplayHighestBidder()`, `isDisplayOpen()`, `getDisplayBidHistory()`) so the Swing Event Dispatch Thread (EDT) stays responsive and visibly reports stalled states instead of freezing.
- **Background UI actions:** Manual bidding, closing the auction, and running parallel analysis run on background threads so blocked locks do not lock up the UI.
- **Daemon threads:** Demo bidder threads and the watcher thread are marked as daemon threads so closing the application windows exits cleanly even during a deadlock.
