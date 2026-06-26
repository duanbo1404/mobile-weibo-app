package com.example.mobileweibo.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mobileweibo.db.WeiboDbHelper;
import com.example.mobileweibo.model.User;
import com.example.mobileweibo.util.DateUtil;
import com.example.mobileweibo.util.LevelUtil;

import java.util.ArrayList;
import java.util.List;

public class UserDao {
    private final WeiboDbHelper dbHelper;

    public UserDao(Context context) {
        dbHelper = new WeiboDbHelper(context);
    }

    public User login(String username, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("users", null,
                "username=? AND password=? AND status=1",
                new String[]{username, password}, null, null, null);
        try {
            if (cursor.moveToFirst()) {
                return fromCursor(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public boolean usernameExists(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("users", new String[]{"id"}, "username=?",
                new String[]{username}, null, null, null);
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    public long register(String username, String password, String nickname) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("password", password);
        values.put("nickname", nickname);
        values.put("role", "user");
        values.put("level", 1);
        values.put("score", 0);
        values.put("avatar_path", "");
        values.put("signature", "这个人还没有填写个性签名");
        values.put("follow_count", 0);
        values.put("fan_count", 0);
        values.put("status", 1);
        values.put("created_at", DateUtil.now());
        return db.insert("users", null, values);
    }

    public User getById(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("users", null, "id=?", new String[]{String.valueOf(userId)},
                null, null, null);
        try {
            if (cursor.moveToFirst()) {
                return fromCursor(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("users", null, null, null, null, null, "id ASC");
        try {
            while (cursor.moveToNext()) {
                users.add(fromCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        return users;
    }

    public void addScore(int userId, int delta) {
        User user = getById(userId);
        if (user == null) {
            return;
        }
        int score = user.getScore() + delta;
        int level = LevelUtil.levelFromScore(score);
        ContentValues values = new ContentValues();
        values.put("score", score);
        values.put("level", level);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.update("users", values, "id=?", new String[]{String.valueOf(userId)});
    }

    private User fromCursor(Cursor cursor) {
        User user = new User();
        user.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow("username")));
        user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow("password")));
        user.setNickname(cursor.getString(cursor.getColumnIndexOrThrow("nickname")));
        user.setRole(cursor.getString(cursor.getColumnIndexOrThrow("role")));
        user.setLevel(cursor.getInt(cursor.getColumnIndexOrThrow("level")));
        user.setScore(cursor.getInt(cursor.getColumnIndexOrThrow("score")));
        user.setAvatarPath(cursor.getString(cursor.getColumnIndexOrThrow("avatar_path")));
        user.setSignature(cursor.getString(cursor.getColumnIndexOrThrow("signature")));
        user.setFollowCount(cursor.getInt(cursor.getColumnIndexOrThrow("follow_count")));
        user.setFanCount(cursor.getInt(cursor.getColumnIndexOrThrow("fan_count")));
        user.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow("status")));
        user.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
        return user;
    }
}
