package com.example.ne3ma.ui.driver;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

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
import com.example.ne3ma.viewmodel.DriverViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.Locale;

/**
 * Dashboard for Drivers - shows available deliveries and allows accepting them.
 * Includes FAB for scanning QR codes to confirm deliveries.
 */
public class DriverDashboardActivity extends AppCompatActivity implements OrderListAdapter.OnOrderClickListener {

    private DriverViewModel viewModel;
    private SessionManager sessionManager;

    private TextView tvWelcome, tvPoints, tvAvailableOrders;
    private RecyclerView rvOrders;
    private ProgressBar progressBar;
    private MaterialButton btnScanQR, btnMyDeliveries;
    private ExtendedFloatingActionButton fabScanToConfirm;
    private ImageButton btnLogout;
    private OrderListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_driver_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(this);
        viewModel = new ViewModelProvider(this).get(DriverViewModel.class);

        initViews();
        setupRecyclerView();
        observeData();

        // Load data
        viewModel.loadDriverPoints(sessionManager.getUserId());
        viewModel.loadAvailableOrdersWithDetails();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvPoints = findViewById(R.id.tvPoints);
        tvAvailableOrders = findViewById(R.id.tvAvailableOrders);
        rvOrders = findViewById(R.id.rvOrders);
        progressBar = findViewById(R.id.progressBar);
        btnScanQR = findViewById(R.id.btnScanQR);
        btnMyDeliveries = findViewById(R.id.btnMyDeliveries);
        fabScanToConfirm = findViewById(R.id.fabScanToConfirm);
        btnLogout = findViewById(R.id.btnLogout);

        tvWelcome.setText("Welcome, " + sessionManager.getUserName() + "!");

        // Scan QR button in header
        btnScanQR.setOnClickListener(v -> openScanQRActivity());

        // FAB Scan to Confirm - main action for delivery confirmation
        fabScanToConfirm.setOnClickListener(v -> openScanQRActivity());

        btnMyDeliveries.setOnClickListener(v -> {
            Toast.makeText(this, "Viewing your accepted deliveries", Toast.LENGTH_SHORT).show();
        });

        // Logout button click
        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void openScanQRActivity() {
        Intent intent = new Intent(this, ScanQRActivity.class);
        startActivity(intent);
    }

    private void setupRecyclerView() {
        adapter = new OrderListAdapter(this);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);
    }

    private void observeData() {
        viewModel.getTotalPoints().observe(this, points -> {
            tvPoints.setText("🏆 " + points + " points");
        });

        viewModel.getAvailableOrders().observe(this, orders -> {
            if (orders != null) {
                adapter.submitList(orders);
                tvAvailableOrders.setText("Available Deliveries: " + orders.size());
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onAcceptClick(DriverViewModel.OrderWithDetails orderDetails) {
        new AlertDialog.Builder(this)
                .setTitle("Accept Delivery")
                .setMessage("Accept this delivery?\n\n" +
                        "📍 Pickup: " + orderDetails.getPickupName() + "\n" +
                        "📦 " + orderDetails.getQuantitySummary() + "\n" +
                        "🏆 Reward: " + orderDetails.order.getRewardPoints() + " points")
                .setPositiveButton("Accept", (dialog, which) -> {
                    acceptOrder(orderDetails);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void acceptOrder(DriverViewModel.OrderWithDetails orderDetails) {
        long driverId = sessionManager.getUserId();
        long orderId = orderDetails.order.getId();

        viewModel.acceptOrder(orderId, driverId, () -> {
            runOnUiThread(() -> {
                Toast.makeText(this, "✅ Delivery accepted!", Toast.LENGTH_SHORT).show();

                // Refresh the list
                viewModel.loadAvailableOrdersWithDetails();

                // Launch navigation to donor (pickup point)
                launchNavigation(orderDetails);
            });
        });
    }

    private void launchNavigation(DriverViewModel.OrderWithDetails orderDetails) {
        if (orderDetails.donation != null) {
            double pickupLat = orderDetails.donation.getPickupLatitude();
            double pickupLon = orderDetails.donation.getPickupLongitude();

            // Open Google Maps with directions to pickup location
            String uri = String.format(Locale.US,
                    "google.navigation:q=%f,%f&mode=d",
                    pickupLat, pickupLon);

            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            mapIntent.setPackage("com.google.android.apps.maps");

            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                // Fallback to browser-based maps
                String webUri = String.format(Locale.US,
                        "https://www.google.com/maps/dir/?api=1&destination=%f,%f&travelmode=driving",
                        pickupLat, pickupLon);
                Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(webUri));
                startActivity(webIntent);
            }
        }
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
        // Refresh data
        viewModel.loadDriverPoints(sessionManager.getUserId());
        viewModel.loadAvailableOrdersWithDetails();
    }
}

