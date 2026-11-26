# ☕ Java Aroma Coffee Shop POS & Management System

A production-ready Java Desktop Point-of-Sale (POS) and Back-Office Management application built with Java Swing and an embedded SQLite database.

---

## 🚀 Quick Start

### Option 1: One-Click Run (Windows)
Double-click [`run.bat`](file:///C:/Users/SLOK/.gemini/antigravity/scratch/coffee-shop-pos/run.bat) to launch immediately.

### Option 2: Recompile and Run (Windows)
Double-click [`build_and_run.bat`](file:///C:/Users/SLOK/.gemini/antigravity/scratch/coffee-shop-pos/build_and_run.bat) or run in terminal:
```powershell
javac -encoding UTF-8 -sourcepath src -cp "lib/*" -d bin src/com/coffeeshop/App.java
java -Dfile.encoding=UTF-8 -cp "bin;lib/*" com.coffeeshop.App
```

---

## 🔑 Demo Login Credentials

The application automatically seeds demo credentials and initial data on first launch:

| Role | Username | Password | Features Accessible |
| :--- | :--- | :--- | :--- |
| **Manager / Admin** | `admin` | `admin123` | Full access: POS Terminal + Back-Office Admin (Stock audit, Restock items, Add new products, Real-time orders feed, Daily & Monthly sales reports). |
| **Customer / Barista** | `customer` | `customer123` | POS Terminal, Menu catalog, Cart ordering, Digital Wallet with ₹500.00 pre-loaded balance, Digital receipt generation. |

*Note: The login screen also features **"Quick Admin"** and **"Quick Customer"** one-click autofill buttons for immediate evaluation.*

---

## 🌟 Key Features

1. **Indian Rupee Currency (₹) Integration:**
   - Centralized currency formatting (`UITheme.CURRENCY = "₹"`, `UITheme.MONEY_FORMAT`).
   - Standardized across menu catalog cards, cart items, billing totals, digital thermal receipts, admin revenue KPIs, and wallet balances.
   - Automatic database migration upgrading previous dollar balances to realistic Rupee prices (e.g. ₹90.00 Espresso, ₹140.00 Cappuccino).

2. **Live Real-Time Order Feed in Admin Dashboard:**
   - Whenever an order is placed from the POS terminal, it **instantly appears on the Admin Panel** via real-time event callbacks (`OrderDAO.OrderListener`) and automatic background sync.
   - Displays exact **Date & Time** timestamp (`yyyy-MM-dd HH:mm:ss`), Customer name, Item summary (e.g. `2x Cappuccino, 1x Croissant`), Tender method, Subtotal, Tax, Total Settled, and Status badge.

3. **Comprehensive Order Details Inspector (`OrderDetailDialog.java`):**
   - Double-click any row in the orders table or click **"View Order Details"** to open a full modal inspector.
   - Displays:
     - Header with Order `#ID`, exact Date & Time, and Status badge.
     - Customer Profile card (Full Name, Username, User ID).
     - Payment & Settlement card (Tender mode, Transaction reference, Timestamp).
     - Item-by-item breakdown table (Item Name, Unit Price in ₹, Quantity, Line Subtotal in ₹).
     - Financial summary box (Subtotal, Tax, Grand Total Settled in ₹).
     - 1-Click printable **Official Digital Thermal Receipt** modal.

4. **Daily & Monthly Orders and Sales Analytics:**
   - Dedicated KPI cards in the Back-Office Admin panel:
     - **Today's Sales & Orders**: Total revenue and count of orders placed today.
     - **This Month's Sales & Orders**: Total revenue and count of orders placed in the current month.
     - **Cumulative Store Revenue**: Lifetime revenue and settled retail tickets.
     - **Average Ticket Size**: Average transaction volume per customer.
   - Period filter segmented buttons: **[ All Orders ]**, **[ Today's Orders ]**, **[ This Month ]**.
   - Dynamic instant search filter: Search by Order #, Customer name, Username, Payment method, or Item name.

5. **POS Terminal & Ordering:**
   - Visual catalog cards for artisan hot coffee, cold brew, teas, and pastries with category filters and search.
   - Live inventory tracking displaying in-stock counts and out-of-stock badges.
   - Interactive cart sidebar with quantity increments `[+]`, decrements `[-]`, and removal.
   - Subtotal, GST tax calculation (5%), and total balance calculation.

6. **Customer Digital Wallet:**
   - Dedicated pre-loaded balance ledger (seeded with ₹500.00).
   - One-click `+ ₹500` top-up button directly in the terminal header.
   - Atomic wallet balance verification and deduction on checkout.

7. **Zero-Configuration Persistence:**
   - Embedded SQLite database (`coffeeshop.db`) with automatic schema creation and data migration.
   - Multi-step atomic checkout transaction with inventory rollback on stock depletion.

---

## 📁 Project Structure

```text
coffee-shop-pos/
├── bin/                          # Compiled bytecode classes
├── lib/                          # Bundled JARs (sqlite-jdbc, flatlaf, slf4j)
├── src/com/coffeeshop/
│   ├── App.java                  # Main application entry point & bootstrap
│   ├── model/                    # Domain POJOs (Order, OrderItem, MenuItem, User, Wallet, etc.)
│   ├── dao/                      # JDBC SQLite DAOs and DatabaseManager
│   ├── service/                  # Business logic (OrderService, AuthService, WalletService, InventoryService)
│   ├── ui/                       # Swing UI Views (LoginFrame, PosTerminalFrame, AdminDashboardFrame, OrderDetailDialog, UITheme, IconFactory)
│   └── util/                     # Security (PasswordUtils), SessionContext
├── build_and_run.bat             # Build and launch script with console
├── run.bat                       # Background launcher without console window
└── README.md                     # Documentation
```
