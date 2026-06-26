package com.example.mobileweibo.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class WeiboDbHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "mobile_weibo.db";
    public static final int DB_VERSION = 2;

    public WeiboDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "username TEXT UNIQUE NOT NULL," +
                "password TEXT NOT NULL," +
                "nickname TEXT," +
                "role TEXT NOT NULL," +
                "level INTEGER DEFAULT 1," +
                "score INTEGER DEFAULT 0," +
                "avatar_path TEXT," +
                "signature TEXT," +
                "follow_count INTEGER DEFAULT 0," +
                "fan_count INTEGER DEFAULT 0," +
                "status INTEGER DEFAULT 1," +
                "created_at TEXT)");

        db.execSQL("CREATE TABLE posts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "content TEXT NOT NULL," +
                "image_path TEXT," +
                "topic_text TEXT," +
                "like_count INTEGER DEFAULT 0," +
                "comment_count INTEGER DEFAULT 0," +
                "repost_count INTEGER DEFAULT 0," +
                "source_post_id INTEGER DEFAULT 0," +
                "status INTEGER DEFAULT 1," +
                "created_at TEXT," +
                "updated_at TEXT)");

        db.execSQL("CREATE TABLE comments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "post_id INTEGER NOT NULL," +
                "user_id INTEGER NOT NULL," +
                "content TEXT NOT NULL," +
                "status INTEGER DEFAULT 1," +
                "created_at TEXT)");

        db.execSQL("CREATE TABLE follows (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "followed_user_id INTEGER NOT NULL," +
                "created_at TEXT," +
                "UNIQUE(user_id, followed_user_id))");

        db.execSQL("CREATE TABLE topics (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT UNIQUE NOT NULL," +
                "heat INTEGER DEFAULT 0," +
                "created_at TEXT)");

        db.execSQL("CREATE TABLE post_topics (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "post_id INTEGER NOT NULL," +
                "topic_id INTEGER NOT NULL," +
                "UNIQUE(post_id, topic_id))");

        db.execSQL("CREATE TABLE notifications (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "receiver_user_id INTEGER NOT NULL," +
                "type TEXT NOT NULL," +
                "actor_user_id INTEGER NOT NULL," +
                "post_id INTEGER DEFAULT 0," +
                "content TEXT," +
                "is_read INTEGER DEFAULT 0," +
                "created_at TEXT)");

        db.execSQL("CREATE TABLE likes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "post_id INTEGER NOT NULL," +
                "user_id INTEGER NOT NULL," +
                "created_at TEXT," +
                "UNIQUE(post_id, user_id))");

        db.execSQL("INSERT INTO users(username,password,nickname,role,level,score,avatar_path,signature,follow_count,fan_count,status,created_at) VALUES" +
                "('admin','123456','管理员','admin',3,80,'','负责内容审核与热搜维护',0,0,1,'2026-06-26 09:00')," +
                "('user1','123456','普通用户一号','user',1,0,'','记录课程实践的每一步',1,1,1,'2026-06-26 09:05')," +
                "('user2','123456','活跃用户二号','user',2,25,'','喜欢图文分享和话题讨论',1,1,1,'2026-06-26 09:10')");

        db.execSQL("INSERT INTO topics(name,heat,created_at) VALUES" +
                "('课程实践', 12, '2026-06-26 09:20')," +
                "('SQLite', 8, '2026-06-26 09:25')," +
                "('热搜广场', 5, '2026-06-26 09:30')");

        db.execSQL("INSERT INTO follows(user_id,followed_user_id,created_at) VALUES" +
                "(2,3,'2026-06-26 09:40')," +
                "(3,2,'2026-06-26 09:45')");

        db.execSQL("INSERT INTO posts(user_id,content,image_path,topic_text,like_count,comment_count,repost_count,source_post_id,status,created_at,updated_at) VALUES" +
                "(2,'欢迎来到手机微博课程实践，这是第一条测试微博。 #课程实践#','', '#课程实践#',2,1,0,0,1,'2026-06-26 10:00','2026-06-26 10:00')," +
                "(3,'SQLite 持久化已经准备好，发帖和评论都会写入本地数据库。 #SQLite#','', '#SQLite#',1,1,0,0,1,'2026-06-26 10:10','2026-06-26 10:10')");

        db.execSQL("INSERT INTO post_topics(post_id,topic_id) VALUES(1,1),(2,2)");

        db.execSQL("INSERT INTO comments(post_id,user_id,content,status,created_at) VALUES" +
                "(1,3,'评论功能也会保存到 comments 表。',1,'2026-06-26 10:20')," +
                "(2,2,'管理员可以在后台删除微博或评论。',1,'2026-06-26 10:25')");

        db.execSQL("INSERT INTO likes(post_id,user_id,created_at) VALUES" +
                "(1,2,'2026-06-26 10:30')," +
                "(1,3,'2026-06-26 10:31')," +
                "(2,2,'2026-06-26 10:32')");

        db.execSQL("INSERT INTO notifications(receiver_user_id,type,actor_user_id,post_id,content,is_read,created_at) VALUES" +
                "(2,'comment',3,1,'活跃用户二号评论了你的动态',0,'2026-06-26 10:20')," +
                "(3,'like',2,2,'普通用户一号点赞了你的动态',0,'2026-06-26 10:32')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS comments");
        db.execSQL("DROP TABLE IF EXISTS likes");
        db.execSQL("DROP TABLE IF EXISTS notifications");
        db.execSQL("DROP TABLE IF EXISTS post_topics");
        db.execSQL("DROP TABLE IF EXISTS topics");
        db.execSQL("DROP TABLE IF EXISTS follows");
        db.execSQL("DROP TABLE IF EXISTS posts");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }
}
