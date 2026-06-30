package com.example.mobileweibo.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import com.example.mobileweibo.db.WeiboDbHelper;
import com.example.mobileweibo.model.Draft;
import com.example.mobileweibo.util.DateUtil;

import java.util.ArrayList;
import java.util.List;

public class DraftDao {
    private final WeiboDbHelper dbHelper;

    public DraftDao(Context context) {
        dbHelper = new WeiboDbHelper(context);
    }

    public long saveDraft(int draftId, int userId, String content, String imagePath, String visibility) {
        String now = DateUtil.now();
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("content", content);
        values.put("image_path", imagePath == null ? "" : imagePath);
        values.put("visibility", TextUtils.isEmpty(visibility) ? "public" : visibility);
        values.put("updated_at", now);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        if (draftId > 0) {
            int rows = db.update("drafts", values, "id=? AND user_id=?",
                    new String[]{String.valueOf(draftId), String.valueOf(userId)});
            return rows > 0 ? draftId : -1;
        }
        values.put("created_at", now);
        return db.insert("drafts", null, values);
    }

    public boolean deleteDraft(int draftId, int userId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("drafts", "id=? AND user_id=?",
                new String[]{String.valueOf(draftId), String.valueOf(userId)}) > 0;
    }

    public Draft getDraftById(int draftId, int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("drafts", null, "id=? AND user_id=?",
                new String[]{String.valueOf(draftId), String.valueOf(userId)},
                null, null, null);
        try {
            return cursor.moveToFirst() ? fromCursor(cursor) : null;
        } finally {
            cursor.close();
        }
    }

    public List<Draft> getDrafts(int userId) {
        List<Draft> drafts = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("drafts", null, "user_id=?",
                new String[]{String.valueOf(userId)}, null, null, "updated_at DESC, id DESC");
        try {
            while (cursor.moveToNext()) {
                drafts.add(fromCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        return drafts;
    }

    public int getDraftCount(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM drafts WHERE user_id=?",
                new String[]{String.valueOf(userId)});
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }

    private Draft fromCursor(Cursor cursor) {
        Draft draft = new Draft();
        draft.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        draft.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("user_id")));
        draft.setContent(cursor.getString(cursor.getColumnIndexOrThrow("content")));
        draft.setImagePath(cursor.getString(cursor.getColumnIndexOrThrow("image_path")));
        draft.setVisibility(cursor.getString(cursor.getColumnIndexOrThrow("visibility")));
        draft.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
        draft.setUpdatedAt(cursor.getString(cursor.getColumnIndexOrThrow("updated_at")));
        return draft;
    }
}
