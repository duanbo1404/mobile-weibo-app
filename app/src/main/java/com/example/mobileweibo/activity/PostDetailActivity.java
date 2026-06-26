package com.example.mobileweibo.activity;

import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.adapter.CommentAdapter;
import com.example.mobileweibo.dao.CommentDao;
import com.example.mobileweibo.dao.FollowDao;
import com.example.mobileweibo.dao.PostDao;
import com.example.mobileweibo.model.Comment;
import com.example.mobileweibo.model.Post;
import com.example.mobileweibo.util.LevelUtil;

import java.util.ArrayList;
import java.util.List;

public class PostDetailActivity extends AppCompatActivity {
    private int postId;
    private int userId;
    private String role;
    private PostDao postDao;
    private CommentDao commentDao;
    private FollowDao followDao;
    private TextView authorText;
    private TextView timeText;
    private TextView contentText;
    private ImageView postImage;
    private EditText commentEdit;
    private final List<Comment> comments = new ArrayList<>();
    private CommentAdapter commentAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_detail);

        postId = getIntent().getIntExtra("postId", -1);
        userId = getIntent().getIntExtra("userId", -1);
        role = getIntent().getStringExtra("role");
        postDao = new PostDao(this);
        commentDao = new CommentDao(this);
        followDao = new FollowDao(this);

        authorText = findViewById(R.id.textDetailAuthor);
        timeText = findViewById(R.id.textDetailTime);
        contentText = findViewById(R.id.textDetailContent);
        postImage = findViewById(R.id.imageDetailPost);
        commentEdit = findViewById(R.id.editComment);
        Button commentButton = findViewById(R.id.buttonSubmitComment);
        Button backButton = findViewById(R.id.buttonDetailBack);
        Button deletePostButton = findViewById(R.id.buttonDetailDeletePost);
        Button followButton = findViewById(R.id.buttonFollowAuthor);
        ListView commentList = findViewById(R.id.listComments);

        commentAdapter = new CommentAdapter(this, comments, false, null);
        commentList.setAdapter(commentAdapter);
        commentList.setOnItemLongClickListener((parent, view, position, id) -> {
            Comment comment = comments.get(position);
            if (isAdmin() || comment.getUserId() == userId) {
                confirmDeleteComment(comment);
                return true;
            }
            return false;
        });

        commentButton.setOnClickListener(v -> submitComment());
        backButton.setOnClickListener(v -> finish());
        deletePostButton.setOnClickListener(v -> {
            Post post = postDao.getPostById(postId);
            if (post != null) {
                confirmDeletePost(post);
            }
        });
        followButton.setOnClickListener(v -> followAuthor());

        loadPost();
        loadComments();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPost();
        loadComments();
    }

    private void loadPost() {
        Post post = postDao.getPostById(postId);
        if (post == null) {
            Toast.makeText(this, "微博不存在或已删除", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        authorText.setText(post.getAuthorName() + " · " + LevelUtil.levelName(post.getUserLevel()));
        timeText.setText(post.getCreatedAt());
        contentText.setText(post.getContent());
        Button deleteButton = findViewById(R.id.buttonDetailDeletePost);
        Button followButton = findViewById(R.id.buttonFollowAuthor);
        deleteButton.setVisibility((isAdmin() || post.getUserId() == userId) ? View.VISIBLE : View.GONE);
        followButton.setVisibility(post.getUserId() == userId ? View.GONE : View.VISIBLE);
        followButton.setText(followDao.isFollowing(userId, post.getUserId()) ? "取消关注作者" : "关注作者");
        if (TextUtils.isEmpty(post.getImagePath())) {
            postImage.setVisibility(View.GONE);
        } else {
            postImage.setVisibility(View.VISIBLE);
            postImage.setImageURI(Uri.parse(post.getImagePath()));
        }
    }

    private void loadComments() {
        comments.clear();
        comments.addAll(commentDao.getVisibleComments(postId));
        commentAdapter.notifyDataSetChanged();
    }

    private void submitComment() {
        String content = commentEdit.getText().toString().trim();
        if (TextUtils.isEmpty(content)) {
            Toast.makeText(this, "评论不能为空", Toast.LENGTH_SHORT).show();
            return;
        }
        long id = commentDao.addComment(postId, userId, content);
        if (id > 0) {
            commentEdit.setText("");
            Toast.makeText(this, "评论成功，积分 +3", Toast.LENGTH_SHORT).show();
            loadComments();
        } else {
            Toast.makeText(this, "评论失败", Toast.LENGTH_SHORT).show();
        }
    }

    private void followAuthor() {
        Post post = postDao.getPostById(postId);
        if (post == null || post.getUserId() == userId) {
            return;
        }
        boolean following = followDao.isFollowing(userId, post.getUserId());
        if (following) {
            followDao.unfollow(userId, post.getUserId());
            Toast.makeText(this, "已取消关注", Toast.LENGTH_SHORT).show();
        } else {
            followDao.follow(userId, post.getUserId());
            Toast.makeText(this, "关注成功", Toast.LENGTH_SHORT).show();
        }
        loadPost();
    }

    private void confirmDeletePost(Post post) {
        new AlertDialog.Builder(this)
                .setTitle("删除微博")
                .setMessage("确定删除这条微博吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    postDao.softDeletePost(post.getId());
                    Toast.makeText(this, "微博已删除", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void confirmDeleteComment(Comment comment) {
        new AlertDialog.Builder(this)
                .setTitle("删除评论")
                .setMessage("确定删除这条评论吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    commentDao.softDeleteComment(comment.getId());
                    Toast.makeText(this, "评论已删除", Toast.LENGTH_SHORT).show();
                    loadComments();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private boolean isAdmin() {
        return "admin".equals(role);
    }
}
