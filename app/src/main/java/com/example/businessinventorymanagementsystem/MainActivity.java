package com.example.businessinventorymanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.businessinventorymanagementsystem.activities.DashboardActivity;
import com.example.businessinventorymanagementsystem.activities.InventoryActivity;
import com.example.businessinventorymanagementsystem.activities.ReportsActivity;
import com.example.businessinventorymanagementsystem.activities.SalesActivity;
import com.example.businessinventorymanagementsystem.utils.NotificationHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Create notification channel
        NotificationHelper.createNotificationChannel(this);

        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);

        // Set Dashboard as default
        if (savedInstanceState == null) {
            startActivity(new Intent(this, DashboardActivity.class));
        }

        bottomNavigation.setOnItemSelectedListener(item -> {
            Intent intent = null;
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_dashboard) {
                intent = new Intent(this, DashboardActivity.class);
            } else if (itemId == R.id.navigation_inventory) {
                intent = new Intent(this, InventoryActivity.class);
            } else if (itemId == R.id.navigation_sales) {
                intent = new Intent(this, SalesActivity.class);
            } else if (itemId == R.id.navigation_reports) {
                intent = new Intent(this, ReportsActivity.class);
            }

            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.navigation_dashboard);
    }
}