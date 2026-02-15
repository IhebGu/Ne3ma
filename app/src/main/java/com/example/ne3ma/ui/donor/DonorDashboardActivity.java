package com.example.ne3ma.ui.donor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ne3ma.R;
import com.example.ne3ma.ui.auth.LoginActivity;
import com.example.ne3ma.utils.SessionManager;
import com.example.ne3ma.viewmodel.DonorViewModel;

/**
 * Dashboard for Donors - shows their donations and allows adding new ones.
 */
public class DonorDashboardActivity extends AppCompatActivity {

    private DonorViewModel viewModel;
    private SessionManager sessionManager;

    private TextView tvWelcome, tvDonationsCount;
    private Button btnAddDonation;
    private ImageButton btnLogout;
    private RecyclerView rvDonations;
    private DonationListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_donor_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(this);
        viewModel = new ViewModelProvider(this).get(DonorViewModel.class);

        initViews();
        setupRecyclerView();
        observeData();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvDonationsCount = findViewById(R.id.tvDonationsCount);
        btnAddDonation = findViewById(R.id.btnAddDonation);
        btnLogout = findViewById(R.id.btnLogout);
        rvDonations = findViewById(R.id.rvDonations);

        tvWelcome.setText("Welcome, " + sessionManager.getUserName() + "!");

        btnAddDonation.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddDonationActivity.class);
            startActivity(intent);
        });

        // Logout button click
        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void setupRecyclerView() {
        adapter = new DonationListAdapter();
        rvDonations.setLayoutManager(new LinearLayoutManager(this));
        rvDonations.setAdapter(adapter);
    }

    private void observeData() {
        long donorId = sessionManager.getUserId();
        viewModel.getDonationsByDonor(donorId).observe(this, donations -> {
            if (donations != null) {
                adapter.submitList(donations);
                tvDonationsCount.setText("Total Donations: " + donations.size());
            }
        });
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logout();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning from AddDonationActivity
    }
}

