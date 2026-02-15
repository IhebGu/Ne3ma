package com.example.ne3ma.ui.auth;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.ne3ma.R;
import com.example.ne3ma.data.local.Ne3maDatabase;
import com.example.ne3ma.data.model.User;
import com.example.ne3ma.data.model.UserRole;
import com.example.ne3ma.ui.beneficiary.BeneficiaryDashboardActivity;
import com.example.ne3ma.ui.donor.DonorDashboardActivity;
import com.example.ne3ma.ui.driver.DriverDashboardActivity;
import com.example.ne3ma.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Login Activity - Users login with username and password.
 * Role is determined from the database (set during registration).
 */
public class LoginActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final String[] REQUIRED_PERMISSIONS = {
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
    };

    private SessionManager sessionManager;

    private TextInputEditText etName, etPassword;
    private MaterialButton btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(this);

        // Check if user is already logged in
        if (sessionManager.isLoggedIn()) {
            UserRole savedRole = sessionManager.getUserRole();
            if (savedRole != null) {
                navigateToDashboard(savedRole);
                return;
            } else {
                sessionManager.logout();
            }
        }

        initViews();
        setupListeners();

        // Request permissions
        if (!hasAllPermissions()) {
            requestPermissions();
        }
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        // Register link
        findViewById(R.id.tvRegisterLink).setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        if (name.isEmpty()) {
            etName.setError("Please enter your username");
            etName.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Please enter your password");
            etPassword.requestFocus();
            return;
        }

        // Authenticate user
        loginUser(name, password);
    }

    private void loginUser(String name, String password) {
        btnLogin.setEnabled(false);
        btnLogin.setText("Loading...");

        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            Ne3maDatabase db = Ne3maDatabase.getDatabase(this);

            // Find user by username and password
            User user = db.userDao().authenticateByNameAndPassword(name, password);

            if (user != null) {
                // Login successful
                sessionManager.createSession(user.getId(), user.getName(), user.getRole());
                sessionManager.saveLocation(user.getLatitude(), user.getLongitude());

                runOnUiThread(() -> {
                    btnLogin.setEnabled(true);
                    btnLogin.setText("Login");
                    Toast.makeText(this, "✅ Welcome back, " + user.getName() + "!", Toast.LENGTH_SHORT).show();
                    navigateToDashboard(user.getRole());
                });
            } else {
                // Check if user exists
                User existingUser = db.userDao().getUserByName(name);

                runOnUiThread(() -> {
                    btnLogin.setEnabled(true);
                    btnLogin.setText("Login");

                    if (existingUser == null) {
                        etName.setError("User not found");
                        Toast.makeText(this, "❌ User not found. Please register first.", Toast.LENGTH_SHORT).show();
                    } else {
                        etPassword.setError("Incorrect password");
                        Toast.makeText(this, "❌ Incorrect password", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void navigateToDashboard(UserRole role) {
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
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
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
        // Permissions handled, continue with app
    }
}
