package com.example.mobileweibo.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.adapter.PostAdapter;
import com.example.mobileweibo.dao.CommentDao;
import com.example.mobileweibo.dao.FavoriteDao;
import com.example.mobileweibo.dao.PostDao;
import com.example.mobileweibo.model.Post;

import java.util.ArrayList;
import java.util.List;

public class PostListActivity extends AppCompatActivity {
    private int userId;
    private String role;
    private String mode;
    private PostDao postDao;
    private CommentDao commentDao;
    private FavoriteDao favoriteDao;
    private TextView emptyText;
    private PostAdapter postAdapter;
    private final List<Post> posts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_list);

        userId = getIntent().getIntExtra("userId", -1);
        role = getIntent().getStringExtra("role");
        mode = getIntent().getStringExtra("mode");
        postDao = new PostDao(this);
        commentDao = new CommentDao(this);
        favoriteDao = new FavoriteDao(this);

        Button backButton = findViewById(R.id.buttonSimpleBack);
        TextView titleText = findViewById(R.id.textSimpleTitle);
        emptyText = findViewById(R.id.textSimpleEmpty);
        ListView listView = findViewById(R.id.listSimple);

        titleText.setText(getTitleText());
        emptyText.setText(getEmptyText());
        postAdapter = new PostAdapter(this, posts, "mine".equals(mode), new PostAdapter.OnPostActionListener() {
            @Override
            public void onDelete(Post post) {
                confirmDelete(post);
            }

            @Override
            public void onLike(Post post) {
                if (postDao.likePost(post.getId(), userId)) {
                    Toast.makeText(PostListActivity.this, "点赞成功", Toast.LENGTH_SHORT).show();
                    loadPosts();
                } else {
                    Toast.makeText(PostListActivity.this, "已经点过赞了", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onRepost(Post post) {
                postDao.repost(post.getId(), userId, "");
                Toast.makeText(PostListActivity.this, "转发成功", Toast.LENGTH_SHORT).show();
                loadPosts();
            }

            @Override
            public void onFavorite(Post post) {
                if (favoriteDao.addFavorite(userId, post.getId())) {
                    Toast.makeText(PostListActivity.this, "已收藏到我的收藏夹", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(PostListActivity.this, "这条动态已经收藏过了", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onOpen(Post post) {
                openDetail(post);
            }

            @Override
            public void onComment(Post post) {
                showCommentDialog(post);
            }
        });
        listView.setAdapter(postAdapter);
        listView.setOnItemClickListener((parent, view, position, id) -> openDetail(posts.get(position)));
        backButton.setOnClickListener(v -> finish());
        loadPosts();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPosts();
    }

    private void loadPosts() {
        posts.clear();
        if ("history".equals(mode)) {
            posts.addAll(postDao.getHistoryPosts(userId));
        } else if ("likes".equals(mode)) {
            posts.addAll(postDao.getReceivedLikePosts(userId));
        } else {
            posts.addAll(postDao.getPostsByUser(userId));
        }
        emptyText.setVisibility(posts.isEmpty() ? TextView.VISIBLE : TextView.GONE);
        postAdapter.notifyDataSetChanged();
    }

    private String getTitleText() {
        if ("history".equals(mode)) {
            return "浏览记录";
        }
        if ("likes".equals(mode)) {
            return "获赞动态";
        }
        return "我的微博";
    }

    private String getEmptyText() {
        if ("history".equals(mode)) {
            return "还没有浏览记录，去首页点开动态后会记录在这里";
        }
        if ("likes".equals(mode)) {
            return "还没有收到点赞";
        }
        return "还没有发布动态";
    }

    private void openDetail(Post post) {
        Intent intent = new Intent(this, PostDetailActivity.class);
        intent.putExtra("postId", post.getId());
        intent.putExtra("userId", userId);
        intent.putExtra("role", role);
        startActivity(intent);
    }

    private void showCommentDialog(Post post) {
        EditText input = new EditText(this);
        input.setHint("写下你的评论");
        input.setMinLines(2);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        new AlertDialog.Builder(this)
                .setTitle("评论 @" + post.getAuthorName())
                .setView(input)
                .setPositiveButton("发送评论", (dialog, which) -> {
                    String content = input.getText().toString().trim();
                    if (TextUtils.isEmpty(content)) {
                        Toast.makeText(this, "评论不能为空", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    long id = commentDao.addComment(post.getId(), userId, content);
                    if (id > 0) {
                        Toast.makeText(this, "评论成功", Toast.LENGTH_SHORT).show();
                        loadPosts();
                    } else {
                        Toast.makeText(this, "评论失败", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消评论", null)
                .show();
    }

    private void confirmDelete(Post post) {
        new AlertDialog.Builder(this)
                .setTitle("删除微博")
                .setMessage("确定删除这条微博吗？")
                .setPositiveButton("确认删除", (dialog, which) -> {
                    postDao.softDeletePost(post.getId());
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                    loadPosts();
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
