package com.example.mobileweibo.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mobileweibo.db.WeiboDbHelper;
import com.example.mobileweibo.util.DateUtil;

public class HistoryDao {
    private final WeiboDbHelper dbHelper;

    public HistoryDao(Context context) {
        dbHelper = new WeiboDbHelper(context);
    }

    public void recordView(int userId, int postId) {
        if (userId <= 0 || postId <= 0) {
            return;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String now = DateUtil.now();
        Cursor cursor = db.query("view_history", new String[]{"id"}, "user_id=? AND post_id=?",
                new String[]{String.valueOf(userId), String.valueOf(postId)}, null, null, null);
        try {
            ContentValues values = new ContentValues();
            values.put("viewed_at", now);
            if (cursor.moveToFirst()) {
                db.update("view_history", values, "id=?",
                        new String[]{String.valueOf(cursor.getInt(0))});
            } else {
                values.put("user_id", userId);
                values.put("post_id", postId);
                db.insert("view_history", null, values);
            }
        } finally {
            cursor.close();
        }
    }

    public int getHistoryCount(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM view_history WHERE user_id=?",
                new String[]{String.valueOf(userId)});
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }
}
