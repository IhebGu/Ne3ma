package com.example.ne3ma.ui.donor;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ne3ma.R;
import com.example.ne3ma.data.model.Donation;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Adapter for displaying donations in a RecyclerView.
 */
public class DonationListAdapter extends ListAdapter<Donation, DonationListAdapter.DonationViewHolder> {

    private static final DiffUtil.ItemCallback<Donation> DIFF_CALLBACK = new DiffUtil.ItemCallback<Donation>() {
        @Override
        public boolean areItemsTheSame(@NonNull Donation oldItem, @NonNull Donation newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Donation oldItem, @NonNull Donation newItem) {
            return oldItem.getDescription().equals(newItem.getDescription()) &&
                   oldItem.getQuantity() == newItem.getQuantity() &&
                   oldItem.isAvailable() == newItem.isAvailable();
        }
    };

    public DonationListAdapter() {
        super(DIFF_CALLBACK);
    }

    @NonNull
    @Override
    public DonationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_donation, parent, false);
        return new DonationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DonationViewHolder holder, int position) {
        Donation donation = getItem(position);
        holder.bind(donation);
    }

    static class DonationViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvDescription, tvQuantity, tvDate, tvStatus, tvImpact;
        private final ImageView ivPhoto;

        DonationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvImpact = itemView.findViewById(R.id.tvImpact);
            ivPhoto = itemView.findViewById(R.id.ivPhoto);
        }

        void bind(Donation donation) {
            tvDescription.setText(donation.getDescription());
            tvQuantity.setText(donation.getQuantity() + " " + donation.getUnit());

            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
            tvDate.setText(sdf.format(new Date(donation.getCreatedAt())));

            tvStatus.setText(donation.isAvailable() ? "Available" : "Matched");
            tvStatus.setTextColor(itemView.getContext().getColor(
                    donation.isAvailable() ? android.R.color.holo_green_dark : android.R.color.holo_blue_dark
            ));

            tvImpact.setText(donation.getImpactMessage());
        }
    }
}

