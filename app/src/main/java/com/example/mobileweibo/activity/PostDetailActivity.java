package com.example.mobileweibo.activity;

import android.app.AlertDialog;
import android.content.Intent;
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
import com.example.mobileweibo.dao.FavoriteDao;
import com.example.mobileweibo.dao.FollowDao;
import com.example.mobileweibo.dao.HistoryDao;
import com.example.mobileweibo.dao.PostDao;
import com.example.mobileweibo.dao.ReportDao;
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
    private FavoriteDao favoriteDao;
    private FollowDao followDao;
    private HistoryDao historyDao;
    private ReportDao reportDao;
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
        favoriteDao = new FavoriteDao(this);
        followDao = new FollowDao(this);
        historyDao = new HistoryDao(this);
        reportDao = new ReportDao(this);

        authorText = findViewById(R.id.textDetailAuthor);
        timeText = findViewById(R.id.textDetailTime);
        contentText = findViewById(R.id.textDetailContent);
        postImage = findViewById(R.id.imageDetailPost);
        commentEdit = findViewById(R.id.editComment);
        Button commentButton = findViewById(R.id.buttonSubmitComment);
        Button backButton = findViewById(R.id.buttonDetailBack);
        Button deletePostButton = findViewById(R.id.buttonDetailDeletePost);
        Button followButton = findViewById(R.id.buttonFollowAuthor);
        Button chatButton = findViewById(R.id.buttonChatAuthor);
        Button favoriteButton = findViewById(R.id.buttonFavoriteDetail);
        Button reportButton = findViewById(R.id.buttonReportPost);
        Button likeButton = findViewById(R.id.buttonLikeDetail);
        Button repostButton = findViewById(R.id.buttonRepostDetail);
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
            Post post = getCurrentPost();
            if (post != null) {
                confirmDeletePost(post);
            }
        });
        followButton.setOnClickListener(v -> followAuthor());
        chatButton.setOnClickListener(v -> openChatAuthor());
        favoriteButton.setOnClickListener(v -> toggleFavorite());
        reportButton.setOnClickListener(v -> reportPost());
        likeButton.setOnClickListener(v -> likePost());
        repostButton.setOnClickListener(v -> repostPost());
        postImage.setOnClickListener(v -> previewPostImage());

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
        Post post = getCurrentPost();
        if (post == null) {
            Toast.makeText(this, "微博不存在或已删除", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        historyDao.recordView(userId, postId);
        authorText.setText(post.getAuthorName() + " · " + LevelUtil.levelName(post.getUserLevel()));
        timeText.setText(post.getCreatedAt());
        contentText.setText(post.getContent());
        Button deleteButton = findViewById(R.id.buttonDetailDeletePost);
        Button followButton = findViewById(R.id.buttonFollowAuthor);
        Button chatButton = findViewById(R.id.buttonChatAuthor);
        Button reportButton = findViewById(R.id.buttonReportPost);
        deleteButton.setVisibility((isAdmin() || post.getUserId() == userId) ? View.VISIBLE : View.GONE);
        followButton.setVisibility(post.getUserId() == userId ? View.GONE : View.VISIBLE);
        chatButton.setVisibility(post.getUserId() == userId ? View.GONE : View.VISIBLE);
        reportButton.setVisibility(post.getUserId() == userId ? View.GONE : View.VISIBLE);
        followButton.setText(followDao.isFollowing(userId, post.getUserId()) ? "已关注" : "关注");
        Button favoriteButton = findViewById(R.id.buttonFavoriteDetail);
        favoriteButton.setText(favoriteDao.isFavorite(userId, postId) ? "已收藏" : "收藏");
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
            Toast.makeText(this, "评论成功", Toast.LENGTH_SHORT).show();
            loadComments();
        } else {
            Toast.makeText(this, "评论失败", Toast.LENGTH_SHORT).show();
        }
    }

    private void followAuthor() {
        Post post = getCurrentPost();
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

    private void openChatAuthor() {
        Post post = getCurrentPost();
        if (post == null || post.getUserId() == userId) {
            return;
        }
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("targetUserId", post.getUserId());
        startActivity(intent);
    }

    private void toggleFavorite() {
        if (favoriteDao.isFavorite(userId, postId)) {
            favoriteDao.removeFavorite(userId, postId);
            Toast.makeText(this, "已取消收藏", Toast.LENGTH_SHORT).show();
        } else if (favoriteDao.addFavorite(userId, postId)) {
            Toast.makeText(this, "已收藏到我的收藏夹", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "这条动态已经收藏过了", Toast.LENGTH_SHORT).show();
        }
        loadPost();
    }

    private void reportPost() {
        String[] reasons = {"垃圾广告", "不友善内容", "涉敏感话题", "其他违规"};
        new AlertDialog.Builder(this)
                .setTitle("举报动态")
                .setItems(reasons, (dialog, which) -> {
                    long id = reportDao.addReport(userId, postId, reasons[which]);
                    if (id > 0) {
                        Toast.makeText(this, "举报已提交，等待管理员审核", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "举报提交失败", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void previewPostImage() {
        Post post = getCurrentPost();
        if (post == null || TextUtils.isEmpty(post.getImagePath())) {
            Toast.makeText(this, "这条动态没有图片", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, ImagePreviewActivity.class);
        intent.putExtra("title", "微博图片");
        intent.putExtra("imageUri", post.getImagePath());
        startActivity(intent);
    }

    private void confirmDeletePost(Post post) {
        new AlertDialog.Builder(this)
                .setTitle("删除微博")
                .setMessage("确定删除这条微博吗？")
                .setPositiveButton("确认删除动态", (dialog, which) -> {
                    postDao.softDeletePost(post.getId());
                    Toast.makeText(this, "微博已删除", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("取消删除", null)
                .show();
    }

    private void confirmDeleteComment(Comment comment) {
        new AlertDialog.Builder(this)
                .setTitle("删除评论")
                .setMessage("确定删除这条评论吗？")
                .setPositiveButton("确认删除评论", (dialog, which) -> {
                    commentDao.softDeleteComment(comment.getId());
                    Toast.makeText(this, "评论已删除", Toast.LENGTH_SHORT).show();
                    loadComments();
                })
                .setNegativeButton("取消删除", null)
                .show();
    }

    private void likePost() {
        if (postDao.likePost(postId, userId)) {
            Toast.makeText(this, "点赞成功", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "已经点过赞了", Toast.LENGTH_SHORT).show();
        }
        loadPost();
    }

    private void repostPost() {
        Post post = getCurrentPost();
        if (post == null) return;
        postDao.repost(postId, userId, "");
        Toast.makeText(this, "转发成功", Toast.LENGTH_SHORT).show();
    }

    private boolean isAdmin() {
        return "admin".equals(role);
    }

    private Post getCurrentPost() {
        return isAdmin() ? postDao.getPostById(postId) : postDao.getPostById(postId, userId);
    }
}
