package com.example.businessinventorymanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.businessinventorymanagementsystem.R;
import com.example.businessinventorymanagementsystem.adapters.ProductAdapter;
import com.example.businessinventorymanagementsystem.database.DatabaseHelper;
import com.example.businessinventorymanagementsystem.models.Product;
import com.example.businessinventorymanagementsystem.utils.NotificationHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView tvTotalProducts, tvTotalSales, tvRevenue, tvInventoryValue, tvLowStockCount;
    private RecyclerView rvLowStockProducts;
    private ProductAdapter lowStockAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        dbHelper = new DatabaseHelper(this);

        tvTotalProducts = findViewById(R.id.tvTotalProducts);
        tvTotalSales = findViewById(R.id.tvTotalSales);
        tvRevenue = findViewById(R.id.tvRevenue);
        tvInventoryValue = findViewById(R.id.tvInventoryValue);
        tvLowStockCount = findViewById(R.id.tvLowStockCount);
        rvLowStockProducts = findViewById(R.id.rvLowStockProducts);

        rvLowStockProducts.setLayoutManager(new LinearLayoutManager(this));

        setupBottomNavigation();

        loadDashboardData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.navigation_dashboard);
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.navigation_dashboard);

            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();

                if (itemId == R.id.navigation_dashboard) {
                    return true;
                } else if (itemId == R.id.navigation_inventory) {
                    startActivity(new Intent(this, InventoryActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.navigation_sales) {
                    startActivity(new Intent(this, SalesActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.navigation_reports) {
                    startActivity(new Intent(this, ReportsActivity.class));
                    finish();
                    return true;
                }
                return false;
            });
        }
    }

    private void loadDashboardData() {
        int totalProducts = dbHelper.getTotalProductCount();
        int totalSales = dbHelper.getTotalSalesCount();
        double revenue = dbHelper.getTotalRevenue();
        double inventoryValue = dbHelper.getTotalInventoryValue();

        tvTotalProducts.setText(String.valueOf(totalProducts));
        tvTotalSales.setText(String.valueOf(totalSales));
        tvRevenue.setText(String.format(Locale.getDefault(), "R%.2f", revenue));
        tvInventoryValue.setText(String.format(Locale.getDefault(), "R%.2f", inventoryValue));

        List<Product> lowStockProducts = dbHelper.getLowStockProducts();
        tvLowStockCount.setText(lowStockProducts.size() + " items need restocking");

        lowStockAdapter = new ProductAdapter(lowStockProducts, new ProductAdapter.OnProductClickListener() {
            @Override
            public void onEditClick(Product product) {

                startActivity(new Intent(DashboardActivity.this, InventoryActivity.class));
                finish();
            }

            @Override
            public void onDeleteClick(Product product) {

            }
        });
        rvLowStockProducts.setAdapter(lowStockAdapter);

        if (!lowStockProducts.isEmpty()) {
            NotificationHelper.showLowStockNotification(this, lowStockProducts);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
