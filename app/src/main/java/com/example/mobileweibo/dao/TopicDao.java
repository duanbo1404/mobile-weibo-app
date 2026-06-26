package com.example.mobileweibo.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import com.example.mobileweibo.db.WeiboDbHelper;
import com.example.mobileweibo.model.Topic;
import com.example.mobileweibo.util.DateUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TopicDao {
    private final WeiboDbHelper dbHelper;
    private static final Pattern TOPIC_PATTERN = Pattern.compile("#([^#\\s]{1,20})#");

    public TopicDao(Context context) {
        dbHelper = new WeiboDbHelper(context);
    }

    public String extractTopicText(String content) {
        List<String> names = extractTopicNames(content);
        if (names.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (String name : names) {
            if (builder.length() > 0) {
                builder.append(" ");
            }
            builder.append("#").append(name).append("#");
        }
        return builder.toString();
    }

    public void bindTopics(int postId, String content) {
        for (String topicName : extractTopicNames(content)) {
            int topicId = ensureTopic(topicName);
            if (topicId > 0) {
                ContentValues values = new ContentValues();
                values.put("post_id", postId);
                values.put("topic_id", topicId);
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                db.insert("post_topics", null, values);
                db.execSQL("UPDATE topics SET heat=heat+1 WHERE id=?", new Object[]{topicId});
            }
        }
    }

    public List<Topic> getHotTopics() {
        List<Topic> topics = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("topics", null, null, null, null, null, "heat DESC, id DESC");
        try {
            while (cursor.moveToNext()) {
                Topic topic = new Topic();
                topic.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                topic.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
                topic.setHeat(cursor.getInt(cursor.getColumnIndexOrThrow("heat")));
                topic.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
                topics.add(topic);
            }
        } finally {
            cursor.close();
        }
        return topics;
    }

    private int ensureTopic(String name) {
        if (TextUtils.isEmpty(name)) {
            return -1;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Cursor cursor = db.query("topics", new String[]{"id"}, "name=?",
                new String[]{name}, null, null, null);
        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            }
        } finally {
            cursor.close();
        }
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("heat", 0);
        values.put("created_at", DateUtil.now());
        return (int) db.insert("topics", null, values);
    }

    private List<String> extractTopicNames(String content) {
        List<String> names = new ArrayList<>();
        if (TextUtils.isEmpty(content)) {
            return names;
        }
        Matcher matcher = TOPIC_PATTERN.matcher(content);
        while (matcher.find()) {
            String name = matcher.group(1).trim();
            if (!TextUtils.isEmpty(name) && !names.contains(name)) {
                names.add(name);
            }
        }
        return names;
    }
}
