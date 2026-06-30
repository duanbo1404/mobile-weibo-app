package com.example.mobileweibo.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mobileweibo.db.WeiboDbHelper;
import com.example.mobileweibo.model.MessageBean;
import com.example.mobileweibo.util.DateUtil;

import java.util.ArrayList;
import java.util.List;

public class MessageDao {
    private final WeiboDbHelper dbHelper;

    public MessageDao(Context context) {
        dbHelper = new WeiboDbHelper(context);
    }

    public long sendMessage(int senderId, int receiverId, String content) {
        ContentValues values = new ContentValues();
        values.put("sender_id", senderId);
        values.put("receiver_id", receiverId);
        values.put("content", content);
        values.put("is_read", 0);
        values.put("created_at", DateUtil.now());
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.insert("messages", null, values);
    }

    public List<MessageBean> getChatHistory(int userId, int targetUserId) {
        List<MessageBean> messages = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT m.id,m.sender_id,m.receiver_id,m.content,m.is_read,m.created_at," +
                "su.nickname AS sender_name,ru.nickname AS receiver_name " +
                "FROM messages m " +
                "INNER JOIN users su ON m.sender_id=su.id " +
                "INNER JOIN users ru ON m.receiver_id=ru.id " +
                "WHERE (m.sender_id=? AND m.receiver_id=?) OR (m.sender_id=? AND m.receiver_id=?) " +
                "ORDER BY m.id ASC";
        Cursor cursor = db.rawQuery(sql, new String[]{
                String.valueOf(userId), String.valueOf(targetUserId),
                String.valueOf(targetUserId), String.valueOf(userId)
        });
        try {
            while (cursor.moveToNext()) {
                messages.add(fromCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        markRead(userId, targetUserId);
        return messages;
    }

    public int getUnreadCount(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM messages WHERE receiver_id=? AND is_read=0",
                new String[]{String.valueOf(userId)});
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }

    public int getUnreadCountFrom(int userId, int targetUserId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM messages WHERE receiver_id=? AND sender_id=? AND is_read=0",
                new String[]{String.valueOf(userId), String.valueOf(targetUserId)});
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }

    public List<Integer> getRecentContactIds(int userId) {
        List<Integer> contactIds = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT partner_id FROM (" +
                "SELECT CASE WHEN sender_id=? THEN receiver_id ELSE sender_id END AS partner_id, MAX(id) AS latest_id " +
                "FROM messages WHERE sender_id=? OR receiver_id=? GROUP BY partner_id" +
                ") ORDER BY latest_id DESC";
        Cursor cursor = db.rawQuery(sql, new String[]{
                String.valueOf(userId), String.valueOf(userId), String.valueOf(userId)
        });
        try {
            while (cursor.moveToNext()) {
                contactIds.add(cursor.getInt(cursor.getColumnIndexOrThrow("partner_id")));
            }
        } finally {
            cursor.close();
        }
        return contactIds;
    }

    private void markRead(int userId, int targetUserId) {
        ContentValues values = new ContentValues();
        values.put("is_read", 1);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.update("messages", values, "receiver_id=? AND sender_id=?",
                new String[]{String.valueOf(userId), String.valueOf(targetUserId)});
    }

    private MessageBean fromCursor(Cursor cursor) {
        MessageBean message = new MessageBean();
        message.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        message.setSenderId(cursor.getInt(cursor.getColumnIndexOrThrow("sender_id")));
        message.setReceiverId(cursor.getInt(cursor.getColumnIndexOrThrow("receiver_id")));
        message.setContent(cursor.getString(cursor.getColumnIndexOrThrow("content")));
        message.setIsRead(cursor.getInt(cursor.getColumnIndexOrThrow("is_read")));
        message.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
        message.setSenderName(cursor.getString(cursor.getColumnIndexOrThrow("sender_name")));
        message.setReceiverName(cursor.getString(cursor.getColumnIndexOrThrow("receiver_name")));
        return message;
    }
}
