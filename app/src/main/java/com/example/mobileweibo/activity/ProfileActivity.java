package com.example.mobileweibo.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.adapter.PostAdapter;
import com.example.mobileweibo.dao.PostDao;
import com.example.mobileweibo.dao.UserDao;
import com.example.mobileweibo.model.Post;
import com.example.mobileweibo.model.User;
import com.example.mobileweibo.util.LevelUtil;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {
    private int userId;
    private String role;
    private UserDao userDao;
    private PostDao postDao;
    private TextView infoText;
    private ProgressBar scoreProgress;
    private final List<Post> myPosts = new ArrayList<>();
    private PostAdapter postAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        userId = getIntent().getIntExtra("userId", -1);
        role = getIntent().getStringExtra("role");
        userDao = new UserDao(this);
        postDao = new PostDao(this);

        infoText = findViewById(R.id.textProfileInfo);
        scoreProgress = findViewById(R.id.progressScore);
        ListView postList = findViewById(R.id.listMyPosts);
        Button backButton = findViewById(R.id.buttonProfileBack);
        Button logoutButton = findViewById(R.id.buttonProfileLogout);

        postAdapter = new PostAdapter(this, myPosts, true, new PostAdapter.OnPostActionListener() {
            @Override
            public void onDelete(Post post) {
                confirmDelete(post);
            }

            @Override
            public void onLike(Post post) {
                if (postDao.likePost(post.getId(), userId)) {
                    Toast.makeText(ProfileActivity.this, "点赞成功", Toast.LENGTH_SHORT).show();
                    loadProfile();
                } else {
                    Toast.makeText(ProfileActivity.this, "已经点过赞了", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onRepost(Post post) {
                postDao.repost(post.getId(), userId, "");
                Toast.makeText(ProfileActivity.this, "转发成功", Toast.LENGTH_SHORT).show();
                loadProfile();
            }
        });
        postList.setAdapter(postAdapter);
        postList.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, PostDetailActivity.class);
            intent.putExtra("postId", myPosts.get(position).getId());
            intent.putExtra("userId", userId);
            intent.putExtra("role", role);
            startActivity(intent);
        });

        backButton.setOnClickListener(v -> finish());
        logoutButton.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfile();
    }

    private void loadProfile() {
        User user = userDao.getById(userId);
        if (user == null) {
            Toast.makeText(this, "用户不存在", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        infoText.setText(user.getDisplayName() + "\n账号：" + user.getUsername() +
                "\n角色：" + user.getRole() +
                "\n签名：" + user.getSignature() +
                "\n关注：" + user.getFollowCount() + "  粉丝：" + user.getFanCount() +
                "\n等级：" + LevelUtil.levelName(user.getLevel()) +
                "\n积分：" + user.getScore());
        scoreProgress.setMax(50);
        scoreProgress.setProgress(Math.min(user.getScore(), 50));
        myPosts.clear();
        myPosts.addAll(postDao.getPostsByUser(userId));
        postAdapter.notifyDataSetChanged();
    }

    private void confirmDelete(Post post) {
        new AlertDialog.Builder(this)
                .setTitle("删除我的微博")
                .setMessage("确定删除这条微博吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    postDao.softDeletePost(post.getId());
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                    loadProfile();
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
