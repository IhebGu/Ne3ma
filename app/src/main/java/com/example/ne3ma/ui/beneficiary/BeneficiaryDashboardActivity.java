package com.example.ne3ma.ui.beneficiary;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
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
import com.example.ne3ma.data.model.Order;
import com.example.ne3ma.data.model.OrderStatus;
import com.example.ne3ma.ui.auth.LoginActivity;
import com.example.ne3ma.utils.QRCodeUtil;
import com.example.ne3ma.utils.SessionManager;
import com.example.ne3ma.viewmodel.BeneficiaryViewModel;

/**
 * Dashboard for Beneficiaries - shows QR code for delivery verification and incoming deliveries.
 */
public class BeneficiaryDashboardActivity extends AppCompatActivity implements BeneficiaryOrderAdapter.OnOrderClickListener {

    private BeneficiaryViewModel viewModel;
    private SessionManager sessionManager;

    private TextView tvWelcome, tvOrdersCount, tvBeneficiaryId, tvFamilyInfo, tvPriorityInfo;
    private ImageView ivQRCode;
    private RecyclerView rvOrders;
    private ProgressBar progressBar;
    private LinearLayout layoutEmpty;
    private ImageButton btnLogout;
    private BeneficiaryOrderAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_beneficiary_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(this);
        viewModel = new ViewModelProvider(this).get(BeneficiaryViewModel.class);

        initViews();
        setupRecyclerView();
        generateQRCode();
        loadUserInfo();
        observeData();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvOrdersCount = findViewById(R.id.tvOrdersCount);
        tvBeneficiaryId = findViewById(R.id.tvBeneficiaryId);
        tvFamilyInfo = findViewById(R.id.tvFamilyInfo);
        tvPriorityInfo = findViewById(R.id.tvPriorityInfo);
        ivQRCode = findViewById(R.id.ivQRCode);
        rvOrders = findViewById(R.id.rvOrders);
        progressBar = findViewById(R.id.progressBar);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        btnLogout = findViewById(R.id.btnLogout);

        tvWelcome.setText("Welcome, " + sessionManager.getUserName() + "!");
        tvBeneficiaryId.setText("ID: #" + sessionManager.getUserId());

        // Logout button click
        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void loadUserInfo() {
        long userId = sessionManager.getUserId();
        viewModel.loadUserInfo(userId, user -> {
            runOnUiThread(() -> {
                if (user != null) {
                    tvFamilyInfo.setText("👨‍👩‍👧‍👦 Family: " + user.getFamilySize() + " members");
                    tvPriorityInfo.setText("⚡ Priority: " + getPriorityText(user.getPriority()));
                }
            });
        });
    }

    private String getPriorityText(int priority) {
        switch (priority) {
            case 5: return "Very Urgent";
            case 4: return "Urgent";
            case 3: return "High Priority";
            case 2: return "Normal";
            default: return "Low Priority";
        }
    }

    private void setupRecyclerView() {
        adapter = new BeneficiaryOrderAdapter(this);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);
    }

    /**
     * Generate QR Code for the beneficiary.
     * If there's an accepted order, show that order's QR code.
     * Otherwise, show a QR code based on the beneficiary's ID.
     */
    private void generateQRCode() {
        long beneficiaryId = sessionManager.getUserId();

        // First, generate a default QR code for this beneficiary
        String defaultQrContent = "NE3MA-BENEFICIARY-" + beneficiaryId;
        Bitmap defaultQrBitmap = QRCodeUtil.generateQRCode(defaultQrContent, 512);
        if (defaultQrBitmap != null) {
            ivQRCode.setImageBitmap(defaultQrBitmap);
            tvBeneficiaryId.setText("ID: #" + beneficiaryId);
        }

        // Then check for accepted orders and update QR code if found
        viewModel.getOrdersForBeneficiary(beneficiaryId).observe(this, orders -> {
            if (orders != null && !orders.isEmpty()) {
                // Find the first order that is ACCEPTED or PENDING (has a QR code)
                for (Order order : orders) {
                    if (order.getStatus() == OrderStatus.ACCEPTED) {
                        // Show the order's QR code
                        String qrContent = order.getQrCode();
                        if (qrContent != null && !qrContent.isEmpty()) {
                            Bitmap qrBitmap = QRCodeUtil.generateQRCode(qrContent, 512);
                            if (qrBitmap != null) {
                                ivQRCode.setImageBitmap(qrBitmap);
                                tvBeneficiaryId.setText("Order #" + order.getId() + " - Ready for delivery");
                                return;
                            }
                        }
                    }
                }

                // Check for pending orders
                for (Order order : orders) {
                    if (order.getStatus() == OrderStatus.PENDING) {
                        String qrContent = order.getQrCode();
                        if (qrContent != null && !qrContent.isEmpty()) {
                            Bitmap qrBitmap = QRCodeUtil.generateQRCode(qrContent, 512);
                            if (qrBitmap != null) {
                                ivQRCode.setImageBitmap(qrBitmap);
                                tvBeneficiaryId.setText("Order #" + order.getId() + " - Waiting for driver");
                                return;
                            }
                        }
                    }
                }
            }
        });
    }

    private void observeData() {
        long beneficiaryId = sessionManager.getUserId();

        viewModel.getOrdersForBeneficiary(beneficiaryId).observe(this, orders -> {
            if (orders != null) {
                adapter.submitList(orders);
                tvOrdersCount.setText("Your Deliveries: " + orders.size());
                progressBar.setVisibility(View.GONE);

                // Show/hide empty state
                if (orders.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    rvOrders.setVisibility(View.GONE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                    rvOrders.setVisibility(View.VISIBLE);
                }
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onShowQRClick(Order order) {
        // Navigate to ShowQRActivity with order-specific QR code
        Intent intent = new Intent(this, ShowQRActivity.class);
        intent.putExtra("ORDER_ID", order.getId());
        intent.putExtra("QR_CODE", order.getQrCode());
        startActivity(intent);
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
}

