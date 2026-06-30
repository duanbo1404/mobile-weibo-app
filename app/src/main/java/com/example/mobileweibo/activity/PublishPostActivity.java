package com.example.mobileweibo.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.dao.DraftDao;
import com.example.mobileweibo.dao.PostDao;
import com.example.mobileweibo.model.Draft;

public class PublishPostActivity extends AppCompatActivity {
    private int userId;
    private int draftId;
    private EditText contentEdit;
    private ImageView previewImage;
    private Spinner visibilitySpinner;
    private Button chooseImageButton;
    private Uri selectedImageUri;
    private PostDao postDao;
    private DraftDao draftDao;
    private static final String PREFS_NAME = "publish_draft";
    private static final String KEY_DRAFT = "draft_content";

    private final ActivityResultLauncher<Intent> imagePicker = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        int flags = result.getData().getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION;
                        if (flags != 0) {
                            try {
                                getContentResolver().takePersistableUriPermission(selectedImageUri, flags);
                            } catch (SecurityException ignored) {
                                // Some image providers only grant temporary read access.
                            }
                        }
                        previewImage.setImageURI(selectedImageUri);
                        chooseImageButton.setText("更换图片");
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publish_post);

        userId = getIntent().getIntExtra("userId", -1);
        draftId = getIntent().getIntExtra("draftId", -1);
        postDao = new PostDao(this);
        draftDao = new DraftDao(this);
        contentEdit = findViewById(R.id.editPostContent);
        previewImage = findViewById(R.id.imagePreview);
        visibilitySpinner = findViewById(R.id.spinnerVisibility);
        chooseImageButton = findViewById(R.id.buttonChooseImage);
        Button publishButton = findViewById(R.id.buttonSubmitPost);
        Button cancelButton = findViewById(R.id.buttonCancelPost);

        ArrayAdapter<String> visibilityAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"公开可见", "仅关注者可见", "仅自己可见"});
        visibilityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        visibilitySpinner.setAdapter(visibilityAdapter);
        loadDraft();

        chooseImageButton.setOnClickListener(v -> chooseImage());
        previewImage.setOnClickListener(v -> {
            if (selectedImageUri == null) {
                chooseImage();
            } else {
                openImagePreview(selectedImageUri.toString());
            }
        });
        previewImage.setOnLongClickListener(v -> {
            selectedImageUri = null;
            previewImage.setImageDrawable(null);
            chooseImageButton.setText("选择图片");
            Toast.makeText(this, "已清除图片", Toast.LENGTH_SHORT).show();
            return true;
        });
        publishButton.setOnClickListener(v -> publish());
        cancelButton.setOnClickListener(v -> confirmCancel());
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
        long id = postDao.addPost(userId, content, imagePath, getVisibilityValue());
        if (id > 0) {
            clearDraft();
            if (draftId > 0) {
                draftDao.deleteDraft(draftId, userId);
            }
            Toast.makeText(this, "发布成功，积分 +10", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "发布失败", Toast.LENGTH_SHORT).show();
        }
    }

    private String getVisibilityValue() {
        int position = visibilitySpinner.getSelectedItemPosition();
        if (position == 1) {
            return "followers";
        }
        if (position == 2) {
            return "private";
        }
        return "public";
    }

    private void confirmCancel() {
        String content = contentEdit.getText().toString().trim();
        if (TextUtils.isEmpty(content)) {
            clearDraft();
            finish();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("保存草稿")
                .setMessage("是否将当前内容保存到草稿箱？")
                .setPositiveButton("保存草稿", (dialog, which) -> {
                    saveCurrentDraft(content);
                    finish();
                })
                .setNegativeButton("不保存草稿", (dialog, which) -> {
                    clearDraft();
                    finish();
                })
                .setNeutralButton("继续编辑动态", null)
                .show();
    }

    private void loadDraft() {
        Draft draft = draftId > 0 ? draftDao.getDraftById(draftId, userId) : null;
        if (draft != null) {
            contentEdit.setText(draft.getContent());
            if (!TextUtils.isEmpty(draft.getImagePath())) {
                selectedImageUri = Uri.parse(draft.getImagePath());
                previewImage.setImageURI(selectedImageUri);
                chooseImageButton.setText("更换图片");
            }
            setVisibilitySelection(draft.getVisibility());
            return;
        }
        String legacyDraft = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getString(KEY_DRAFT, "");
        contentEdit.setText(legacyDraft);
    }

    private void saveCurrentDraft(String content) {
        String imagePath = selectedImageUri == null ? "" : selectedImageUri.toString();
        long savedId = draftDao.saveDraft(draftId, userId, content, imagePath, getVisibilityValue());
        if (savedId > 0) {
            draftId = (int) savedId;
            clearLegacyDraft();
            Toast.makeText(this, "草稿已保存", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "草稿保存失败", Toast.LENGTH_SHORT).show();
        }
    }

    private void setVisibilitySelection(String visibility) {
        if ("followers".equals(visibility)) {
            visibilitySpinner.setSelection(1);
        } else if ("private".equals(visibility)) {
            visibilitySpinner.setSelection(2);
        } else {
            visibilitySpinner.setSelection(0);
        }
    }

    private void clearDraft() {
        if (draftId > 0) {
            draftDao.deleteDraft(draftId, userId);
        }
        clearLegacyDraft();
    }

    private void clearLegacyDraft() {
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.remove(KEY_DRAFT);
        editor.apply();
    }

    private void openImagePreview(String imageUri) {
        Intent intent = new Intent(this, ImagePreviewActivity.class);
        intent.putExtra("title", "待发布图片");
        intent.putExtra("imageUri", imageUri);
        startActivity(intent);
    }
}
