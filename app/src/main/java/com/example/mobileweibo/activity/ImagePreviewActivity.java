package com.example.mobileweibo.activity;

import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;

public class ImagePreviewActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_preview);

        String title = getIntent().getStringExtra("title");
        String imageUri = getIntent().getStringExtra("imageUri");
        TextView titleText = findViewById(R.id.textImagePreviewTitle);
        ImageView imageView = findViewById(R.id.imageFullPreview);
        Button backButton = findViewById(R.id.buttonImagePreviewBack);

        titleText.setText(TextUtils.isEmpty(title) ? "图片预览" : title);
        backButton.setOnClickListener(v -> finish());
        if (TextUtils.isEmpty(imageUri)) {
            Toast.makeText(this, "暂无可预览的图片", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        imageView.setImageURI(Uri.parse(imageUri));
    }
}
