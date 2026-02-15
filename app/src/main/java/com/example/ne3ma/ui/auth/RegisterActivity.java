package com.example.ne3ma.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.ne3ma.R;
import com.example.ne3ma.data.local.Ne3maDatabase;
import com.example.ne3ma.data.model.User;
import com.example.ne3ma.data.model.UserRole;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Registration Activity - New users create their account here.
 * They choose their role (Donor/Driver/Beneficiary) during registration.
 */
public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etPassword, etConfirmPassword;
    private RadioGroup rgRole;
    private MaterialButton btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupListeners();
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        rgRole = findViewById(R.id.rgRole);
        btnRegister = findViewById(R.id.btnRegister);

        // Login link
        findViewById(R.id.tvLoginLink).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(v -> attemptRegistration());
    }

    private void attemptRegistration() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString().trim() : "";

        // Validate name
        if (name.isEmpty()) {
            etName.setError("Please enter a username");
            etName.requestFocus();
            return;
        }

        if (name.length() < 3) {
            etName.setError("Username must be at least 3 characters");
            etName.requestFocus();
            return;
        }

        // Validate password
        if (password.isEmpty()) {
            etPassword.setError("Please enter a password");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 4) {
            etPassword.setError("Password must be at least 4 characters");
            etPassword.requestFocus();
            return;
        }

        // Validate confirm password
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        // Validate role selection
        int selectedRoleId = rgRole.getCheckedRadioButtonId();
        if (selectedRoleId == -1) {
            Toast.makeText(this, "Please select your role (Donor or Driver)", Toast.LENGTH_SHORT).show();
            return;
        }

        UserRole role;
        if (selectedRoleId == R.id.rbDonor) {
            role = UserRole.DONOR;
        } else {
            role = UserRole.DRIVER;
        }

        // Register user
        registerUser(name, password, role);
    }

    private void registerUser(String name, String password, UserRole role) {
        btnRegister.setEnabled(false);
        btnRegister.setText("Creating account...");

        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            Ne3maDatabase db = Ne3maDatabase.getDatabase(this);

            // Check if username already exists
            User existingUser = db.userDao().getUserByName(name);

            if (existingUser != null) {
                runOnUiThread(() -> {
                    btnRegister.setEnabled(true);
                    btnRegister.setText("Create Account");
                    etName.setError("Username already exists");
                    Toast.makeText(this, "❌ This username is already taken", Toast.LENGTH_SHORT).show();
                });
                return;
            }

            // Create new user with default location (Algiers)
            User newUser = new User(name, role, 36.7525, 3.0420);
            newUser.setPassword(password);

            long userId = db.userDao().insert(newUser);

            runOnUiThread(() -> {
                btnRegister.setEnabled(true);
                btnRegister.setText("Create Account");

                if (userId > 0) {
                    Toast.makeText(this, "✅ Account created successfully! Please login.", Toast.LENGTH_LONG).show();
                    // Navigate to login
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                } else {
                    Toast.makeText(this, "❌ Failed to create account", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}


