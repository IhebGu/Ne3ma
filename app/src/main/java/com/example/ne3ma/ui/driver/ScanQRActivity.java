package com.example.ne3ma.ui.driver;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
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
import androidx.lifecycle.ViewModelProvider;

import com.example.ne3ma.R;
import com.example.ne3ma.utils.QRCodeUtil;
import com.example.ne3ma.utils.SessionManager;
import com.example.ne3ma.viewmodel.DriverViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;

/**
 * Activity for scanning QR codes to complete deliveries.
 */
public class ScanQRActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_REQUEST = 102;

    private DriverViewModel viewModel;
    private SessionManager sessionManager;

    private DecoratedBarcodeView barcodeView;
    private TextView tvInstructions, tvResult;
    private ProgressBar progressBar;
    private MaterialCardView cardResult;
    private MaterialButton btnClose;

    private boolean isScanning = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_scan_qr);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(this);
        viewModel = new ViewModelProvider(this).get(DriverViewModel.class);

        initViews();
        observeViewModel();

        // Check camera permission
        if (hasCameraPermission()) {
            startScanning();
        } else {
            requestCameraPermission();
        }
    }

    private void initViews() {
        barcodeView = findViewById(R.id.barcodeView);
        tvInstructions = findViewById(R.id.tvInstructions);
        tvResult = findViewById(R.id.tvResult);
        progressBar = findViewById(R.id.progressBar);
        cardResult = findViewById(R.id.cardResult);
        btnClose = findViewById(R.id.btnClose);

        btnClose.setOnClickListener(v -> finish());

        tvInstructions.setText("Point camera at beneficiary's QR code to complete delivery");
    }

    private void observeViewModel() {
        viewModel.getScanResult().observe(this, result -> {
            if (result != null) {
                showResult(result.success, result.message);
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
    }

    private void startScanning() {
        barcodeView.decodeContinuous(new BarcodeCallback() {
            @Override
            public void barcodeResult(BarcodeResult result) {
                if (result != null && isScanning) {
                    String scannedCode = result.getText();

                    // Validate it's a Ne3ma QR code
                    if (QRCodeUtil.isValidNe3maQRCode(scannedCode)) {
                        isScanning = false;
                        barcodeView.pause();
                        processQRCode(scannedCode);
                    } else {
                        runOnUiThread(() -> {
                            Toast.makeText(ScanQRActivity.this,
                                    "Invalid QR code. Please scan a Ne3ma delivery code.",
                                    Toast.LENGTH_SHORT).show();
                        });
                    }
                }
            }
        });
    }

    private void processQRCode(String qrCode) {
        long driverId = sessionManager.getUserId();
        viewModel.validateAndCompleteDelivery(qrCode, driverId);
    }

    private void showResult(boolean success, String message) {
        cardResult.setVisibility(View.VISIBLE);
        tvResult.setText(message);

        if (success) {
            tvResult.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark));
            cardResult.setCardBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_green_light));
        } else {
            tvResult.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            cardResult.setCardBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_red_light));

            // Allow retry after error
            barcodeView.postDelayed(() -> {
                isScanning = true;
                barcodeView.resume();
                cardResult.setVisibility(View.GONE);
            }, 3000);
        }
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
                startScanning();
            } else {
                Toast.makeText(this, "Camera permission is required to scan QR codes", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hasCameraPermission()) {
            barcodeView.resume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        barcodeView.pause();
    }
}

