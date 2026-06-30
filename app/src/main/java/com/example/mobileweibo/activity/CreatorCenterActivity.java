package com.example.mobileweibo.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.adapter.TextRowAdapter;
import com.example.mobileweibo.dao.DraftDao;
import com.example.mobileweibo.dao.FavoriteDao;
import com.example.mobileweibo.dao.HistoryDao;
import com.example.mobileweibo.dao.PostDao;
import com.example.mobileweibo.dao.UserDao;
import com.example.mobileweibo.model.User;
import com.example.mobileweibo.util.LevelUtil;

import java.util.ArrayList;
import java.util.List;

public class CreatorCenterActivity extends AppCompatActivity {
    private int userId;
    private String role;
    private PostDao postDao;
    private DraftDao draftDao;
    private FavoriteDao favoriteDao;
    private HistoryDao historyDao;
    private UserDao userDao;
    private ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_list);

        userId = getIntent().getIntExtra("userId", -1);
        role = getIntent().getStringExtra("role");
        postDao = new PostDao(this);
        draftDao = new DraftDao(this);
        favoriteDao = new FavoriteDao(this);
        historyDao = new HistoryDao(this);
        userDao = new UserDao(this);

        Button backButton = findViewById(R.id.buttonSimpleBack);
        TextView titleText = findViewById(R.id.textSimpleTitle);
        TextView emptyText = findViewById(R.id.textSimpleEmpty);
        listView = findViewById(R.id.listSimple);

        titleText.setText("创作中心");
        emptyText.setVisibility(TextView.GONE);
        backButton.setOnClickListener(v -> finish());

        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position == 1) {
                openPostList("mine");
            } else if (position == 2) {
                openPostList("likes");
            } else if (position == 5) {
                openDrafts();
            } else if (position == 6) {
                openPostList("history");
            }
        });
        bindRows();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bindRows();
    }

    private void bindRows() {
        if (listView == null) {
            return;
        }
        listView.setAdapter(new TextRowAdapter(this, buildRows(), TextRowAdapter.MODE_MESSAGE));
    }

    private List<TextRowAdapter.Row> buildRows() {
        User user = userDao.getById(userId);
        String level = user == null ? "未知等级" : LevelUtil.levelName(user.getLevel());
        int score = user == null ? 0 : user.getScore();
        List<TextRowAdapter.Row> rows = new ArrayList<>();
        rows.add(new TextRowAdapter.Row("分", "创作积分 " + score, level, ""));
        rows.add(new TextRowAdapter.Row("文", "已发布 " + postDao.getPostCount(userId) + " 条微博", "点击查看我的微博", ""));
        rows.add(new TextRowAdapter.Row("赞", "收到 " + postDao.getReceivedLikeCount(userId) + " 个赞", "点击查看获赞动态", ""));
        rows.add(new TextRowAdapter.Row("评", "收到 " + postDao.getReceivedCommentCount(userId) + " 条评论", "来自你发布的动态", ""));
        rows.add(new TextRowAdapter.Row("转", "收到 " + postDao.getReceivedRepostCount(userId) + " 次转发", "来自你发布的动态", ""));
        rows.add(new TextRowAdapter.Row("草", "草稿 " + draftDao.getDraftCount(userId) + " 条", "点击继续编辑草稿", ""));
        rows.add(new TextRowAdapter.Row("看", "浏览记录 " + historyDao.getHistoryCount(userId) + " 条", "点击查看浏览过的动态", ""));
        rows.add(new TextRowAdapter.Row("藏", "收藏 " + favoriteDao.getFavoriteCount(userId) + " 条", "可在个人页收藏夹查看", ""));
        return rows;
    }

    private void openPostList(String mode) {
        Intent intent = new Intent(this, PostListActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("role", role);
        intent.putExtra("mode", mode);
        startActivity(intent);
    }

    private void openDrafts() {
        Intent intent = new Intent(this, DraftsActivity.class);
        intent.putExtra("userId", userId);
        startActivity(intent);
    }
}
