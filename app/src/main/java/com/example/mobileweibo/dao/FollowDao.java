package com.example.mobileweibo.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mobileweibo.db.WeiboDbHelper;
import com.example.mobileweibo.util.DateUtil;

public class FollowDao {
    private final WeiboDbHelper dbHelper;
    private final NotificationDao notificationDao;

    public FollowDao(Context context) {
        dbHelper = new WeiboDbHelper(context);
        notificationDao = new NotificationDao(context);
    }

    public boolean isFollowing(int userId, int targetUserId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("follows", new String[]{"id"}, "user_id=? AND followed_user_id=?",
                new String[]{String.valueOf(userId), String.valueOf(targetUserId)}, null, null, null);
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    public boolean follow(int userId, int targetUserId) {
        if (userId == targetUserId || isFollowing(userId, targetUserId)) {
            return false;
        }
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("followed_user_id", targetUserId);
        values.put("created_at", DateUtil.now());
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert("follows", null, values);
        if (id > 0) {
            db.execSQL("UPDATE users SET follow_count=follow_count+1 WHERE id=?", new Object[]{userId});
            db.execSQL("UPDATE users SET fan_count=fan_count+1 WHERE id=?", new Object[]{targetUserId});
            notificationDao.addNotification(targetUserId, "follow", userId, 0, "关注了你");
            return true;
        }
        return false;
    }

    public boolean unfollow(int userId, int targetUserId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete("follows", "user_id=? AND followed_user_id=?",
                new String[]{String.valueOf(userId), String.valueOf(targetUserId)});
        if (rows > 0) {
            db.execSQL("UPDATE users SET follow_count=MAX(follow_count-1,0) WHERE id=?", new Object[]{userId});
            db.execSQL("UPDATE users SET fan_count=MAX(fan_count-1,0) WHERE id=?", new Object[]{targetUserId});
            return true;
        }
        return false;
    }
}
