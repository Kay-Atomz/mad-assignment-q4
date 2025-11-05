# Business Inventory Management System

A comprehensive Android application demonstrating advanced Android development skills with full inventory management, sales tracking, and reporting capabilities.

## Features

### Core Functionality
- **Dashboard**: Real-time analytics with total products, sales count, revenue, and inventory value
- **Inventory Management**: Full CRUD operations for product management
- **Sales Tracking**: Record transactions with automatic stock updates and validation
- **Reports & Analytics**: Generate daily/weekly/monthly reports with interactive charts
- **Low Stock Alerts**: Automatic notifications for products requiring restocking
- **Data Export**: CSV export functionality for products, sales, and comprehensive reports

### Technical Highlights
- **SQLite Database** with robust schema and CRUD operations
- **Material Design 3** UI with consistent theming
- **Bottom Navigation** for seamless navigation between activities
- **RecyclerView** with custom adapters for efficient list display
- **Dialog-based Forms** for data entry with comprehensive validation
- **MPAndroidChart** integration for data visualization
- **Professional Splash Screen** with custom branding
- **Notification System** for low stock alerts

## Project Structure

```
app/src/main/
├── java/com/example/businessinventorymanagementsystem/
│   ├── activities/
│   │   ├── DashboardActivity.java
│   │   ├── InventoryActivity.java
│   │   ├── SalesActivity.java
│   │   └── ReportsActivity.java
│   ├── adapters/
│   │   ├── ProductAdapter.java
│   │   └── SaleAdapter.java
│   ├── database/
│   │   └── DatabaseHelper.java
│   ├── models/
│   │   ├── Product.java
│   │   └── Sale.java
│   ├── utils/
│   │   ├── NotificationHelper.java
│   │   └── ExportHelper.java
│   ├── MainActivity.java
│   └── SplashActivity.java
└── res/
    ├── layout/
    │   ├── activity_splash.xml
    │   ├── activity_main.xml
    │   ├── activity_dashboard.xml
    │   ├── activity_inventory.xml
    │   ├── activity_sales.xml
    │   ├── activity_reports.xml
    │   ├── item_product.xml
    │   ├── item_sale.xml
    │   ├── dialog_add_product.xml
    │   └── dialog_add_sale.xml
    ├── drawable/
    ├── menu/
    ├── values/
    └── xml/
```

## Database Schema

### Products Table
- `id` (INTEGER PRIMARY KEY)
- `name` (TEXT)
- `price` (REAL)
- `stock` (INTEGER)
- `category` (TEXT)
- `date_added` (TEXT)

### Sales Table
- `id` (INTEGER PRIMARY KEY)
- `product_id` (INTEGER, Foreign Key)
- `product_name` (TEXT)
- `quantity` (INTEGER)
- `price_per_unit` (REAL)
- `total_amount` (REAL)
- `sale_date` (TEXT)

## Key Features by Activity

### 1. Dashboard Activity
- **Statistics Cards**: Display total products, sales, revenue, and inventory value
- **Low Stock Monitoring**: Shows products with stock < 10 units
- **Visual Alerts**: Color-coded cards with different metrics
- **Quick Navigation**: Access to inventory management from low stock items

### 2. Inventory Activity
- **Product List**: RecyclerView displaying all products
- **Add Products**: Dialog form with validation
- **Edit Products**: Modify existing product details
- **Delete Products**: Confirmation dialog before deletion
- **Category Selection**: Dropdown with 8 predefined categories
- **Low Stock Warning**: Visual indicators for products needing restock

### 3. Sales Activity
- **Sales History**: Chronological list of all transactions
- **Record Sales**: Dialog form with product selection
- **Stock Validation**: Prevents overselling
- **Real-time Calculation**: Automatic total amount calculation
- **Available Stock Display**: Shows current stock for selected product
- **Automatic Updates**: Stock decrements immediately upon sale

### 4. Reports Activity
- **Report Types**: Daily, Weekly, and Monthly reports
- **Interactive Charts**: Bar charts using MPAndroidChart library
- **Sales Analytics**:
  - Daily: Revenue by product
  - Weekly: Daily revenue breakdown
  - Monthly: Weekly revenue summary
- **Report Summary**: Total sales, items sold, and revenue
- **CSV Export**: Full report export to device storage

## Dependencies

```gradle
// Core Android
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.11.0'
implementation 'androidx.constraintlayout:constraintlayout:2.1.4'

// RecyclerView and CardView
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'androidx.cardview:cardview:1.0.0'

// Chart Library
implementation 'com.github.PhilJay:MPAndroidChart:v3.1.0'
```

## Permissions

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="32" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" android:maxSdkVersion="32" />
```

## Installation & Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/BusinessInventoryManagementSystem.git
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to the cloned repository

3. **Sync Gradle**
   - Android Studio will automatically sync Gradle
   - Wait for dependencies to download

4. **Build and Run**
   - Connect an Android device or start an emulator
   - Click Run (Shift + F10)
   - Select target device

## Minimum Requirements

- **Android SDK**: API 24 (Android 7.0 Nougat)
- **Target SDK**: API 36
- **Compile SDK**: 36
- **Java Version**: 11

## Usage Guide

### Adding a Product
1. Navigate to **Inventory** tab
2. Tap the **+** FAB button
3. Fill in product details:
   - Product Name
   - Price (decimal number)
   - Stock quantity (integer)
   - Category (from dropdown)
4. Tap **Save**

### Recording a Sale
1. Navigate to **Sales** tab
2. Tap the **+** FAB button
3. Select product from dropdown
4. Enter quantity
5. Verify total amount
6. Tap **Record Sale**

### Generating Reports
1. Navigate to **Reports** tab
2. Select report period (Daily/Weekly/Monthly)
3. Tap **Generate Report**
4. View chart and summary
5. Optionally export to CSV

### Exporting Data
1. Go to **Reports** tab
2. Generate desired report
3. Tap **Export Data**
4. File saved to: `/storage/emulated/0/Android/data/com.example.businessinventorymanagementsystem/files/Documents/InventoryExports/`

## Color Scheme

- **Primary**: #1976D2 (Blue)
- **Primary Dark**: #0D47A1 (Dark Blue)
- **Accent**: #FF5722 (Deep Orange)
- **Success**: #4CAF50 (Green)
- **Warning**: #FFC107 (Amber)
- **Error**: #F44336 (Red)

## Product Categories

1. Electronics
2. Clothing
3. Food & Beverage
4. Books
5. Home & Garden
6. Sports
7. Toys
8. Other

## Advanced Features

### Input Validation
- **Required Fields**: All fields must be filled
- **Numeric Validation**: Price and stock accept only numbers
- **Stock Validation**: Prevents overselling during sales
- **Error Messages**: Clear, user-friendly error notifications

### Notifications
- **Low Stock Alerts**: Automatic notifications when stock < 10
- **Notification Channel**: Dedicated channel for inventory alerts
- **Android 8.0+ Support**: Proper notification channel implementation

### Data Analytics
- **Total Revenue**: Sum of all sales
- **Inventory Value**: Total worth of current stock
- **Product Count**: Number of unique products
- **Sales Count**: Total number of transactions
- **Low Stock Detection**: Products requiring restock

### User Experience
- **Confirmation Dialogs**: Before destructive operations
- **Toast Messages**: Success/error feedback
- **Loading States**: User feedback during operations
- **Empty States**: Graceful handling of no data scenarios
- **Smooth Navigation**: No-animation transitions between tabs

## Testing Recommendations

1. **Unit Tests**: Test database operations
2. **UI Tests**: Test user interactions
3. **Integration Tests**: Test activity flows
4. **Edge Cases**:
   - Empty database
   - Low stock scenarios
   - Invalid input handling
   - Large datasets

## Future Enhancements

- [ ] Barcode scanning for products
- [ ] Multiple user accounts with authentication
- [ ] Cloud synchronization
- [ ] Advanced analytics (profit margins, trends)
- [ ] Supplier management
- [ ] Purchase order tracking
- [ ] Multi-currency support
- [ ] Product images
- [ ] Search and filter functionality
- [ ] Backup and restore

## License

This project is created for educational purposes demonstrating advanced Android development skills.

## Author

Created as a comprehensive demonstration of Android development capabilities including:
- Clean architecture
- Material Design implementation
- SQLite database management
- RecyclerView patterns
- Data visualization
- User input validation
- Notification systems
- File I/O operations

## Support

For questions or issues, please create an issue in the GitHub repository.

---

**Note**: This application demonstrates professional Android development practices and can be used as a reference for building similar business applications.
