package com.example.mobileweibo.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.dao.PostDao;

public class PublishPostActivity extends AppCompatActivity {
    private int userId;
    private EditText contentEdit;
    private ImageView previewImage;
    private Uri selectedImageUri;
    private PostDao postDao;

    private final ActivityResultLauncher<Intent> imagePicker = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        int flags = result.getData().getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION;
                        getContentResolver().takePersistableUriPermission(selectedImageUri, flags);
                        previewImage.setImageURI(selectedImageUri);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publish_post);

        userId = getIntent().getIntExtra("userId", -1);
        postDao = new PostDao(this);
        contentEdit = findViewById(R.id.editPostContent);
        previewImage = findViewById(R.id.imagePreview);
        Button chooseImageButton = findViewById(R.id.buttonChooseImage);
        Button publishButton = findViewById(R.id.buttonSubmitPost);
        Button cancelButton = findViewById(R.id.buttonCancelPost);

        chooseImageButton.setOnClickListener(v -> chooseImage());
        publishButton.setOnClickListener(v -> publish());
        cancelButton.setOnClickListener(v -> finish());
    }

    private void chooseImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        imagePicker.launch(intent);
    }

    private void publish() {
        String content = contentEdit.getText().toString().trim();
        if (TextUtils.isEmpty(content)) {
            Toast.makeText(this, "微博内容不能为空", Toast.LENGTH_SHORT).show();
            return;
        }
        String imagePath = selectedImageUri == null ? "" : selectedImageUri.toString();
        long id = postDao.addPost(userId, content, imagePath);
        if (id > 0) {
            Toast.makeText(this, "发布成功，积分 +10", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "发布失败", Toast.LENGTH_SHORT).show();
        }
    }
}
