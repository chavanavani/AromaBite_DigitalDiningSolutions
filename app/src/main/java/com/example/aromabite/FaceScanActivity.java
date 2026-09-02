package com.example.aromabite;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class FaceScanActivity extends AppCompatActivity {

    ImageView facePreview;
    Button captureBtn;

    Bitmap capturedImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_face_scan);

        facePreview = findViewById(R.id.facePreview);
        captureBtn = findViewById(R.id.captureBtn);

        String table = getIntent().getStringExtra("table");

        captureBtn.setOnClickListener(v -> {

            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(cameraIntent, 1);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK) {

            capturedImage = (Bitmap) data.getExtras().get("data");
            facePreview.setImageBitmap(capturedImage);

            Toast.makeText(this, "Face Captured ✔", Toast.LENGTH_SHORT).show();

            // 👉 Move to next page after capture
            facePreview.postDelayed(() -> {

                Intent intent = new Intent(this, BookingDetailsActivity.class);

                intent.putExtra("table", getIntent().getStringExtra("table"));
                intent.putExtra("photo", capturedImage); // pass image

                startActivity(intent);

            }, 1500);
        }
    }
}