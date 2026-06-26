package com.example.mobileweibo.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import com.example.mobileweibo.db.WeiboDbHelper;
import com.example.mobileweibo.model.Post;
import com.example.mobileweibo.util.DateUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PostDao {
    private final WeiboDbHelper dbHelper;
    private final UserDao userDao;
    private final TopicDao topicDao;
    private final NotificationDao notificationDao;

    public PostDao(Context context) {
        dbHelper = new WeiboDbHelper(context);
        userDao = new UserDao(context);
        topicDao = new TopicDao(context);
        notificationDao = new NotificationDao(context);
    }

    public long addPost(int userId, String content, String imagePath) {
        return addPost(userId, content, imagePath, 0);
    }

    public long addPost(int userId, String content, String imagePath, int sourcePostId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String now = DateUtil.now();
        String topicText = topicDao.extractTopicText(content);
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("content", content);
        values.put("image_path", imagePath);
        values.put("topic_text", topicText);
        values.put("like_count", 0);
        values.put("comment_count", 0);
        values.put("repost_count", 0);
        values.put("source_post_id", sourcePostId);
        values.put("status", 1);
        values.put("created_at", now);
        values.put("updated_at", now);
        long id = db.insert("posts", null, values);
        if (id > 0) {
            topicDao.bindTopics((int) id, content);
            userDao.addScore(userId, 10);
            if (sourcePostId > 0) {
                incrementPostCount(sourcePostId, "repost_count");
                Post source = getPostById(sourcePostId);
                if (source != null && source.getUserId() != userId) {
                    notificationDao.addNotification(source.getUserId(), "repost", userId,
                            sourcePostId, "转发了你的动态");
                }
            }
        }
        return id;
    }

    public List<Post> getVisiblePosts() {
        return queryPosts("p.status=1", null, "p.id DESC");
    }

    public List<Post> getFollowPosts(int userId) {
        return queryPosts("p.status=1 AND (p.user_id=? OR p.user_id IN " +
                        "(SELECT followed_user_id FROM follows WHERE user_id=?))",
                new String[]{String.valueOf(userId), String.valueOf(userId)}, "p.id DESC");
    }

    public List<Post> getHotPosts() {
        return queryPosts("p.status=1", null,
                "(p.like_count + p.comment_count * 2 + p.repost_count * 3) DESC, p.id DESC");
    }

    public List<Post> getPostsByTopic(String topic) {
        return queryPosts("p.status=1 AND p.id IN (" +
                        "SELECT pt.post_id FROM post_topics pt INNER JOIN topics t ON pt.topic_id=t.id WHERE t.name=?)",
                new String[]{topic}, "p.id DESC");
    }

    public List<Post> getPostsByUser(int userId) {
        return queryPosts("p.status=1 AND p.user_id=?", new String[]{String.valueOf(userId)}, "p.id DESC");
    }

    public List<Post> searchPosts(String keyword) {
        String normalized = keyword.replace("#", "").trim();
        String like = "%" + normalized + "%";
        return queryPosts("p.status=1 AND (p.content LIKE ? OR p.topic_text LIKE ? OR u.nickname LIKE ? OR u.username LIKE ?)",
                new String[]{like, like, like, like}, "p.id DESC");
    }

    public Post getPostById(int postId) {
        List<Post> posts = queryPosts("p.id=? AND p.status=1", new String[]{String.valueOf(postId)}, "p.id DESC");
        return posts.isEmpty() ? null : posts.get(0);
    }

    public boolean softDeletePost(int postId) {
        ContentValues values = new ContentValues();
        values.put("status", 0);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.update("posts", values, "id=?", new String[]{String.valueOf(postId)}) > 0;
    }

    public boolean likePost(int postId, int userId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("post_id", postId);
        values.put("user_id", userId);
        values.put("created_at", DateUtil.now());
        long id = db.insert("likes", null, values);
        if (id <= 0) {
            return false;
        }
        incrementPostCount(postId, "like_count");
        Post post = getPostById(postId);
        if (post != null && post.getUserId() != userId) {
            notificationDao.addNotification(post.getUserId(), "like", userId, postId, "点赞了你的动态");
        }
        return true;
    }

    public long repost(int postId, int userId, String extraText) {
        Post source = getPostById(postId);
        if (source == null) {
            return -1;
        }
        String prefix = TextUtils.isEmpty(extraText) ? "转发动态" : extraText;
        String content = prefix + " //@ " + source.getAuthorName() + ": " + source.getContent();
        return addPost(userId, content, "", postId);
    }

    public void incrementCommentCount(int postId) {
        incrementPostCount(postId, "comment_count");
    }

    private void incrementPostCount(int postId, String column) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("UPDATE posts SET " + column + "=" + column + "+1 WHERE id=?",
                new Object[]{postId});
    }

    private List<Post> queryPosts(String where, String[] args, String orderBy) {
        List<Post> posts = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT p.id,p.user_id,p.content,p.image_path,p.topic_text,p.like_count," +
                "p.comment_count,p.repost_count,p.source_post_id,p.status,p.created_at,p.updated_at," +
                "u.username,u.nickname,u.level " +
                "FROM posts p INNER JOIN users u ON p.user_id=u.id WHERE " + where +
                " ORDER BY " + orderBy;
        Cursor cursor = db.rawQuery(sql, args);
        try {
            while (cursor.moveToNext()) {
                posts.add(fromCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        return posts;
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
        post.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow("status")));
        post.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
        post.setUpdatedAt(cursor.getString(cursor.getColumnIndexOrThrow("updated_at")));
        post.setUsername(cursor.getString(cursor.getColumnIndexOrThrow("username")));
        post.setNickname(cursor.getString(cursor.getColumnIndexOrThrow("nickname")));
        post.setUserLevel(cursor.getInt(cursor.getColumnIndexOrThrow("level")));
        return post;
    }
}
