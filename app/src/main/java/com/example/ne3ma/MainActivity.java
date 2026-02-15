package com.example.ne3ma;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.ne3ma.data.local.Ne3maDatabase;
import com.example.ne3ma.data.model.User;
import com.example.ne3ma.data.model.UserRole;
import com.example.ne3ma.ui.beneficiary.BeneficiaryDashboardActivity;
import com.example.ne3ma.ui.donor.DonorDashboardActivity;
import com.example.ne3ma.ui.driver.DriverDashboardActivity;
import com.example.ne3ma.utils.SessionManager;

/**
 * Main entry point - Role Selection Screen
 * Users can choose their role: Donor, Driver, or Beneficiary
 */
public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final String[] REQUIRED_PERMISSIONS = {
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
    };

    private SessionManager sessionManager;
    private Button btnDonor, btnDriver, btnBeneficiary;
    private TextView tvWelcome, tvSubtitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(this);

        // Initialize views
        initViews();

        // Check permissions
        if (!hasAllPermissions()) {
            requestPermissions();
        }

        // Setup click listeners
        setupClickListeners();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        btnDonor = findViewById(R.id.btnDonor);
        btnDriver = findViewById(R.id.btnDriver);
        btnBeneficiary = findViewById(R.id.btnBeneficiary);
    }

    private void setupClickListeners() {
        btnDonor.setOnClickListener(v -> selectRole(UserRole.DONOR));
        btnDriver.setOnClickListener(v -> selectRole(UserRole.DRIVER));
        btnBeneficiary.setOnClickListener(v -> selectRole(UserRole.BENEFICIARY));
    }

    private void selectRole(UserRole role) {
        // For demo purposes, create a mock user or use existing one
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            Ne3maDatabase db = Ne3maDatabase.getDatabase(this);

            // Get mock user based on role
            User user = null;
            switch (role) {
                case DONOR:
                    var donors = db.userDao().getUsersByRole(UserRole.DONOR);
                    if (!donors.isEmpty()) {
                        user = donors.get(0);
                    } else {
                        user = new User("Demo Donor", UserRole.DONOR, 36.7525, 3.0420);
                        long id = db.userDao().insert(user);
                        user.setId(id);
                    }
                    break;
                case DRIVER:
                    var drivers = db.userDao().getUsersByRole(UserRole.DRIVER);
                    if (!drivers.isEmpty()) {
                        user = drivers.get(0);
                    } else {
                        user = new User("Demo Driver", UserRole.DRIVER, 36.7550, 3.0500);
                        long id = db.userDao().insert(user);
                        user.setId(id);
                    }
                    break;
                case BENEFICIARY:
                    var beneficiaries = db.userDao().getUsersByRole(UserRole.BENEFICIARY);
                    if (!beneficiaries.isEmpty()) {
                        user = beneficiaries.get(0);
                    } else {
                        user = new User("Demo Beneficiary", UserRole.BENEFICIARY, 36.7538, 3.0588);
                        long id = db.userDao().insert(user);
                        user.setId(id);
                    }
                    break;
            }

            if (user != null) {
                // Save session
                sessionManager.createSession(user.getId(), user.getName(), role);
                sessionManager.saveLocation(user.getLatitude(), user.getLongitude());

                // Navigate to appropriate dashboard
                final User finalUser = user;
                runOnUiThread(() -> navigateToDashboard(role, finalUser.getId()));
            }
        });
    }

    private void navigateToDashboard(UserRole role, long userId) {
        Intent intent;
        switch (role) {
            case DONOR:
                intent = new Intent(this, DonorDashboardActivity.class);
                break;
            case DRIVER:
                intent = new Intent(this, DriverDashboardActivity.class);
                break;
            case BENEFICIARY:
                intent = new Intent(this, BeneficiaryDashboardActivity.class);
                break;
            default:
                return;
        }
        intent.putExtra("USER_ID", userId);
        startActivity(intent);
    }

    private boolean hasAllPermissions() {
        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private void requestPermissions() {
        ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (!allGranted) {
                Toast.makeText(this, "Some permissions are required for full functionality", Toast.LENGTH_LONG).show();
            }
        }
    }
}