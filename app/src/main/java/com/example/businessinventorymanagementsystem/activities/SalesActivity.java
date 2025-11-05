package com.example.businessinventorymanagementsystem.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.businessinventorymanagementsystem.R;
import com.example.businessinventorymanagementsystem.adapters.SaleAdapter;
import com.example.businessinventorymanagementsystem.database.DatabaseHelper;
import com.example.businessinventorymanagementsystem.models.Product;
import com.example.businessinventorymanagementsystem.models.Sale;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SalesActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView rvSales;
    private SaleAdapter saleAdapter;
    private FloatingActionButton fabRecordSale;
    private List<Sale> salesList;
    private List<Product> productList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales);

        dbHelper = new DatabaseHelper(this);

        rvSales = findViewById(R.id.rvSales);
        fabRecordSale = findViewById(R.id.fabRecordSale);

        rvSales.setLayoutManager(new LinearLayoutManager(this));
        loadSales();

        fabRecordSale.setOnClickListener(v -> showRecordSaleDialog());

        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSales();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.navigation_sales);
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.navigation_sales);

            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();

                if (itemId == R.id.navigation_dashboard) {
                    startActivity(new Intent(this, DashboardActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.navigation_inventory) {
                    startActivity(new Intent(this, InventoryActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.navigation_sales) {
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

    private void loadSales() {
        salesList = dbHelper.getAllSales();
        saleAdapter = new SaleAdapter(salesList);
        rvSales.setAdapter(saleAdapter);
    }

    private void showRecordSaleDialog() {

        productList = dbHelper.getAllProducts();

        if (productList.isEmpty()) {
            Toast.makeText(this, "No products available. Please add products first.", Toast.LENGTH_LONG).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_sale, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Initialize dialog views
        Spinner spinnerProduct = dialogView.findViewById(R.id.spinnerProduct);
        TextView tvAvailableStock = dialogView.findViewById(R.id.tvAvailableStock);
        TextInputEditText etQuantity = dialogView.findViewById(R.id.etQuantity);
        TextView tvTotalAmount = dialogView.findViewById(R.id.tvTotalAmount);
        Button btnRecordSale = dialogView.findViewById(R.id.btnRecordSale);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        List<String> productNames = new ArrayList<>();
        for (Product product : productList) {
            productNames.add(product.getName() + " (R" + String.format(Locale.getDefault(), "%.2f", product.getPrice()) + ")");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, productNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProduct.setAdapter(adapter);

        final Product[] selectedProduct = {productList.get(0)};
        final int[] quantity = {0};

        spinnerProduct.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedProduct[0] = productList.get(position);
                tvAvailableStock.setText("Available: " + selectedProduct[0].getStock());
                updateTotal(selectedProduct[0], quantity[0], tvTotalAmount);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        etQuantity.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String qtyStr = s.toString().trim();
                if (!qtyStr.isEmpty()) {
                    try {
                        quantity[0] = Integer.parseInt(qtyStr);
                        updateTotal(selectedProduct[0], quantity[0], tvTotalAmount);
                    } catch (NumberFormatException e) {
                        quantity[0] = 0;
                        updateTotal(selectedProduct[0], 0, tvTotalAmount);
                    }
                } else {
                    quantity[0] = 0;
                    updateTotal(selectedProduct[0], 0, tvTotalAmount);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        tvAvailableStock.setText("Available: " + selectedProduct[0].getStock());

        btnRecordSale.setOnClickListener(v -> {
            String quantityStr = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";

            if (quantityStr.isEmpty()) {
                etQuantity.setError("Quantity is required");
                etQuantity.requestFocus();
                return;
            }

            int saleQuantity;
            try {
                saleQuantity = Integer.parseInt(quantityStr);
                if (saleQuantity <= 0) {
                    etQuantity.setError("Quantity must be greater than 0");
                    etQuantity.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                etQuantity.setError("Invalid quantity format");
                etQuantity.requestFocus();
                return;
            }

            if (saleQuantity > selectedProduct[0].getStock()) {
                etQuantity.setError("Insufficient stock. Available: " + selectedProduct[0].getStock());
                etQuantity.requestFocus();
                Toast.makeText(this, "Cannot sell more than available stock", Toast.LENGTH_SHORT).show();
                return;
            }

            String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            Sale newSale = new Sale(
                    selectedProduct[0].getId(),
                    selectedProduct[0].getName(),
                    saleQuantity,
                    selectedProduct[0].getPrice(),
                    currentDate
            );

             long id = dbHelper.addSale(newSale);

            if (id != -1) {
                Toast.makeText(this, "Sale recorded successfully", Toast.LENGTH_SHORT).show();
                loadSales();
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Failed to record sale", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void updateTotal(Product product, int quantity, TextView tvTotalAmount) {
        if (product != null && quantity > 0) {
            double total = product.getPrice() * quantity;
            tvTotalAmount.setText(String.format(Locale.getDefault(), "Total: R%.2f", total));
        } else {
            tvTotalAmount.setText("Total: R0.00");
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
