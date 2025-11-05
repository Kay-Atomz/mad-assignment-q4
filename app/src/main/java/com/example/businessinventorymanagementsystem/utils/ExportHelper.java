package com.example.businessinventorymanagementsystem.utils;

import android.content.Context;
import android.os.Environment;
import android.util.Log;
import com.example.businessinventorymanagementsystem.models.Product;
import com.example.businessinventorymanagementsystem.models.Sale;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExportHelper {

    private static final String TAG = "ExportHelper";

    public static String exportProductsToCSV(Context context, List<Product> products) {
        try {
            File exportDir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "InventoryExports");
            if (!exportDir.exists()) {
                exportDir.mkdirs();
            }

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File file = new File(exportDir, "products_" + timestamp + ".csv");

            FileWriter writer = new FileWriter(file);
            writer.append("ID,Name,Price,Stock,Category,Date Added\n");

            for (Product product : products) {
                writer.append(String.valueOf(product.getId()))
                        .append(",")
                        .append(product.getName())
                        .append(",")
                        .append(String.valueOf(product.getPrice()))
                        .append(",")
                        .append(String.valueOf(product.getStock()))
                        .append(",")
                        .append(product.getCategory())
                        .append(",")
                        .append(product.getDateAdded())
                        .append("\n");
            }

            writer.flush();
            writer.close();

            Log.d(TAG, "Products exported to: " + file.getAbsolutePath());
            return file.getAbsolutePath();

        } catch (IOException e) {
            Log.e(TAG, "Error exporting products", e);
            return null;
        }
    }

    public static String exportSalesToCSV(Context context, List<Sale> sales) {
        try {
            File exportDir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "InventoryExports");
            if (!exportDir.exists()) {
                exportDir.mkdirs();
            }

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File file = new File(exportDir, "sales_" + timestamp + ".csv");

            FileWriter writer = new FileWriter(file);
            writer.append("ID,Product Name,Quantity,Price Per Unit,Total Amount,Sale Date\n");

            for (Sale sale : sales) {
                writer.append(String.valueOf(sale.getId()))
                        .append(",")
                        .append(sale.getProductName())
                        .append(",")
                        .append(String.valueOf(sale.getQuantity()))
                        .append(",")
                        .append(String.valueOf(sale.getPricePerUnit()))
                        .append(",")
                        .append(String.valueOf(sale.getTotalAmount()))
                        .append(",")
                        .append(sale.getSaleDate())
                        .append("\n");
            }

            writer.flush();
            writer.close();

            Log.d(TAG, "Sales exported to: " + file.getAbsolutePath());
            return file.getAbsolutePath();

        } catch (IOException e) {
            Log.e(TAG, "Error exporting sales", e);
            return null;
        }
    }

    public static String exportFullReport(Context context, List<Product> products, List<Sale> sales,
                                         double totalRevenue, double inventoryValue) {
        try {
            File exportDir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "InventoryExports");
            if (!exportDir.exists()) {
                exportDir.mkdirs();
            }

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File file = new File(exportDir, "full_report_" + timestamp + ".csv");

            FileWriter writer = new FileWriter(file);

            // Summary
            writer.append("INVENTORY MANAGEMENT SYSTEM REPORT\n");
            writer.append("Generated on: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()) + "\n\n");
            writer.append("SUMMARY\n");
            writer.append("Total Products,").append(String.valueOf(products.size())).append("\n");
            writer.append("Total Sales,").append(String.valueOf(sales.size())).append("\n");
            writer.append("Total Revenue,$").append(String.format("%.2f", totalRevenue)).append("\n");
            writer.append("Inventory Value,$").append(String.format("%.2f", inventoryValue)).append("\n\n");

            // Products
            writer.append("PRODUCTS\n");
            writer.append("ID,Name,Price,Stock,Category,Date Added\n");
            for (Product product : products) {
                writer.append(String.valueOf(product.getId()))
                        .append(",")
                        .append(product.getName())
                        .append(",")
                        .append(String.valueOf(product.getPrice()))
                        .append(",")
                        .append(String.valueOf(product.getStock()))
                        .append(",")
                        .append(product.getCategory())
                        .append(",")
                        .append(product.getDateAdded())
                        .append("\n");
            }

            writer.append("\n");

            // Sales
            writer.append("SALES\n");
            writer.append("ID,Product Name,Quantity,Price Per Unit,Total Amount,Sale Date\n");
            for (Sale sale : sales) {
                writer.append(String.valueOf(sale.getId()))
                        .append(",")
                        .append(sale.getProductName())
                        .append(",")
                        .append(String.valueOf(sale.getQuantity()))
                        .append(",")
                        .append(String.valueOf(sale.getPricePerUnit()))
                        .append(",")
                        .append(String.valueOf(sale.getTotalAmount()))
                        .append(",")
                        .append(sale.getSaleDate())
                        .append("\n");
            }

            writer.flush();
            writer.close();

            Log.d(TAG, "Full report exported to: " + file.getAbsolutePath());
            return file.getAbsolutePath();

        } catch (IOException e) {
            Log.e(TAG, "Error exporting full report", e);
            return null;
        }
    }
}
