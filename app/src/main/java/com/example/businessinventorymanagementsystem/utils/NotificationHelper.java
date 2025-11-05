package com.example.businessinventorymanagementsystem.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.example.businessinventorymanagementsystem.R;
import com.example.businessinventorymanagementsystem.models.Product;
import java.util.List;

public class NotificationHelper {

    private static final String CHANNEL_ID = "inventory_alerts";
    private static final String CHANNEL_NAME = "Inventory Alerts";
    private static final int NOTIFICATION_ID = 1001;

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Notifications for low stock alerts");

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static void showLowStockNotification(Context context, List<Product> lowStockProducts) {
        if (lowStockProducts == null || lowStockProducts.isEmpty()) {
            return;
        }

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (notificationManager == null) {
            return;
        }

        StringBuilder message = new StringBuilder();
        message.append("You have ").append(lowStockProducts.size()).append(" low stock items:\n");

        for (int i = 0; i < Math.min(lowStockProducts.size(), 3); i++) {
            Product product = lowStockProducts.get(i);
            message.append("- ").append(product.getName())
                    .append(" (").append(product.getStock()).append(" left)\n");
        }

        if (lowStockProducts.size() > 3) {
            message.append("and ").append(lowStockProducts.size() - 3).append(" more...");
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_inventory)
                .setContentTitle("Low Stock Alert")
                .setContentText(lowStockProducts.size() + " items need restocking")
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message.toString()))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        notificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    public static void showSimpleNotification(Context context, String title, String message) {
        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (notificationManager == null) {
            return;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_inventory)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }
}
