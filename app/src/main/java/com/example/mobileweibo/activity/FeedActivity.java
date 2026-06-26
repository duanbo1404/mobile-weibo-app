package com.example.mobileweibo.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.adapter.PostAdapter;
import com.example.mobileweibo.dao.NotificationDao;
import com.example.mobileweibo.dao.PostDao;
import com.example.mobileweibo.dao.TopicDao;
import com.example.mobileweibo.model.NotificationItem;
import com.example.mobileweibo.model.Post;
import com.example.mobileweibo.model.Topic;

import java.util.ArrayList;
import java.util.List;

public class FeedActivity extends AppCompatActivity {
    private int userId;
    private String username;
    private String role;
    private PostDao postDao;
    private TopicDao topicDao;
    private NotificationDao notificationDao;
    private final List<Post> posts = new ArrayList<>();
    private final List<Topic> topics = new ArrayList<>();
    private final List<NotificationItem> notifications = new ArrayList<>();
    private PostAdapter postAdapter;
    private EditText searchEdit;
    private TextView titleText;
    private ListView listView;
    private String mode = "home";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feed);

        userId = getIntent().getIntExtra("userId", -1);
        username = getIntent().getStringExtra("username");
        role = getIntent().getStringExtra("role");
        postDao = new PostDao(this);
        topicDao = new TopicDao(this);
        notificationDao = new NotificationDao(this);

        titleText = findViewById(R.id.textFeedTitle);
        searchEdit = findViewById(R.id.editSearch);
        listView = findViewById(R.id.listPosts);
        Button menuButton = findViewById(R.id.buttonMenu);
        Button searchButton = findViewById(R.id.buttonSearch);
        Button tabHome = findViewById(R.id.tabHome);
        Button tabDiscover = findViewById(R.id.tabDiscover);
        Button tabPublish = findViewById(R.id.tabPublish);
        Button tabMessage = findViewById(R.id.tabMessage);
        Button tabMine = findViewById(R.id.tabMine);

        postAdapter = new PostAdapter(this, posts, isAdmin(), new PostAdapter.OnPostActionListener() {
            @Override
            public void onDelete(Post post) {
                confirmDelete(post);
            }

            @Override
            public void onLike(Post post) {
                likePost(post);
            }

            @Override
            public void onRepost(Post post) {
                showRepostDialog(post);
            }
        });

        menuButton.setOnClickListener(v -> showMenu(menuButton));
        searchButton.setOnClickListener(v -> loadCurrentMode());
        tabHome.setOnClickListener(v -> switchMode("home"));
        tabDiscover.setOnClickListener(v -> switchMode("discover"));
        tabPublish.setOnClickListener(v -> startActivity(new Intent(this, PublishPostActivity.class)
                .putExtra("userId", userId)));
        tabMessage.setOnClickListener(v -> switchMode("message"));
        tabMine.setOnClickListener(v -> openProfile());

        switchMode("home");
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCurrentMode();
    }

    private void switchMode(String newMode) {
        mode = newMode;
        searchEdit.setHint("home".equals(mode) ? "搜索动态、话题或用户" : "搜索话题");
        loadCurrentMode();
    }

    private void loadCurrentMode() {
        if ("discover".equals(mode)) {
            loadDiscover();
        } else if ("message".equals(mode)) {
            loadMessages();
        } else {
            loadPosts();
        }
    }

    private void loadPosts() {
        titleText.setText("关注动态 · " + username + " · 未读 " + notificationDao.getUnreadCount(userId));
        String keyword = searchEdit.getText().toString().trim();
        posts.clear();
        if (TextUtils.isEmpty(keyword)) {
            posts.addAll(postDao.getFollowPosts(userId));
        } else {
            posts.addAll(postDao.searchPosts(keyword));
        }
        listView.setAdapter(postAdapter);
        listView.setOnItemClickListener((parent, view, position, id) -> openDetail(posts.get(position).getId()));
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Post post = posts.get(position);
            if (isAdmin() || post.getUserId() == userId) {
                confirmDelete(post);
                return true;
            }
            return false;
        });
        postAdapter.notifyDataSetChanged();
    }

    private void loadDiscover() {
        titleText.setText("发现 · 热搜广场");
        topics.clear();
        topics.addAll(topicDao.getHotTopics());
        List<String> rows = new ArrayList<>();
        for (int i = 0; i < topics.size(); i++) {
            Topic topic = topics.get(i);
            String prefix = i < 3 ? "🔥 " : "";
            rows.add(prefix + (i + 1) + ". #" + topic.getName() + "#  热度 " + topic.getHeat());
        }
        if (rows.isEmpty()) {
            rows.add("暂无话题，发布动态时输入 #话题# 即可创建");
        }
        listView.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position < topics.size()) {
                searchEdit.setText("#" + topics.get(position).getName() + "#");
                posts.clear();
                posts.addAll(postDao.getPostsByTopic(topics.get(position).getName()));
                titleText.setText("话题 · #" + topics.get(position).getName() + "#");
                listView.setAdapter(postAdapter);
                listView.setOnItemClickListener((p, itemView, postPosition, itemId) ->
                        openDetail(posts.get(postPosition).getId()));
                postAdapter.notifyDataSetChanged();
            }
        });
        listView.setOnItemLongClickListener(null);
    }

    private void loadMessages() {
        titleText.setText("消息提醒");
        notifications.clear();
        notifications.addAll(notificationDao.getNotifications(userId));
        List<String> rows = new ArrayList<>();
        for (NotificationItem item : notifications) {
            String readFlag = item.getIsRead() == 0 ? "● " : "";
            rows.add(readFlag + item.getActorName() + " " + item.getContent() + "\n" + item.getCreatedAt());
        }
        if (rows.isEmpty()) {
            rows.add("暂无点赞、评论、关注或转发通知");
        }
        listView.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position < notifications.size()) {
                NotificationItem item = notifications.get(position);
                notificationDao.markRead(item.getId());
                if (item.getPostId() > 0) {
                    openDetail(item.getPostId());
                } else {
                    loadMessages();
                }
            }
        });
        listView.setOnItemLongClickListener(null);
    }

    private void showMenu(Button anchor) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        popupMenu.inflate(R.menu.menu_feed);
        MenuItem adminItem = popupMenu.getMenu().findItem(R.id.menuAdmin);
        adminItem.setVisible(isAdmin());
        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menuRefresh) {
                searchEdit.setText("");
                loadCurrentMode();
                return true;
            }
            if (id == R.id.menuProfile) {
                openProfile();
                return true;
            }
            if (id == R.id.menuAdmin) {
                startActivity(new Intent(this, AdminActivity.class)
                        .putExtra("userId", userId)
                        .putExtra("role", role));
                return true;
            }
            if (id == R.id.menuLogout) {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    private void openDetail(int postId) {
        Intent intent = new Intent(this, PostDetailActivity.class);
        intent.putExtra("postId", postId);
        intent.putExtra("userId", userId);
        intent.putExtra("role", role);
        startActivity(intent);
    }

    private void openProfile() {
        Intent intent = new Intent(this, ProfileActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("role", role);
        startActivity(intent);
    }

    private void likePost(Post post) {
        if (postDao.likePost(post.getId(), userId)) {
            Toast.makeText(this, "点赞成功", Toast.LENGTH_SHORT).show();
            loadCurrentMode();
        } else {
            Toast.makeText(this, "已经点过赞了", Toast.LENGTH_SHORT).show();
        }
    }

    private void showRepostDialog(Post post) {
        EditText input = new EditText(this);
        input.setHint("说点什么再转发");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(2);
        new AlertDialog.Builder(this)
                .setTitle("转发动态")
                .setView(input)
                .setPositiveButton("转发", (dialog, which) -> {
                    postDao.repost(post.getId(), userId, input.getText().toString().trim());
                    Toast.makeText(this, "转发成功", Toast.LENGTH_SHORT).show();
                    loadCurrentMode();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void confirmDelete(Post post) {
        new AlertDialog.Builder(this)
                .setTitle("删除动态")
                .setMessage("确定删除这条动态吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    postDao.softDeletePost(post.getId());
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                    loadCurrentMode();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private boolean isAdmin() {
        return "admin".equals(role);
    }
}
