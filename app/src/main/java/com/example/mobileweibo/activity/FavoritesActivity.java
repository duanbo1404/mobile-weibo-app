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

public class FavoritesActivity extends AppCompatActivity {
    private int userId;
    private String role;
    private FavoriteDao favoriteDao;
    private PostDao postDao;
    private CommentDao commentDao;
    private TextView emptyText;
    private PostAdapter postAdapter;
    private final List<Post> favoritePosts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        userId = getIntent().getIntExtra("userId", -1);
        role = getIntent().getStringExtra("role");
        favoriteDao = new FavoriteDao(this);
        postDao = new PostDao(this);
        commentDao = new CommentDao(this);

        Button backButton = findViewById(R.id.buttonFavoritesBack);
        ListView favoriteList = findViewById(R.id.listFavoritePosts);
        emptyText = findViewById(R.id.textFavoritesEmpty);

        postAdapter = new PostAdapter(this, favoritePosts, false, new PostAdapter.OnPostActionListener() {
            @Override
            public void onDelete(Post post) {
                removeFavorite(post);
            }

            @Override
            public void onLike(Post post) {
                if (postDao.likePost(post.getId(), userId)) {
                    Toast.makeText(FavoritesActivity.this, "点赞成功", Toast.LENGTH_SHORT).show();
                    loadFavorites();
                } else {
                    Toast.makeText(FavoritesActivity.this, "已经点过赞了", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onRepost(Post post) {
                postDao.repost(post.getId(), userId, "");
                Toast.makeText(FavoritesActivity.this, "转发成功", Toast.LENGTH_SHORT).show();
                loadFavorites();
            }

            @Override
            public void onFavorite(Post post) {
                removeFavorite(post);
            }

            @Override
            public void onOpen(Post post) {
                openDetail(post);
            }

            @Override
            public void onComment(Post post) {
                showCommentDialog(post);
            }

            @Override
            public void onTopic(Post post) {
            }
        }, true);
        favoriteList.setAdapter(postAdapter);
        favoriteList.setOnItemClickListener((parent, view, position, id) ->
                openDetail(favoritePosts.get(position)));

        backButton.setOnClickListener(v -> finish());
        loadFavorites();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void loadFavorites() {
        favoritePosts.clear();
        favoritePosts.addAll(favoriteDao.getFavoritePosts(userId));
        emptyText.setVisibility(favoritePosts.isEmpty() ? TextView.VISIBLE : TextView.GONE);
        postAdapter.notifyDataSetChanged();
    }

    private void removeFavorite(Post post) {
        if (favoriteDao.removeFavorite(userId, post.getId())) {
            Toast.makeText(this, "已取消收藏", Toast.LENGTH_SHORT).show();
            loadFavorites();
        } else {
            Toast.makeText(this, "这条动态不在收藏夹中", Toast.LENGTH_SHORT).show();
        }
    }

    private void showFavoriteActions(Post post) {
        String[] actions = {"查看详情", "写评论", "取消收藏"};
        new AlertDialog.Builder(this)
                .setTitle(post.getAuthorName())
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) {
                        openDetail(post);
                    } else if (which == 1) {
                        showCommentDialog(post);
                    } else {
                        removeFavorite(post);
                    }
                })
                .show();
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
                        loadFavorites();
                    } else {
                        Toast.makeText(this, "评论失败", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消评论", null)
                .show();
    }

    private void openDetail(Post post) {
        Intent intent = new Intent(this, PostDetailActivity.class);
        intent.putExtra("postId", post.getId());
        intent.putExtra("userId", userId);
        intent.putExtra("role", role);
        startActivity(intent);
    }
}
