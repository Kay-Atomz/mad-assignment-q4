package com.example.businessinventorymanagementsystem.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.businessinventorymanagementsystem.R;
import com.example.businessinventorymanagementsystem.models.Sale;
import java.util.List;
import java.util.Locale;

public class SaleAdapter extends RecyclerView.Adapter<SaleAdapter.SaleViewHolder> {

    private List<Sale> sales;

    public SaleAdapter(List<Sale> sales) {
        this.sales = sales;
    }

    @NonNull
    @Override
    public SaleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sale, parent, false);
        return new SaleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SaleViewHolder holder, int position) {
        Sale sale = sales.get(position);
        holder.bind(sale);
    }

    @Override
    public int getItemCount() {
        return sales.size();
    }

    public void updateSales(List<Sale> newSales) {
        this.sales = newSales;
        notifyDataSetChanged();
    }

    static class SaleViewHolder extends RecyclerView.ViewHolder {
        TextView tvSaleProductName, tvSaleQuantity, tvSalePricePerUnit, tvSaleTotalAmount, tvSaleDate;

        SaleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSaleProductName = itemView.findViewById(R.id.tvSaleProductName);
            tvSaleQuantity = itemView.findViewById(R.id.tvSaleQuantity);
            tvSalePricePerUnit = itemView.findViewById(R.id.tvSalePricePerUnit);
            tvSaleTotalAmount = itemView.findViewById(R.id.tvSaleTotalAmount);
            tvSaleDate = itemView.findViewById(R.id.tvSaleDate);
        }

        void bind(Sale sale) {
            tvSaleProductName.setText(sale.getProductName());
            tvSaleQuantity.setText(String.format(Locale.getDefault(), "Qty: %d", sale.getQuantity()));
            tvSalePricePerUnit.setText(String.format(Locale.getDefault(), "R%.2f each", sale.getPricePerUnit()));
            tvSaleTotalAmount.setText(String.format(Locale.getDefault(), "Total: R%.2f", sale.getTotalAmount()));
            tvSaleDate.setText(sale.getSaleDate());
        }
    }
}
