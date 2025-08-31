package com.example.arfathstore.ui.checkout;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.arfathstore.R;
import com.example.arfathstore.model.Order;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.OrderViewHolder> {

    private List<Order> orderList;
    private OnUploadProofListener listener;

    public interface OnUploadProofListener {
        void onUploadProofClick(int orderId, int paymentMethod);
    }

    public OrderHistoryAdapter(List<Order> orderList, OnUploadProofListener listener) {
        this.orderList = orderList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order_history, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

        holder.tvOrderId.setText("Order #" + order.getTransId());
        holder.tvOrderDate.setText("Tanggal: " + order.getTglOrder());
        holder.tvAddress.setText("Alamat: " + order.getAlamatKirim());
        holder.tvCity.setText("Kota: " + order.getKota() + ", " + order.getProvinsi());
        holder.tvSubtotal.setText("Subtotal: " + formatRupiah.format(order.getSubtotal()));
        holder.tvShippingCost.setText("Ongkir: " + formatRupiah.format(order.getOngkir()));
        holder.tvTotalPayment.setText("Total: " + formatRupiah.format(order.getTotalBayar()));
        holder.tvPaymentMethod.setText("Metode: " + (order.getMetodeBayar() == 0 ? "COD" : "Transfer"));
        holder.tvEstimation.setText("Estimasi: " + order.getLamakirim());

        String statusText;
        switch (order.getStatus()) {
            case 0: statusText = "Belum dibayar"; break;
            case 1: statusText = "Diproses"; break;
            case 2: statusText = "Dikirim"; break;
            case 3: statusText = "Selesai"; break;
            default: statusText = "Unknown";
        }
        holder.tvStatus.setText("Status: " + statusText);

        // Show upload button based on status and payment method
        if (order.getStatus() == 0 && order.getMetodeBayar() == 1) {
            // Transfer and unpaid - show upload payment proof
            holder.btnUploadProof.setVisibility(View.VISIBLE);
            holder.btnUploadProof.setText("Upload Bukti Bayar");
            holder.btnUploadProof.setOnClickListener(v ->
                    listener.onUploadProofClick(order.getTransId(), order.getMetodeBayar()));
        } else if (order.getStatus() == 2 && order.getMetodeBayar() == 0) {
            // COD and shipped - show upload delivery proof
            holder.btnUploadProof.setVisibility(View.VISIBLE);
            holder.btnUploadProof.setText("Konfirmasi Diterima");
            holder.btnUploadProof.setOnClickListener(v ->
                    listener.onUploadProofClick(order.getTransId(), order.getMetodeBayar()));
        } else {
            holder.btnUploadProof.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvOrderDate, tvAddress, tvCity, tvSubtotal,
                tvShippingCost, tvTotalPayment, tvPaymentMethod, tvEstimation, tvStatus;
        Button btnUploadProof;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvCity = itemView.findViewById(R.id.tvCity);
            tvSubtotal = itemView.findViewById(R.id.tvSubtotal);
            tvShippingCost = itemView.findViewById(R.id.tvShippingCost);
            tvTotalPayment = itemView.findViewById(R.id.tvTotalPayment);
            tvPaymentMethod = itemView.findViewById(R.id.tvPaymentMethod);
            tvEstimation = itemView.findViewById(R.id.tvEstimation);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnUploadProof = itemView.findViewById(R.id.btnUploadProof);
        }
    }
}