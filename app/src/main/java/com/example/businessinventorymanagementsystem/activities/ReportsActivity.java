package com.example.businessinventorymanagementsystem.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.businessinventorymanagementsystem.R;
import com.example.businessinventorymanagementsystem.database.DatabaseHelper;
import com.example.businessinventorymanagementsystem.models.Product;
import com.example.businessinventorymanagementsystem.models.Sale;
import com.example.businessinventorymanagementsystem.utils.ExportHelper;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReportsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RadioGroup rgReportType;
    private Button btnGenerateReport;
    private Button btnExportReport;
    private BarChart salesChart;
    private TextView tvReportSummary;
    private List<Sale> currentSales;
    private String currentReportType = "Daily";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        dbHelper = new DatabaseHelper(this);

        // Initialize views
        rgReportType = findViewById(R.id.rgReportType);
        btnGenerateReport = findViewById(R.id.btnGenerateReport);
        btnExportReport = findViewById(R.id.btnExportReport);
        salesChart = findViewById(R.id.salesChart);
        tvReportSummary = findViewById(R.id.tvReportSummary);

        // Setup chart
        setupChart();

        // Setup listeners
        btnGenerateReport.setOnClickListener(v -> generateReport());
        btnExportReport.setOnClickListener(v -> exportReport());

        // Setup bottom navigation
        setupBottomNavigation();

        // Generate initial daily report
        generateReport();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Update bottom navigation selection
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.navigation_reports);
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.navigation_reports);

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
                    startActivity(new Intent(this, SalesActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.navigation_reports) {
                    return true;
                }
                return false;
            });
        }
    }

    private void setupChart() {
        salesChart.getDescription().setEnabled(false);
        salesChart.setDrawGridBackground(false);
        salesChart.setDrawBarShadow(false);
        salesChart.setDrawValueAboveBar(true);
        salesChart.setPinchZoom(false);
        salesChart.setScaleEnabled(false);

        XAxis xAxis = salesChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);

        salesChart.getAxisLeft().setAxisMinimum(0f);
        salesChart.getAxisRight().setEnabled(false);
        salesChart.getLegend().setEnabled(false);
    }

    private void generateReport() {
        int selectedId = rgReportType.getCheckedRadioButtonId();

        if (selectedId == R.id.rbDaily) {
            currentReportType = "Daily";
            generateDailyReport();
        } else if (selectedId == R.id.rbWeekly) {
            currentReportType = "Weekly";
            generateWeeklyReport();
        } else if (selectedId == R.id.rbMonthly) {
            currentReportType = "Monthly";
            generateMonthlyReport();
        }
    }

    private void generateDailyReport() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(calendar.getTime());

        currentSales = dbHelper.getSalesByDate(today + " 00:00:00", today + " 23:59:59");

        double totalRevenue = 0;
        int totalItemsSold = 0;
        for (Sale sale : currentSales) {
            totalRevenue += sale.getTotalAmount();
            totalItemsSold += sale.getQuantity();
        }

        String summary = String.format(Locale.getDefault(),
                "Daily Report for %s\n\n" +
                "Total Sales: %d\n" +
                "Total Items Sold: %d\n" +
                "Total Revenue: R%.2f",
                today, currentSales.size(), totalItemsSold, totalRevenue);
        tvReportSummary.setText(summary);

        updateChartByProduct(currentSales);
    }

    private void generateWeeklyReport() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK, calendar.getFirstDayOfWeek());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String startDate = sdf.format(calendar.getTime());

        calendar.add(Calendar.DAY_OF_WEEK, 6);
        String endDate = sdf.format(calendar.getTime());

        currentSales = dbHelper.getSalesByDate(startDate + " 00:00:00", endDate + " 23:59:59");

        double totalRevenue = 0;
        int totalItemsSold = 0;
        for (Sale sale : currentSales) {
            totalRevenue += sale.getTotalAmount();
            totalItemsSold += sale.getQuantity();
        }

        String summary = String.format(Locale.getDefault(),
                "Weekly Report\n%s to %s\n\n" +
                "Total Sales: %d\n" +
                "Total Items Sold: %d\n" +
                "Total Revenue: R%.2f",
                startDate, endDate, currentSales.size(), totalItemsSold, totalRevenue);
        tvReportSummary.setText(summary);

        updateChartByDay(currentSales, 7);
    }

    private void generateMonthlyReport() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        calendar.set(Calendar.DAY_OF_MONTH, 1);
        String startDate = sdf.format(calendar.getTime());

        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        String endDate = sdf.format(calendar.getTime());

        currentSales = dbHelper.getSalesByDate(startDate + " 00:00:00", endDate + " 23:59:59");

        double totalRevenue = 0;
        int totalItemsSold = 0;
        for (Sale sale : currentSales) {
            totalRevenue += sale.getTotalAmount();
            totalItemsSold += sale.getQuantity();
        }

        String monthName = new SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.getTime());
        String summary = String.format(Locale.getDefault(),
                "Monthly Report for %s\n\n" +
                "Total Sales: %d\n" +
                "Total Items Sold: %d\n" +
                "Total Revenue: R%.2f",
                monthName, currentSales.size(), totalItemsSold, totalRevenue);
        tvReportSummary.setText(summary);

        updateChartByWeek(currentSales);
    }

    private void updateChartByProduct(List<Sale> sales) {

        Map<String, Double> productRevenue = new HashMap<>();
        for (Sale sale : sales) {
            String productName = sale.getProductName();
            double revenue = productRevenue.getOrDefault(productName, 0.0);
            productRevenue.put(productName, revenue + sale.getTotalAmount());
        }

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        int index = 0;

        for (Map.Entry<String, Double> entry : productRevenue.entrySet()) {
            entries.add(new BarEntry(index, entry.getValue().floatValue()));
            labels.add(entry.getKey());
            index++;
        }

        if (entries.isEmpty()) {
            entries.add(new BarEntry(0, 0));
            labels.add("No Sales");
        }

        BarDataSet dataSet = new BarDataSet(entries, "Revenue by Product");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.BLACK);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f);

        XAxis xAxis = salesChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setLabelRotationAngle(-45);

        salesChart.setData(barData);
        salesChart.invalidate();
    }

    private void updateChartByDay(List<Sale> sales, int days) {
        Map<String, Double> dailyRevenue = new HashMap<>();

        for (Sale sale : sales) {
            String date = sale.getSaleDate().substring(0, 10); // Extract date part
            double revenue = dailyRevenue.getOrDefault(date, 0.0);
            dailyRevenue.put(date, revenue + sale.getTotalAmount());
        }

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK, calendar.getFirstDayOfWeek());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat labelFormat = new SimpleDateFormat("EEE", Locale.getDefault());

        for (int i = 0; i < days; i++) {
            String date = sdf.format(calendar.getTime());
            String label = labelFormat.format(calendar.getTime());

            double revenue = dailyRevenue.getOrDefault(date, 0.0);
            entries.add(new BarEntry(i, (float) revenue));
            labels.add(label);

            calendar.add(Calendar.DAY_OF_WEEK, 1);
        }

        BarDataSet dataSet = new BarDataSet(entries, "Daily Revenue");
        dataSet.setColors(ColorTemplate.COLORFUL_COLORS);
        dataSet.setValueTextSize(10f);
        dataSet.setValueTextColor(Color.BLACK);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.7f);

        XAxis xAxis = salesChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));

        salesChart.setData(barData);
        salesChart.invalidate();
    }

    private void updateChartByWeek(List<Sale> sales) {
        // Group sales by week
        Map<Integer, Double> weeklyRevenue = new HashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar calendar = Calendar.getInstance();

        for (Sale sale : sales) {
            try {
                calendar.setTime(sdf.parse(sale.getSaleDate().substring(0, 10)));
                int weekOfMonth = calendar.get(Calendar.WEEK_OF_MONTH);
                double revenue = weeklyRevenue.getOrDefault(weekOfMonth, 0.0);
                weeklyRevenue.put(weekOfMonth, revenue + sale.getTotalAmount());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (int i = 1; i <= 5; i++) {
            double revenue = weeklyRevenue.getOrDefault(i, 0.0);
            entries.add(new BarEntry(i - 1, (float) revenue));
            labels.add("Week " + i);
        }

        BarDataSet dataSet = new BarDataSet(entries, "Weekly Revenue");
        dataSet.setColors(ColorTemplate.JOYFUL_COLORS);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.BLACK);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.6f);

        XAxis xAxis = salesChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));

        salesChart.setData(barData);
        salesChart.invalidate();
    }

    private void exportReport() {
        if (currentSales == null) {
            Toast.makeText(this, "Please generate a report first", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Product> products = dbHelper.getAllProducts();
        double totalRevenue = dbHelper.getTotalRevenue();
        double inventoryValue = dbHelper.getTotalInventoryValue();

        String filePath = ExportHelper.exportFullReport(this, products, currentSales, totalRevenue, inventoryValue);

        if (filePath != null) {
            Toast.makeText(this, "Report exported successfully to:\n" + filePath, Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Failed to export report", Toast.LENGTH_SHORT).show();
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
