package com.example.mobileweibo.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mobileweibo.db.WeiboDbHelper;
import com.example.mobileweibo.model.ReportBean;
import com.example.mobileweibo.util.DateUtil;

import java.util.ArrayList;
import java.util.List;

public class ReportDao {
    private final WeiboDbHelper dbHelper;

    public ReportDao(Context context) {
        dbHelper = new WeiboDbHelper(context);
    }

    public long addReport(int reporterId, int targetPostId, String reason) {
        ContentValues values = new ContentValues();
        values.put("reporter_id", reporterId);
        values.put("target_post_id", targetPostId);
        values.put("reason", reason);
        values.put("status", 0);
        values.put("created_at", DateUtil.now());
        values.put("handled_at", "");
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.insert("reports", null, values);
    }

    public List<ReportBean> getReports(int status) {
        List<ReportBean> reports = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String where = status < 0 ? "" : "WHERE r.status=? ";
        String sql = "SELECT r.id,r.reporter_id,r.target_post_id,r.reason,r.status,r.created_at,r.handled_at," +
                "u.nickname AS reporter_name,p.content AS post_content " +
                "FROM reports r INNER JOIN users u ON r.reporter_id=u.id " +
                "INNER JOIN posts p ON r.target_post_id=p.id " + where +
                "ORDER BY r.id DESC";
        Cursor cursor = status < 0
                ? db.rawQuery(sql, null)
                : db.rawQuery(sql, new String[]{String.valueOf(status)});
        try {
            while (cursor.moveToNext()) {
                reports.add(fromCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        return reports;
    }

    public void updateStatus(int reportId, int status) {
        ContentValues values = new ContentValues();
        values.put("status", status);
        values.put("handled_at", DateUtil.now());
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.update("reports", values, "id=?", new String[]{String.valueOf(reportId)});
    }

    private ReportBean fromCursor(Cursor cursor) {
        ReportBean report = new ReportBean();
        report.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        report.setReporterId(cursor.getInt(cursor.getColumnIndexOrThrow("reporter_id")));
        report.setTargetPostId(cursor.getInt(cursor.getColumnIndexOrThrow("target_post_id")));
        report.setReason(cursor.getString(cursor.getColumnIndexOrThrow("reason")));
        report.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow("status")));
        report.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
        report.setHandledAt(cursor.getString(cursor.getColumnIndexOrThrow("handled_at")));
        report.setReporterName(cursor.getString(cursor.getColumnIndexOrThrow("reporter_name")));
        report.setPostContent(cursor.getString(cursor.getColumnIndexOrThrow("post_content")));
        return report;
    }
}
