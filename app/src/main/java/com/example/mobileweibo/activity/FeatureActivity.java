package com.example.mobileweibo.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;

public class FeatureActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feature);

        String title = getIntent().getStringExtra("title");
        String content = getIntent().getStringExtra("content");
        String action = getIntent().getStringExtra("action");

        TextView titleText = findViewById(R.id.textFeatureTitle);
        TextView contentText = findViewById(R.id.textFeatureContent);
        TextView actionText = findViewById(R.id.textFeatureAction);
        Button backButton = findViewById(R.id.buttonFeatureBack);

        titleText.setText(title == null ? "功能中心" : title);
        contentText.setText(content == null ? "展示对应功能的数据和操作结果。" : content);
        actionText.setText(action == null ? "已接入点击事件，需补充继续扩展。" : action);
        backButton.setOnClickListener(v -> finish());
    }
}
