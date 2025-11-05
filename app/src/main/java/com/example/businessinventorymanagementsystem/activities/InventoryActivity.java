package com.example.businessinventorymanagementsystem.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.businessinventorymanagementsystem.R;
import com.example.businessinventorymanagementsystem.adapters.ProductAdapter;
import com.example.businessinventorymanagementsystem.database.DatabaseHelper;
import com.example.businessinventorymanagementsystem.models.Product;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.List;

public class InventoryActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView rvProducts;
    private ProductAdapter productAdapter;
    private FloatingActionButton fabAddProduct;
    private List<Product> productList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        dbHelper = new DatabaseHelper(this);

        rvProducts = findViewById(R.id.rvProducts);
        fabAddProduct = findViewById(R.id.fabAddProduct);

        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        loadProducts();

        fabAddProduct.setOnClickListener(v -> showAddProductDialog(null));

        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.navigation_inventory);
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.navigation_inventory);

            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();

                if (itemId == R.id.navigation_dashboard) {
                    startActivity(new Intent(this, DashboardActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.navigation_inventory) {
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

    private void loadProducts() {
        productList = dbHelper.getAllProducts();
        productAdapter = new ProductAdapter(productList, new ProductAdapter.OnProductClickListener() {
            @Override
            public void onEditClick(Product product) {
                showAddProductDialog(product);
            }

            @Override
            public void onDeleteClick(Product product) {
                showDeleteConfirmationDialog(product);
            }
        });
        rvProducts.setAdapter(productAdapter);
    }

    private void showAddProductDialog(Product productToEdit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_product, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        TextInputEditText etProductName = dialogView.findViewById(R.id.etProductName);
        TextInputEditText etProductPrice = dialogView.findViewById(R.id.etProductPrice);
        TextInputEditText etProductStock = dialogView.findViewById(R.id.etProductStock);
        Spinner spinnerCategory = dialogView.findViewById(R.id.spinnerCategory);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.product_categories, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        if (productToEdit != null) {
            etProductName.setText(productToEdit.getName());
            etProductPrice.setText(String.valueOf(productToEdit.getPrice()));
            etProductStock.setText(String.valueOf(productToEdit.getStock()));

            String[] categories = getResources().getStringArray(R.array.product_categories);
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(productToEdit.getCategory())) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        }

        btnSave.setOnClickListener(v -> {
            String name = etProductName.getText() != null ? etProductName.getText().toString().trim() : "";
            String priceStr = etProductPrice.getText() != null ? etProductPrice.getText().toString().trim() : "";
            String stockStr = etProductStock.getText() != null ? etProductStock.getText().toString().trim() : "";
            String category = spinnerCategory.getSelectedItem().toString();

            if (name.isEmpty()) {
                etProductName.setError("Product name is required");
                etProductName.requestFocus();
                return;
            }

            if (priceStr.isEmpty()) {
                etProductPrice.setError("Price is required");
                etProductPrice.requestFocus();
                return;
            }

            if (stockStr.isEmpty()) {
                etProductStock.setError("Stock is required");
                etProductStock.requestFocus();
                return;
            }

            double price;
            int stock;

            try {
                price = Double.parseDouble(priceStr);
                if (price < 0) {
                    etProductPrice.setError("Price must be positive");
                    etProductPrice.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                etProductPrice.setError("Invalid price format");
                etProductPrice.requestFocus();
                return;
            }

            try {
                stock = Integer.parseInt(stockStr);
                if (stock < 0) {
                    etProductStock.setError("Stock must be positive");
                    etProductStock.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                etProductStock.setError("Invalid stock format");
                etProductStock.requestFocus();
                return;
            }

            if (productToEdit != null) {

                productToEdit.setName(name);
                productToEdit.setPrice(price);
                productToEdit.setStock(stock);
                productToEdit.setCategory(category);

                int rowsAffected = dbHelper.updateProduct(productToEdit);
                if (rowsAffected > 0) {
                    Toast.makeText(this, "Product updated successfully", Toast.LENGTH_SHORT).show();
                    loadProducts();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Failed to update product", Toast.LENGTH_SHORT).show();
                }
            } else {

                Product newProduct = new Product(name, price, stock, category);
                long id = dbHelper.addProduct(newProduct);

                if (id != -1) {
                    Toast.makeText(this, "Product added successfully", Toast.LENGTH_SHORT).show();
                    loadProducts();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Failed to add product", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showDeleteConfirmationDialog(Product product) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Product")
                .setMessage("Are you sure you want to delete " + product.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteProduct(product.getId());
                    Toast.makeText(this, "Product deleted successfully", Toast.LENGTH_SHORT).show();
                    loadProducts();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
