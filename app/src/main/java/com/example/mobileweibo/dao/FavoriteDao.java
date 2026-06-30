package com.example.mobileweibo.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mobileweibo.db.WeiboDbHelper;
import com.example.mobileweibo.model.Post;
import com.example.mobileweibo.util.DateUtil;

import java.util.ArrayList;
import java.util.List;

public class FavoriteDao {
    private final WeiboDbHelper dbHelper;

    public FavoriteDao(Context context) {
        dbHelper = new WeiboDbHelper(context);
    }

    public boolean addFavorite(int userId, int postId) {
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("post_id", postId);
        values.put("created_at", DateUtil.now());
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.insertWithOnConflict("favorites", null, values, SQLiteDatabase.CONFLICT_IGNORE) > 0;
    }

    public boolean removeFavorite(int userId, int postId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("favorites", "user_id=? AND post_id=?",
                new String[]{String.valueOf(userId), String.valueOf(postId)}) > 0;
    }

    public boolean isFavorite(int userId, int postId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("favorites", new String[]{"id"}, "user_id=? AND post_id=?",
                new String[]{String.valueOf(userId), String.valueOf(postId)}, null, null, null);
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    public List<Post> getFavoritePosts(int userId) {
        List<Post> posts = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT p.id,p.user_id,p.content,p.image_path,p.topic_text,p.like_count," +
                "p.comment_count,p.repost_count,p.source_post_id,p.visibility,p.status,p.created_at,p.updated_at," +
                "u.username,u.nickname,u.level " +
                "FROM favorites f " +
                "INNER JOIN posts p ON f.post_id=p.id " +
                "INNER JOIN users u ON p.user_id=u.id " +
                "WHERE f.user_id=? AND p.status=1 AND " + visibilityWhere(userId) + " ORDER BY f.id DESC";
        Cursor cursor = db.rawQuery(sql, prependArgs(String.valueOf(userId), visibilityArgs(userId)));
        try {
            while (cursor.moveToNext()) {
                posts.add(fromCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        return posts;
    }

    public int getFavoriteCount(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM favorites f INNER JOIN posts p ON f.post_id=p.id " +
                        "WHERE f.user_id=? AND p.status=1 AND " + visibilityWhere(userId),
                prependArgs(String.valueOf(userId), visibilityArgs(userId)));
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }

    private String visibilityWhere(int viewerId) {
        if (viewerId <= 0) {
            return "p.visibility='public'";
        }
        return "(p.visibility='public' OR p.user_id=? OR " +
                "(p.visibility='followers' AND p.user_id IN " +
                "(SELECT followed_user_id FROM follows WHERE user_id=?)))";
    }

    private String[] visibilityArgs(int viewerId) {
        if (viewerId <= 0) {
            return new String[0];
        }
        return new String[]{String.valueOf(viewerId), String.valueOf(viewerId)};
    }

    private String[] prependArgs(String first, String[] rest) {
        String[] args = new String[1 + rest.length];
        args[0] = first;
        System.arraycopy(rest, 0, args, 1, rest.length);
        return args;
    }

    private Post fromCursor(Cursor cursor) {
        Post post = new Post();
        post.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        post.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("user_id")));
        post.setContent(cursor.getString(cursor.getColumnIndexOrThrow("content")));
        post.setImagePath(cursor.getString(cursor.getColumnIndexOrThrow("image_path")));
        post.setTopicText(cursor.getString(cursor.getColumnIndexOrThrow("topic_text")));
        post.setLikeCount(cursor.getInt(cursor.getColumnIndexOrThrow("like_count")));
        post.setCommentCount(cursor.getInt(cursor.getColumnIndexOrThrow("comment_count")));
        post.setRepostCount(cursor.getInt(cursor.getColumnIndexOrThrow("repost_count")));
        post.setSourcePostId(cursor.getInt(cursor.getColumnIndexOrThrow("source_post_id")));
        post.setVisibility(cursor.getString(cursor.getColumnIndexOrThrow("visibility")));
        post.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow("status")));
        post.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
        post.setUpdatedAt(cursor.getString(cursor.getColumnIndexOrThrow("updated_at")));
        post.setUsername(cursor.getString(cursor.getColumnIndexOrThrow("username")));
        post.setNickname(cursor.getString(cursor.getColumnIndexOrThrow("nickname")));
        post.setUserLevel(cursor.getInt(cursor.getColumnIndexOrThrow("level")));
        return post;
    }
}
