package com.example.mobileweibo.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.adapter.ReportAdapter;
import com.example.mobileweibo.dao.NotificationDao;
import com.example.mobileweibo.dao.PostDao;
import com.example.mobileweibo.dao.ReportDao;
import com.example.mobileweibo.model.Post;
import com.example.mobileweibo.model.ReportBean;

import java.util.ArrayList;
import java.util.List;

public class ReportManageActivity extends AppCompatActivity {
    private int userId;
    private String role;
    private ReportDao reportDao;
    private PostDao postDao;
    private NotificationDao notificationDao;
    private ListView reportList;
    private final List<ReportBean> reports = new ArrayList<>();
    private ReportAdapter adapter;
    private int currentStatus = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_manage);

        userId = getIntent().getIntExtra("userId", -1);
        role = getIntent().getStringExtra("role");
        reportDao = new ReportDao(this);
        postDao = new PostDao(this);
        notificationDao = new NotificationDao(this);

        Button pendingButton = findViewById(R.id.buttonReportPending);
        Button handledButton = findViewById(R.id.buttonReportHandled);
        Button backButton = findViewById(R.id.buttonReportBack);
        reportList = findViewById(R.id.listReports);

        adapter = new ReportAdapter(this, reports, new ReportAdapter.OnReportActionListener() {
            @Override
            public void onShield(ReportBean report) {
                confirmShield(report);
            }

            @Override
            public void onReject(ReportBean report) {
                reportDao.updateStatus(report.getId(), 2);
                Toast.makeText(ReportManageActivity.this, "已驳回举报", Toast.LENGTH_SHORT).show();
                loadReports();
            }
        });
        reportList.setAdapter(adapter);
        reportList.setOnItemClickListener((parent, view, position, id) -> {
            ReportBean report = reports.get(position);
            Intent intent = new Intent(this, PostDetailActivity.class);
            intent.putExtra("postId", report.getTargetPostId());
            intent.putExtra("userId", userId);
            intent.putExtra("role", role);
            startActivity(intent);
        });

        pendingButton.setOnClickListener(v -> {
            currentStatus = 0;
            loadReports();
        });
        handledButton.setOnClickListener(v -> {
            currentStatus = -1;
            loadReports();
        });
        backButton.setOnClickListener(v -> finish());
        loadReports();
    }

    private void loadReports() {
        reports.clear();
        reports.addAll(reportDao.getReports(currentStatus));
        adapter.notifyDataSetChanged();
    }

    private void confirmShield(ReportBean report) {
        new AlertDialog.Builder(this)
                .setTitle("屏蔽动态")
                .setMessage("确认该动态违规并下架吗？")
                .setPositiveButton("确认屏蔽", (dialog, which) -> {
                    Post post = postDao.getPostById(report.getTargetPostId());
                    postDao.shieldPost(report.getTargetPostId());
                    reportDao.updateStatus(report.getId(), 1);
                    if (post != null) {
                        notificationDao.addNotification(post.getUserId(), "report", 1,
                                report.getTargetPostId(), "你的动态因举报审核被管理员屏蔽");
                    }
                    Toast.makeText(this, "已屏蔽动态并处理工单", Toast.LENGTH_SHORT).show();
                    loadReports();
                })
                .setNegativeButton("取消屏蔽", null)
                .show();
    }
}
