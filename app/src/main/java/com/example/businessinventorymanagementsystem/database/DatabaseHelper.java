package com.example.businessinventorymanagementsystem.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.businessinventorymanagementsystem.models.Product;
import com.example.businessinventorymanagementsystem.models.Sale;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "InventoryManager.db";
    private static final int DATABASE_VERSION = 1;

    // Products Table
    private static final String TABLE_PRODUCTS = "products";
    private static final String PRODUCT_ID = "id";
    private static final String PRODUCT_NAME = "name";
    private static final String PRODUCT_PRICE = "price";
    private static final String PRODUCT_STOCK = "stock";
    private static final String PRODUCT_CATEGORY = "category";
    private static final String PRODUCT_DATE_ADDED = "date_added";

    // Sales Table
    private static final String TABLE_SALES = "sales";
    private static final String SALE_ID = "id";
    private static final String SALE_PRODUCT_ID = "product_id";
    private static final String SALE_PRODUCT_NAME = "product_name";
    private static final String SALE_QUANTITY = "quantity";
    private static final String SALE_PRICE_PER_UNIT = "price_per_unit";
    private static final String SALE_TOTAL_AMOUNT = "total_amount";
    private static final String SALE_DATE = "sale_date";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Products Table
        String createProductsTable = "CREATE TABLE " + TABLE_PRODUCTS + "("
                + PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + PRODUCT_NAME + " TEXT NOT NULL,"
                + PRODUCT_PRICE + " REAL NOT NULL,"
                + PRODUCT_STOCK + " INTEGER NOT NULL,"
                + PRODUCT_CATEGORY + " TEXT NOT NULL,"
                + PRODUCT_DATE_ADDED + " TEXT NOT NULL"
                + ")";
        db.execSQL(createProductsTable);

        // Create Sales Table
        String createSalesTable = "CREATE TABLE " + TABLE_SALES + "("
                + SALE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + SALE_PRODUCT_ID + " INTEGER NOT NULL,"
                + SALE_PRODUCT_NAME + " TEXT NOT NULL,"
                + SALE_QUANTITY + " INTEGER NOT NULL,"
                + SALE_PRICE_PER_UNIT + " REAL NOT NULL,"
                + SALE_TOTAL_AMOUNT + " REAL NOT NULL,"
                + SALE_DATE + " TEXT NOT NULL,"
                + "FOREIGN KEY(" + SALE_PRODUCT_ID + ") REFERENCES " + TABLE_PRODUCTS + "(" + PRODUCT_ID + ")"
                + ")";
        db.execSQL(createSalesTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SALES);
        onCreate(db);
    }

    // PRODUCT CRUD OPERATIONS

    public long addProduct(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(PRODUCT_NAME, product.getName());
        values.put(PRODUCT_PRICE, product.getPrice());
        values.put(PRODUCT_STOCK, product.getStock());
        values.put(PRODUCT_CATEGORY, product.getCategory());
        values.put(PRODUCT_DATE_ADDED, getCurrentDate());

        long id = db.insert(TABLE_PRODUCTS, null, values);
        db.close();
        return id;
    }

    public Product getProduct(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCTS, null, PRODUCT_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);

        Product product = null;
        if (cursor != null && cursor.moveToFirst()) {
            product = new Product(
                cursor.getInt(cursor.getColumnIndexOrThrow(PRODUCT_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(PRODUCT_NAME)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(PRODUCT_PRICE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(PRODUCT_STOCK)),
                cursor.getString(cursor.getColumnIndexOrThrow(PRODUCT_CATEGORY)),
                cursor.getString(cursor.getColumnIndexOrThrow(PRODUCT_DATE_ADDED))
            );
            cursor.close();
        }
        db.close();
        return product;
    }

    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PRODUCTS + " ORDER BY " + PRODUCT_NAME, null);

        if (cursor.moveToFirst()) {
            do {
                Product product = new Product(
                    cursor.getInt(cursor.getColumnIndexOrThrow(PRODUCT_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(PRODUCT_NAME)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(PRODUCT_PRICE)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(PRODUCT_STOCK)),
                    cursor.getString(cursor.getColumnIndexOrThrow(PRODUCT_CATEGORY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(PRODUCT_DATE_ADDED))
                );
                products.add(product);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return products;
    }

    public int updateProduct(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(PRODUCT_NAME, product.getName());
        values.put(PRODUCT_PRICE, product.getPrice());
        values.put(PRODUCT_STOCK, product.getStock());
        values.put(PRODUCT_CATEGORY, product.getCategory());

        int rowsAffected = db.update(TABLE_PRODUCTS, values, PRODUCT_ID + "=?",
                new String[]{String.valueOf(product.getId())});
        db.close();
        return rowsAffected;
    }

    public void deleteProduct(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PRODUCTS, PRODUCT_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public List<Product> getLowStockProducts() {
        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PRODUCTS + " WHERE " + PRODUCT_STOCK + " < 10", null);

        if (cursor.moveToFirst()) {
            do {
                Product product = new Product(
                    cursor.getInt(cursor.getColumnIndexOrThrow(PRODUCT_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(PRODUCT_NAME)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(PRODUCT_PRICE)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(PRODUCT_STOCK)),
                    cursor.getString(cursor.getColumnIndexOrThrow(PRODUCT_CATEGORY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(PRODUCT_DATE_ADDED))
                );
                products.add(product);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return products;
    }

    // SALES CRUD OPERATIONS

    public long addSale(Sale sale) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(SALE_PRODUCT_ID, sale.getProductId());
        values.put(SALE_PRODUCT_NAME, sale.getProductName());
        values.put(SALE_QUANTITY, sale.getQuantity());
        values.put(SALE_PRICE_PER_UNIT, sale.getPricePerUnit());
        values.put(SALE_TOTAL_AMOUNT, sale.getTotalAmount());
        values.put(SALE_DATE, sale.getSaleDate());

        long id = db.insert(TABLE_SALES, null, values);

        // Update product stock
        if (id != -1) {
            updateProductStock(sale.getProductId(), -sale.getQuantity());
        }

        db.close();
        return id;
    }

    public List<Sale> getAllSales() {
        List<Sale> sales = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_SALES + " ORDER BY " + SALE_DATE + " DESC", null);

        if (cursor.moveToFirst()) {
            do {
                Sale sale = new Sale(
                    cursor.getInt(cursor.getColumnIndexOrThrow(SALE_PRODUCT_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(SALE_PRODUCT_NAME)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(SALE_QUANTITY)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(SALE_PRICE_PER_UNIT)),
                    cursor.getString(cursor.getColumnIndexOrThrow(SALE_DATE))
                );
                sale.setId(cursor.getInt(cursor.getColumnIndexOrThrow(SALE_ID)));
                sale.setTotalAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(SALE_TOTAL_AMOUNT)));
                sales.add(sale);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return sales;
    }

    public List<Sale> getSalesByDate(String startDate, String endDate) {
        List<Sale> sales = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_SALES +
                " WHERE " + SALE_DATE + " BETWEEN ? AND ? ORDER BY " + SALE_DATE + " DESC",
                new String[]{startDate, endDate});

        if (cursor.moveToFirst()) {
            do {
                Sale sale = new Sale(
                    cursor.getInt(cursor.getColumnIndexOrThrow(SALE_PRODUCT_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(SALE_PRODUCT_NAME)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(SALE_QUANTITY)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(SALE_PRICE_PER_UNIT)),
                    cursor.getString(cursor.getColumnIndexOrThrow(SALE_DATE))
                );
                sale.setId(cursor.getInt(cursor.getColumnIndexOrThrow(SALE_ID)));
                sale.setTotalAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(SALE_TOTAL_AMOUNT)));
                sales.add(sale);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return sales;
    }

    // ANALYTICS

    public double getTotalRevenue() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + SALE_TOTAL_AMOUNT + ") FROM " + TABLE_SALES, null);
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    public double getTotalInventoryValue() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + PRODUCT_PRICE + " * " + PRODUCT_STOCK + ") FROM " + TABLE_PRODUCTS, null);
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    public int getTotalProductCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PRODUCTS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    public int getTotalSalesCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_SALES, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    private void updateProductStock(int productId, int quantityChange) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE " + TABLE_PRODUCTS + " SET " + PRODUCT_STOCK + " = " +
                PRODUCT_STOCK + " + ? WHERE " + PRODUCT_ID + " = ?",
                new Object[]{quantityChange, productId});
    }

    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }
}
