package com.example.ne3ma.ui.driver;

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
import com.example.ne3ma.utils.DistanceUtil;
import com.example.ne3ma.viewmodel.DriverViewModel.OrderWithDetails;

/**
 * Adapter for displaying available orders to drivers.
 */
public class OrderListAdapter extends ListAdapter<OrderWithDetails, OrderListAdapter.OrderViewHolder> {

    private final OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onAcceptClick(OrderWithDetails order);
    }

    private static final DiffUtil.ItemCallback<OrderWithDetails> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<OrderWithDetails>() {
        @Override
        public boolean areItemsTheSame(@NonNull OrderWithDetails oldItem, @NonNull OrderWithDetails newItem) {
            return oldItem.order.getId() == newItem.order.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull OrderWithDetails oldItem, @NonNull OrderWithDetails newItem) {
            return oldItem.order.getStatus() == newItem.order.getStatus();
        }
    };

    public OrderListAdapter(OnOrderClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order_driver, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderWithDetails orderDetails = getItem(position);
        holder.bind(orderDetails, listener);
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvPickupName, tvDescription, tvQuantity, tvDistance, tvPoints, tvEstimatedTime;
        private final TextView tvPriority, tvFamilySize;
        private final Button btnAccept;

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPickupName = itemView.findViewById(R.id.tvPickupName);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvDistance = itemView.findViewById(R.id.tvDistance);
            tvPoints = itemView.findViewById(R.id.tvPoints);
            tvEstimatedTime = itemView.findViewById(R.id.tvEstimatedTime);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            tvFamilySize = itemView.findViewById(R.id.tvFamilySize);
            btnAccept = itemView.findViewById(R.id.btnAccept);
        }

        void bind(OrderWithDetails orderDetails, OnOrderClickListener listener) {
            tvPickupName.setText("📍 " + orderDetails.getPickupName());
            tvDescription.setText(orderDetails.getDescription());
            tvQuantity.setText("📦 " + orderDetails.getQuantitySummary());

            double distance = orderDetails.order.getDistanceKm();
            // Privacy: Show only distance, not exact address
            tvDistance.setText("🚗 " + DistanceUtil.formatDistance(distance));
            tvPoints.setText("🏆 " + orderDetails.order.getRewardPoints() + " points");
            tvEstimatedTime.setText("⏱ ~" + DistanceUtil.getEstimatedTimeDisplay(distance));

            // Show priority and family size
            tvPriority.setText("⚡ " + orderDetails.getPriorityText());
            tvFamilySize.setText("👨‍👩‍👧‍👦 Family: " + orderDetails.getFamilySize() + " members");

            // Change priority color based on urgency
            int priority = orderDetails.getPriority();
            if (priority >= 4) {
                tvPriority.setBackgroundColor(0xFFFFEBEE); // Red tint
                tvPriority.setTextColor(0xFFF44336);
            } else if (priority == 3) {
                tvPriority.setBackgroundColor(0xFFFFF3E0); // Orange tint
                tvPriority.setTextColor(0xFFFF9800);
            } else {
                tvPriority.setBackgroundColor(0xFFE8F5E9); // Green tint
                tvPriority.setTextColor(0xFF4CAF50);
            }

            btnAccept.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAcceptClick(orderDetails);
                }
            });
        }
    }
}

