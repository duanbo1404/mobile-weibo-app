package com.example.mobileweibo.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.adapter.TextRowAdapter;
import com.example.mobileweibo.dao.DraftDao;
import com.example.mobileweibo.model.Draft;

import java.util.ArrayList;
import java.util.List;

public class DraftsActivity extends AppCompatActivity {
    private int userId;
    private DraftDao draftDao;
    private TextView emptyText;
    private ListView listView;
    private final List<Draft> drafts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_list);

        userId = getIntent().getIntExtra("userId", -1);
        draftDao = new DraftDao(this);

        Button backButton = findViewById(R.id.buttonSimpleBack);
        TextView titleText = findViewById(R.id.textSimpleTitle);
        emptyText = findViewById(R.id.textSimpleEmpty);
        listView = findViewById(R.id.listSimple);

        titleText.setText("草稿箱");
        emptyText.setText("还没有草稿，发布时点取消可以保存草稿");
        backButton.setOnClickListener(v -> finish());
        listView.setOnItemClickListener((parent, view, position, id) -> openDraft(drafts.get(position)));
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            confirmDelete(drafts.get(position));
            return true;
        });
        loadDrafts();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDrafts();
    }

    private void loadDrafts() {
        drafts.clear();
        drafts.addAll(draftDao.getDrafts(userId));
        List<TextRowAdapter.Row> rows = new ArrayList<>();
        for (Draft draft : drafts) {
            rows.add(new TextRowAdapter.Row("草", shortText(draft.getContent()),
                    draft.getUpdatedAt() + visibilityText(draft.getVisibility()), ""));
        }
        emptyText.setVisibility(drafts.isEmpty() ? TextView.VISIBLE : TextView.GONE);
        listView.setAdapter(new TextRowAdapter(this, rows, TextRowAdapter.MODE_MESSAGE));
    }

    private String shortText(String content) {
        if (content == null || content.trim().isEmpty()) {
            return "未命名草稿";
        }
        String text = content.replace("\n", " ").trim();
        return text.length() > 18 ? text.substring(0, 18) + "..." : text;
    }

    private String visibilityText(String visibility) {
        if ("followers".equals(visibility)) {
            return " · 关注者可见";
        }
        if ("private".equals(visibility)) {
            return " · 仅自己可见";
        }
        return " · 公开可见";
    }

    private void openDraft(Draft draft) {
        Intent intent = new Intent(this, PublishPostActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("draftId", draft.getId());
        startActivity(intent);
    }

    private void confirmDelete(Draft draft) {
        new AlertDialog.Builder(this)
                .setTitle("删除草稿")
                .setMessage("确定删除这条草稿吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    draftDao.deleteDraft(draft.getId(), userId);
                    Toast.makeText(this, "草稿已删除", Toast.LENGTH_SHORT).show();
                    loadDrafts();
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
