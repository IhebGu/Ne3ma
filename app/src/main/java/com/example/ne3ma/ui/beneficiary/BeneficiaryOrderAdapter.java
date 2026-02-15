package com.example.ne3ma.ui.beneficiary;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ne3ma.R;
import com.example.ne3ma.data.model.Order;
import com.example.ne3ma.data.model.OrderStatus;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Adapter for displaying orders to beneficiaries.
 */
public class BeneficiaryOrderAdapter extends ListAdapter<Order, BeneficiaryOrderAdapter.OrderViewHolder> {

    private final OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onShowQRClick(Order order);
    }

    private static final DiffUtil.ItemCallback<Order> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Order>() {
        @Override
        public boolean areItemsTheSame(@NonNull Order oldItem, @NonNull Order newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Order oldItem, @NonNull Order newItem) {
            return oldItem.getStatus() == newItem.getStatus();
        }
    };

    public BeneficiaryOrderAdapter(OnOrderClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order_beneficiary, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = getItem(position);
        holder.bind(order, listener);
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvOrderId, tvStatus, tvDate, tvStatusIcon;
        private final Button btnShowQR;

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatusIcon = itemView.findViewById(R.id.tvStatusIcon);
            btnShowQR = itemView.findViewById(R.id.btnShowQR);
        }

        void bind(Order order, OnOrderClickListener listener) {
            tvOrderId.setText("Order #" + order.getId());

            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
            tvDate.setText(sdf.format(new Date(order.getCreatedAt())));

            // Set status display
            OrderStatus status = order.getStatus();
            String statusText;
            String statusIcon;
            int statusColor;

            switch (status) {
                case PENDING:
                    statusText = "Waiting for driver";
                    statusIcon = "⏳";
                    statusColor = android.R.color.holo_orange_dark;
                    break;
                case ACCEPTED:
                    statusText = "Driver on the way";
                    statusIcon = "🚗";
                    statusColor = android.R.color.holo_blue_dark;
                    break;
                case IN_TRANSIT:
                    statusText = "Arriving soon";
                    statusIcon = "📦";
                    statusColor = android.R.color.holo_blue_light;
                    break;
                case DELIVERED:
                    statusText = "Delivered";
                    statusIcon = "✅";
                    statusColor = android.R.color.holo_green_dark;
                    break;
                default:
                    statusText = "Unknown";
                    statusIcon = "❓";
                    statusColor = android.R.color.darker_gray;
            }

            tvStatus.setText(statusText);
            tvStatusIcon.setText(statusIcon);
            tvStatus.setTextColor(itemView.getContext().getColor(statusColor));

            // Show QR button only for ACCEPTED orders (driver needs to scan on delivery)
            if (status == OrderStatus.ACCEPTED || status == OrderStatus.IN_TRANSIT) {
                btnShowQR.setVisibility(View.VISIBLE);
                btnShowQR.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onShowQRClick(order);
                    }
                });
            } else {
                btnShowQR.setVisibility(View.GONE);
            }
        }
    }
}

