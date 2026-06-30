package com.example.mobileweibo.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.adapter.CommentAdapter;
import com.example.mobileweibo.adapter.PostAdapter;
import com.example.mobileweibo.adapter.UserAdapter;
import com.example.mobileweibo.dao.CommentDao;
import com.example.mobileweibo.dao.FavoriteDao;
import com.example.mobileweibo.dao.PostDao;
import com.example.mobileweibo.dao.UserDao;
import com.example.mobileweibo.model.Comment;
import com.example.mobileweibo.model.Post;
import com.example.mobileweibo.model.User;

import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity {
    private int userId;
    private String role;
    private PostDao postDao;
    private CommentDao commentDao;
    private FavoriteDao favoriteDao;
    private UserDao userDao;
    private ListView adminList;
    private final List<Post> posts = new ArrayList<>();
    private final List<Comment> comments = new ArrayList<>();
    private final List<User> users = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        userId = getIntent().getIntExtra("userId", -1);
        role = getIntent().getStringExtra("role");
        if (!"admin".equals(role)) {
            Toast.makeText(this, "只有管理员可以进入后台", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        postDao = new PostDao(this);
        commentDao = new CommentDao(this);
        favoriteDao = new FavoriteDao(this);
        userDao = new UserDao(this);
        adminList = findViewById(R.id.listAdmin);
        Button postsButton = findViewById(R.id.buttonAdminPosts);
        Button commentsButton = findViewById(R.id.buttonAdminComments);
        Button usersButton = findViewById(R.id.buttonAdminUsers);
        Button reportsButton = findViewById(R.id.buttonAdminReports);
        Button backButton = findViewById(R.id.buttonAdminBack);

        postsButton.setOnClickListener(v -> showPosts());
        commentsButton.setOnClickListener(v -> showComments());
        usersButton.setOnClickListener(v -> showUsers());
        reportsButton.setOnClickListener(v -> startActivity(new Intent(this, ReportManageActivity.class)
                .putExtra("userId", userId)
                .putExtra("role", role)));
        backButton.setOnClickListener(v -> finish());

        showPosts();
    }

    private void showPosts() {
        posts.clear();
        posts.addAll(postDao.getVisiblePosts());
        adminList.setAdapter(new PostAdapter(this, posts, true, new PostAdapter.OnPostActionListener() {
            @Override
            public void onDelete(Post post) {
                confirmDeletePost(post);
            }

            @Override
            public void onLike(Post post) {
                if (postDao.likePost(post.getId(), userId)) {
                    Toast.makeText(AdminActivity.this, "点赞成功", Toast.LENGTH_SHORT).show();
                    showPosts();
                } else {
                    Toast.makeText(AdminActivity.this, "已经点过赞了", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onRepost(Post post) {
                postDao.repost(post.getId(), userId, "");
                Toast.makeText(AdminActivity.this, "转发成功", Toast.LENGTH_SHORT).show();
                showPosts();
            }

            @Override
            public void onFavorite(Post post) {
                if (favoriteDao.addFavorite(userId, post.getId())) {
                    Toast.makeText(AdminActivity.this, "已收藏", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(AdminActivity.this, "已经收藏过了", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onOpen(Post post) {
                openPostDetail(post.getId());
            }

            @Override
            public void onComment(Post post) {
                openPostDetail(post.getId());
            }
        }));
        adminList.setOnItemClickListener((parent, view, position, id) -> openPostDetail(posts.get(position).getId()));
    }

    private void showComments() {
        comments.clear();
        comments.addAll(commentDao.getAllVisibleComments());
        adminList.setAdapter(new CommentAdapter(this, comments, true, this::confirmDeleteComment));
        adminList.setOnItemClickListener((parent, view, position, id) -> openPostDetail(comments.get(position).getPostId()));
    }

    private void showUsers() {
        users.clear();
        users.addAll(userDao.getAllUsers());
        adminList.setAdapter(new UserAdapter(this, users));
        adminList.setOnItemClickListener((parent, view, position, id) -> {
            User user = users.get(position);
            showUserActions(user);
        });
    }

    private void showUserActions(User user) {
        String statusAction = user.getStatus() == 1 ? "封禁账号" : "解除封禁";
        String roleAction = "admin".equals(user.getRole()) ? "设为普通用户" : "设为管理员";
        String[] actions = {"查看资料", statusAction, roleAction};
        new AlertDialog.Builder(this)
                .setTitle(user.getDisplayName())
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) {
                        openFeature("用户资料", user.getDisplayName() + "\n账号：" + user.getUsername() +
                                "\n角色：" + user.getRole() + "\n状态：" +
                                (user.getStatus() == 1 ? "正常" : "已封禁") +
                                "\n积分：" + user.getScore() +
                                "\n签名：" + user.getSignature(), "可返回后继续执行封禁、解封或角色调整。");
                    } else if (which == 1) {
                        updateUserStatus(user);
                    } else {
                        updateUserRole(user);
                    }
                })
                .show();
    }

    private void updateUserStatus(User user) {
        if (user.getId() == userId) {
            Toast.makeText(this, "不能封禁当前登录的管理员账号", Toast.LENGTH_SHORT).show();
            return;
        }
        int nextStatus = user.getStatus() == 1 ? 0 : 1;
        if (userDao.updateStatus(user.getId(), nextStatus)) {
            Toast.makeText(this, nextStatus == 1 ? "已解除封禁" : "已封禁账号", Toast.LENGTH_SHORT).show();
            showUsers();
        }
    }

    private void updateUserRole(User user) {
        if (user.getId() == userId) {
            Toast.makeText(this, "不能调整当前登录账号的角色", Toast.LENGTH_SHORT).show();
            return;
        }
        String nextRole = "admin".equals(user.getRole()) ? "user" : "admin";
        if (userDao.updateRole(user.getId(), nextRole)) {
            Toast.makeText(this, "角色已更新", Toast.LENGTH_SHORT).show();
            showUsers();
        }
    }

    private void openPostDetail(int postId) {
        Intent intent = new Intent(this, PostDetailActivity.class);
        intent.putExtra("postId", postId);
        intent.putExtra("userId", userId);
        intent.putExtra("role", role);
        startActivity(intent);
    }

    private void openFeature(String title, String content, String action) {
        Intent intent = new Intent(this, FeatureActivity.class);
        intent.putExtra("title", title);
        intent.putExtra("content", content);
        intent.putExtra("action", action);
        startActivity(intent);
    }

    private void confirmDeletePost(Post post) {
        new AlertDialog.Builder(this)
                .setTitle("管理员删帖")
                .setMessage("确定删除微博#" + post.getId() + "吗？")
                .setPositiveButton("确认删除动态", (dialog, which) -> {
                    postDao.softDeletePost(post.getId());
                    Toast.makeText(this, "微博已删除", Toast.LENGTH_SHORT).show();
                    showPosts();
                })
                .setNegativeButton("取消删除", null)
                .show();
    }

    private void confirmDeleteComment(Comment comment) {
        new AlertDialog.Builder(this)
                .setTitle("管理员删评论")
                .setMessage("确定删除评论#" + comment.getId() + "吗？")
                .setPositiveButton("确认删除评论", (dialog, which) -> {
                    commentDao.softDeleteComment(comment.getId());
                    Toast.makeText(this, "评论已删除", Toast.LENGTH_SHORT).show();
                    showComments();
                })
                .setNegativeButton("取消删除", null)
                .show();
    }
}
