package com.example.mobileweibo.activity;

import android.app.AlertDialog;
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
import com.example.mobileweibo.dao.PostDao;
import com.example.mobileweibo.dao.UserDao;
import com.example.mobileweibo.model.Comment;
import com.example.mobileweibo.model.Post;
import com.example.mobileweibo.model.User;

import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity {
    private String role;
    private PostDao postDao;
    private CommentDao commentDao;
    private UserDao userDao;
    private ListView adminList;
    private final List<Post> posts = new ArrayList<>();
    private final List<Comment> comments = new ArrayList<>();
    private final List<User> users = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        role = getIntent().getStringExtra("role");
        if (!"admin".equals(role)) {
            Toast.makeText(this, "只有管理员可以进入后台", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        postDao = new PostDao(this);
        commentDao = new CommentDao(this);
        userDao = new UserDao(this);
        adminList = findViewById(R.id.listAdmin);
        Button postsButton = findViewById(R.id.buttonAdminPosts);
        Button commentsButton = findViewById(R.id.buttonAdminComments);
        Button usersButton = findViewById(R.id.buttonAdminUsers);
        Button backButton = findViewById(R.id.buttonAdminBack);

        postsButton.setOnClickListener(v -> showPosts());
        commentsButton.setOnClickListener(v -> showComments());
        usersButton.setOnClickListener(v -> showUsers());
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
                Toast.makeText(AdminActivity.this, "后台不执行点赞操作", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onRepost(Post post) {
                Toast.makeText(AdminActivity.this, "后台不执行转发操作", Toast.LENGTH_SHORT).show();
            }
        }));
    }

    private void showComments() {
        comments.clear();
        comments.addAll(commentDao.getAllVisibleComments());
        adminList.setAdapter(new CommentAdapter(this, comments, true, this::confirmDeleteComment));
    }

    private void showUsers() {
        users.clear();
        users.addAll(userDao.getAllUsers());
        adminList.setAdapter(new UserAdapter(this, users));
    }

    private void confirmDeletePost(Post post) {
        new AlertDialog.Builder(this)
                .setTitle("管理员删帖")
                .setMessage("确定删除微博#" + post.getId() + "吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    postDao.softDeletePost(post.getId());
                    Toast.makeText(this, "微博已删除", Toast.LENGTH_SHORT).show();
                    showPosts();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void confirmDeleteComment(Comment comment) {
        new AlertDialog.Builder(this)
                .setTitle("管理员删评论")
                .setMessage("确定删除评论#" + comment.getId() + "吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    commentDao.softDeleteComment(comment.getId());
                    Toast.makeText(this, "评论已删除", Toast.LENGTH_SHORT).show();
                    showComments();
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
