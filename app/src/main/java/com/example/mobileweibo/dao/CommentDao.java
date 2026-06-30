package com.example.mobileweibo.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mobileweibo.db.WeiboDbHelper;
import com.example.mobileweibo.model.Comment;
import com.example.mobileweibo.util.DateUtil;

import java.util.ArrayList;
import java.util.List;

public class CommentDao {
    private final WeiboDbHelper dbHelper;
    private final UserDao userDao;
    private final NotificationDao notificationDao;

    public CommentDao(Context context) {
        dbHelper = new WeiboDbHelper(context);
        userDao = new UserDao(context);
        notificationDao = new NotificationDao(context);
    }

    public long addComment(int postId, int userId, String content) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("post_id", postId);
        values.put("user_id", userId);
        values.put("content", content);
        values.put("status", 1);
        values.put("created_at", DateUtil.now());
        long id = db.insert("comments", null, values);
        if (id > 0) {
            userDao.addScore(userId, 3);
            db.execSQL("UPDATE posts SET comment_count=comment_count+1 WHERE id=?", new Object[]{postId});
            Cursor cursor = db.query("posts", new String[]{"user_id"}, "id=?",
                    new String[]{String.valueOf(postId)}, null, null, null);
            try {
                if (cursor.moveToFirst()) {
                    int receiverId = cursor.getInt(cursor.getColumnIndexOrThrow("user_id"));
                    if (receiverId != userId) {
                        notificationDao.addNotification(receiverId, "comment", userId, postId, "评论了你的动态");
                    }
                }
            } finally {
                cursor.close();
            }
            notificationDao.addMentionNotifications(content, userId, postId);
        }
        return id;
    }

    public List<Comment> getVisibleComments(int postId) {
        return queryComments("c.post_id=? AND c.status=1", new String[]{String.valueOf(postId)});
    }

    public List<Comment> getAllVisibleComments() {
        return queryComments("c.status=1", null);
    }

    private List<Comment> queryComments(String where, String[] args) {
        List<Comment> comments = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT c.id,c.post_id,c.user_id,c.content,c.status,c.created_at," +
                "u.username,u.nickname FROM comments c INNER JOIN users u ON c.user_id=u.id " +
                "WHERE " + where + " ORDER BY c.id DESC";
        Cursor cursor = db.rawQuery(sql, args);
        try {
            while (cursor.moveToNext()) {
                comments.add(fromCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        return comments;
    }

    public boolean softDeleteComment(int commentId) {
        ContentValues values = new ContentValues();
        values.put("status", 0);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.update("comments", values, "id=?", new String[]{String.valueOf(commentId)}) > 0;
    }

    private Comment fromCursor(Cursor cursor) {
        Comment comment = new Comment();
        comment.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        comment.setPostId(cursor.getInt(cursor.getColumnIndexOrThrow("post_id")));
        comment.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("user_id")));
        comment.setContent(cursor.getString(cursor.getColumnIndexOrThrow("content")));
        comment.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow("status")));
        comment.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
        comment.setUsername(cursor.getString(cursor.getColumnIndexOrThrow("username")));
        comment.setNickname(cursor.getString(cursor.getColumnIndexOrThrow("nickname")));
        return comment;
    }
}
