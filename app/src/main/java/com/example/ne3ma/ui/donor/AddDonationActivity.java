package com.example.ne3ma.ui.donor;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.ne3ma.R;
import com.example.ne3ma.data.model.Donation;
import com.example.ne3ma.utils.DistanceUtil;
import com.example.ne3ma.utils.DonationUtil;
import com.example.ne3ma.utils.SessionManager;
import com.example.ne3ma.viewmodel.DonorViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.common.util.concurrent.ListenableFuture;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

/**
 * Activity for adding a new donation.
 * Workflow: Input Fields First -> Take Photo -> Calculate Impact -> Submit
 */
public class AddDonationActivity extends AppCompatActivity {

    private static final String TAG = "AddDonationActivity";
    private static final int CAMERA_PERMISSION_REQUEST = 101;

    private DonorViewModel viewModel;
    private SessionManager sessionManager;

    // Camera
    private PreviewView previewView;
    private ImageCapture imageCapture;
    private ImageView ivCapturedPhoto;
    private MaterialButton btnTakePhoto, btnCapturePhoto, btnRetakePhoto;
    private MaterialCardView cardCamera, cardCapturedPhoto;
    private Uri capturedPhotoUri;
    private boolean isCameraActive = false;

    // Input fields
    private TextInputEditText etDescription, etQuantity;
    private AutoCompleteTextView actvUnit;

    // Display
    private TextView tvImpactMessage, tvBeneficiaryCount, tvDistributionDetails, tvMatchingInfo, tvPointsInfo;
    private ProgressBar progressBar;
    private MaterialButton btnCreateDonation;
    private MaterialCardView cardMatching, cardImpact;

    // Matching data
    private double matchedDistance = 0;
    private int estimatedPoints = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_donation);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(this);
        viewModel = new ViewModelProvider(this).get(DonorViewModel.class);

        initViews();
        setupUnitDropdown();
        setupListeners();
        observeViewModel();

        // Find nearest beneficiary for preview
        findNearestBeneficiary();
    }

    private void initViews() {
        // Camera views
        previewView = findViewById(R.id.previewView);
        ivCapturedPhoto = findViewById(R.id.ivCapturedPhoto);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);
        btnCapturePhoto = findViewById(R.id.btnCapturePhoto);
        btnRetakePhoto = findViewById(R.id.btnRetakePhoto);
        cardCamera = findViewById(R.id.cardCamera);
        cardCapturedPhoto = findViewById(R.id.cardCapturedPhoto);

        // Input fields
        etDescription = findViewById(R.id.etDescription);
        etQuantity = findViewById(R.id.etQuantity);
        actvUnit = findViewById(R.id.actvUnit);

        // Display views
        tvImpactMessage = findViewById(R.id.tvImpactMessage);
        tvBeneficiaryCount = findViewById(R.id.tvBeneficiaryCount);
        tvDistributionDetails = findViewById(R.id.tvDistributionDetails);
        tvMatchingInfo = findViewById(R.id.tvMatchingInfo);
        tvPointsInfo = findViewById(R.id.tvPointsInfo);
        progressBar = findViewById(R.id.progressBar);
        btnCreateDonation = findViewById(R.id.btnCreateDonation);
        cardMatching = findViewById(R.id.cardMatching);
        cardImpact = findViewById(R.id.cardImpact);
    }

    private void setupUnitDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                DonationUtil.COMMON_UNITS
        );
        actvUnit.setAdapter(adapter);
        actvUnit.setText(DonationUtil.COMMON_UNITS[0], false);
    }

    private void setupListeners() {
        // Take Photo button - shows camera preview
        btnTakePhoto.setOnClickListener(v -> {
            if (hasCameraPermission()) {
                showCameraPreview();
            } else {
                requestCameraPermission();
            }
        });

        // Capture photo button
        btnCapturePhoto.setOnClickListener(v -> capturePhoto());

        // Retake photo button
        btnRetakePhoto.setOnClickListener(v -> {
            capturedPhotoUri = null;
            cardCapturedPhoto.setVisibility(View.GONE);
            btnTakePhoto.setVisibility(View.VISIBLE);
            btnTakePhoto.setText("📷 Take Photo");
        });

        // Quantity text watcher for real-time impact calculation
        TextWatcher impactWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                calculateDistribution();
            }
        };

        etQuantity.addTextChangedListener(impactWatcher);

        // Create donation button
        btnCreateDonation.setOnClickListener(v -> createDonation());
    }

    private void observeViewModel() {
        viewModel.getDonationResult().observe(this, result -> {
            if (result != null && result.success) {
                Toast.makeText(this,
                        "✅ Donation créée! " + result.orderCount + " familles seront servies. " +
                        "Le chauffeur peut gagner " + result.rewardPoints + " points",
                        Toast.LENGTH_LONG).show();
                finish();
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            btnCreateDonation.setEnabled(!isLoading);
        });
    }

    /**
     * Calculate and display automatic distribution of food among families
     * based on their family size and priority.
     */
    private void calculateDistribution() {
        String quantityStr = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";

        if (!quantityStr.isEmpty()) {
            try {
                int quantity = Integer.parseInt(quantityStr);
                if (quantity <= 0) {
                    tvImpactMessage.setText("🍽️ Enter a valid quantity");
                    tvBeneficiaryCount.setVisibility(View.GONE);
                    tvDistributionDetails.setVisibility(View.GONE);
                    return;
                }

                // Calculate distribution using ViewModel
                viewModel.calculateFoodDistribution(quantity, distribution -> {
                    runOnUiThread(() -> {
                        if (distribution != null && !distribution.isEmpty()) {
                            int totalFamilies = distribution.size();
                            int totalPeople = 0;
                            StringBuilder details = new StringBuilder();

                            for (DonorViewModel.FamilyAllocation alloc : distribution) {
                                totalPeople += alloc.allocatedQuantity;
                                details.append("• ")
                                       .append(alloc.familyName)
                                       .append(" (")
                                       .append(alloc.familySize)
                                       .append(" members, ")
                                       .append(getPriorityText(alloc.priority))
                                       .append("): ")
                                       .append(alloc.allocatedQuantity)
                                       .append(" units\n");
                            }

                            tvImpactMessage.setText("🍽️ Distribution Preview");
                            tvBeneficiaryCount.setText("This donation will help " + totalFamilies +
                                    " families (" + totalPeople + " people served)");
                            tvBeneficiaryCount.setVisibility(View.VISIBLE);
                            tvDistributionDetails.setText(details.toString().trim());
                            tvDistributionDetails.setVisibility(View.VISIBLE);
                        } else {
                            tvImpactMessage.setText("🍽️ No families available");
                            tvBeneficiaryCount.setVisibility(View.GONE);
                            tvDistributionDetails.setVisibility(View.GONE);
                        }
                    });
                });

            } catch (NumberFormatException e) {
                tvImpactMessage.setText("🍽️ Enter a valid number");
                tvBeneficiaryCount.setVisibility(View.GONE);
                tvDistributionDetails.setVisibility(View.GONE);
            }
        } else {
            tvImpactMessage.setText("🍽️ Enter quantity to see distribution");
            tvBeneficiaryCount.setVisibility(View.GONE);
            tvDistributionDetails.setVisibility(View.GONE);
        }
    }

    private void findNearestBeneficiary() {
        double lat = sessionManager.getLatitude();
        double lon = sessionManager.getLongitude();

        viewModel.calculateTotalPointsForDeliveries(lat, lon, (totalPoints, totalDistance) -> {
            runOnUiThread(() -> {
                tvMatchingInfo.setText("📍 Total delivery distance: " + DistanceUtil.formatDistance(totalDistance));
                tvPointsInfo.setText("🏆 Total driver reward: " + totalPoints + " points");
                cardMatching.setVisibility(View.VISIBLE);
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

    private void createDonation() {
        // Validate inputs
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        String quantityStr = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";
        String unit = actvUnit.getText() != null ? actvUnit.getText().toString().trim() : "";

        if (description.isEmpty()) {
            etDescription.setError("Please enter a description");
            etDescription.requestFocus();
            return;
        }

        if (quantityStr.isEmpty()) {
            etQuantity.setError("Please enter a quantity");
            etQuantity.requestFocus();
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr);
            if (quantity <= 0) {
                etQuantity.setError("Quantity must be positive");
                return;
            }
        } catch (NumberFormatException e) {
            etQuantity.setError("Invalid number");
            return;
        }

        if (unit.isEmpty()) {
            Toast.makeText(this, "Please select a unit", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create donation object
        Donation donation = new Donation(sessionManager.getUserId(), description, quantity, unit);
        donation.setPickupLatitude(sessionManager.getLatitude());
        donation.setPickupLongitude(sessionManager.getLongitude());

        if (capturedPhotoUri != null) {
            donation.setPhotoUri(capturedPhotoUri.toString());
        }

        // Set expiry to 24 hours from now (default)
        donation.setExpiryDate(System.currentTimeMillis() + (24 * 60 * 60 * 1000));

        // Create donation with matching
        viewModel.createDonation(donation);
    }

    // ==================== CAMERA METHODS ====================

    private void showCameraPreview() {
        btnTakePhoto.setVisibility(View.GONE);
        cardCamera.setVisibility(View.VISIBLE);
        startCamera();
    }

    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.CAMERA},
                CAMERA_PERMISSION_REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showCameraPreview();
            } else {
                Toast.makeText(this, "Camera permission is required to take photos", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                // Preview
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                // Image capture
                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();

                // Select back camera
                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

                // Unbind all use cases before rebinding
                cameraProvider.unbindAll();

                // Bind use cases to camera
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture);
                isCameraActive = true;

            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Camera initialization failed", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void capturePhoto() {
        if (imageCapture == null) {
            Toast.makeText(this, "Camera not ready", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create output file
        File photoFile = new File(
                getExternalFilesDir("Pictures"),
                "donation_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".jpg"
        );

        ImageCapture.OutputFileOptions outputOptions =
                new ImageCapture.OutputFileOptions.Builder(photoFile).build();

        imageCapture.takePicture(outputOptions, ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageSavedCallback() {
                    @Override
                    public void onImageSaved(@NonNull ImageCapture.OutputFileResults results) {
                        capturedPhotoUri = Uri.fromFile(photoFile);
                        runOnUiThread(() -> {
                            ivCapturedPhoto.setImageURI(capturedPhotoUri);
                            cardCamera.setVisibility(View.GONE);
                            cardCapturedPhoto.setVisibility(View.VISIBLE);
                            btnTakePhoto.setVisibility(View.GONE);
                        });
                        Toast.makeText(AddDonationActivity.this, "📸 Photo captured!", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException exception) {
                        Log.e(TAG, "Photo capture failed: " + exception.getMessage(), exception);
                        Toast.makeText(AddDonationActivity.this, "Failed to capture photo", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isCameraActive) {
            try {
                ProcessCameraProvider.getInstance(this).get().unbindAll();
                isCameraActive = false;
            } catch (Exception e) {
                Log.e(TAG, "Error unbinding camera", e);
            }
        }
    }
}

