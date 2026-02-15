package com.example.ne3ma.ui.beneficiary;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.ne3ma.R;
import com.example.ne3ma.utils.QRCodeUtil;
import com.google.android.material.button.MaterialButton;

/**
 * Activity for displaying QR code that driver needs to scan.
 * The QR code is shown to the driver to complete the delivery.
 */
public class ShowQRActivity extends AppCompatActivity {

    private ImageView ivQRCode;
    private TextView tvInstructions, tvQRCodeValue;
    private MaterialButton btnClose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_show_qr);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        displayQRCode();
    }

    private void initViews() {
        ivQRCode = findViewById(R.id.ivQRCode);
        tvInstructions = findViewById(R.id.tvInstructions);
        tvQRCodeValue = findViewById(R.id.tvQRCodeValue);
        btnClose = findViewById(R.id.btnClose);

        btnClose.setOnClickListener(v -> finish());

        tvInstructions.setText("Show this QR code to the driver to confirm delivery");
    }

    private void displayQRCode() {
        String qrCode = getIntent().getStringExtra("QR_CODE");
        long orderId = getIntent().getLongExtra("ORDER_ID", -1);

        if (qrCode != null) {
            // Generate QR code bitmap
            Bitmap qrBitmap = QRCodeUtil.generateQRCode(qrCode, 512);
            if (qrBitmap != null) {
                ivQRCode.setImageBitmap(qrBitmap);
            }

            // Show QR code value (for reference)
            tvQRCodeValue.setText("Code: " + qrCode);
        } else {
            tvInstructions.setText("Error: No QR code available for this order");
        }
    }
}

