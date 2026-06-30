package com.example.mobileweibo.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import com.example.mobileweibo.db.WeiboDbHelper;
import com.example.mobileweibo.model.NotificationItem;
import com.example.mobileweibo.model.User;
import com.example.mobileweibo.util.DateUtil;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NotificationDao {
    private final WeiboDbHelper dbHelper;
    private final UserDao userDao;
    private static final Pattern MENTION_PATTERN =
            Pattern.compile("@([A-Za-z0-9_\\-\\u4e00-\\u9fa5]+)");

    public NotificationDao(Context context) {
        dbHelper = new WeiboDbHelper(context);
        userDao = new UserDao(context);
    }

    public long addNotification(int receiverUserId, String type, int actorUserId, int postId, String content) {
        ContentValues values = new ContentValues();
        values.put("receiver_user_id", receiverUserId);
        values.put("type", type);
        values.put("actor_user_id", actorUserId);
        values.put("post_id", postId);
        values.put("content", content);
        values.put("is_read", 0);
        values.put("created_at", DateUtil.now());
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.insert("notifications", null, values);
    }

    public void addMentionNotifications(String text, int actorUserId, int postId) {
        if (TextUtils.isEmpty(text)) {
            return;
        }
        Set<Integer> notifiedUserIds = new HashSet<>();
        Matcher matcher = MENTION_PATTERN.matcher(text);
        while (matcher.find()) {
            String name = matcher.group(1);
            User user = userDao.getByUsernameOrNickname(name);
            if (user == null || user.getId() == actorUserId || notifiedUserIds.contains(user.getId())) {
                continue;
            }
            addNotification(user.getId(), "mention", actorUserId, postId, "提到了你");
            notifiedUserIds.add(user.getId());
        }
    }

    public List<NotificationItem> getNotifications(int userId) {
        List<NotificationItem> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT n.id,n.receiver_user_id,n.type,n.actor_user_id,n.post_id,n.content," +
                "n.is_read,n.created_at,u.nickname,u.username FROM notifications n " +
                "INNER JOIN users u ON n.actor_user_id=u.id WHERE n.receiver_user_id=? " +
                "ORDER BY n.id DESC";
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(userId)});
        try {
            while (cursor.moveToNext()) {
                NotificationItem item = new NotificationItem();
                item.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                item.setReceiverUserId(cursor.getInt(cursor.getColumnIndexOrThrow("receiver_user_id")));
                item.setType(cursor.getString(cursor.getColumnIndexOrThrow("type")));
                item.setActorUserId(cursor.getInt(cursor.getColumnIndexOrThrow("actor_user_id")));
                item.setPostId(cursor.getInt(cursor.getColumnIndexOrThrow("post_id")));
                item.setContent(cursor.getString(cursor.getColumnIndexOrThrow("content")));
                item.setIsRead(cursor.getInt(cursor.getColumnIndexOrThrow("is_read")));
                item.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
                String nickname = cursor.getString(cursor.getColumnIndexOrThrow("nickname"));
                String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));
                item.setActorName(nickname == null || nickname.trim().isEmpty() ? username : nickname);
                items.add(item);
            }
        } finally {
            cursor.close();
        }
        return items;
    }

    public void markRead(int notificationId) {
        ContentValues values = new ContentValues();
        values.put("is_read", 1);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.update("notifications", values, "id=?", new String[]{String.valueOf(notificationId)});
    }

    public int getUnreadCount(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM notifications WHERE receiver_user_id=? AND is_read=0",
                new String[]{String.valueOf(userId)});
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }
}
