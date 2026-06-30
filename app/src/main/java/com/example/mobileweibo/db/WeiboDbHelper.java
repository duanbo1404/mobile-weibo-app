package com.example.mobileweibo.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class WeiboDbHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "mobile_weibo.db";
    public static final int DB_VERSION = 6;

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
                "visibility TEXT DEFAULT 'public'," +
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

        createFavoritesTable(db);

        db.execSQL("CREATE TABLE messages (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "sender_id INTEGER NOT NULL," +
                "receiver_id INTEGER NOT NULL," +
                "content TEXT NOT NULL," +
                "is_read INTEGER DEFAULT 0," +
                "created_at TEXT)");

        db.execSQL("CREATE TABLE reports (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "reporter_id INTEGER NOT NULL," +
                "target_post_id INTEGER NOT NULL," +
                "reason TEXT NOT NULL," +
                "status INTEGER DEFAULT 0," +
                "created_at TEXT," +
                "handled_at TEXT)");

        createDraftsTable(db);
        createHistoryTable(db);

        seedDemoData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            dropAllTables(db);
            onCreate(db);
            return;
        }
        if (oldVersion < 5) {
            createFavoritesTable(db);
        }
        if (oldVersion < 6) {
            createDraftsTable(db);
            createHistoryTable(db);
        }
        if (oldVersion < 4) {
            seedDemoData(db);
        } else if (oldVersion < 5) {
            seedFavoriteData(db);
        }
    }

    private void dropAllTables(SQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS comments");
        db.execSQL("DROP TABLE IF EXISTS reports");
        db.execSQL("DROP TABLE IF EXISTS messages");
        db.execSQL("DROP TABLE IF EXISTS view_history");
        db.execSQL("DROP TABLE IF EXISTS drafts");
        db.execSQL("DROP TABLE IF EXISTS favorites");
        db.execSQL("DROP TABLE IF EXISTS likes");
        db.execSQL("DROP TABLE IF EXISTS notifications");
        db.execSQL("DROP TABLE IF EXISTS post_topics");
        db.execSQL("DROP TABLE IF EXISTS topics");
        db.execSQL("DROP TABLE IF EXISTS follows");
        db.execSQL("DROP TABLE IF EXISTS posts");
        db.execSQL("DROP TABLE IF EXISTS users");
    }

    private void seedDemoData(SQLiteDatabase db) {
        insertUserIfAbsent(db, "admin", "123456", "微博管理员", "admin", 4, 120,
                "负责内容审核、举报处理和热搜维护", 3, 8, "2026-06-26 09:00");
        insertUserIfAbsent(db, "user1", "123456", "Steven同学", "user", 2, 35,
                "记录移动应用开发课程实践的每一步", 5, 6, "2026-06-26 09:05");
        insertUserIfAbsent(db, "user2", "123456", "产品体验官", "user", 3, 70,
                "喜欢图文分享、话题讨论和交互优化", 4, 9, "2026-06-26 09:10");
        insertUserIfAbsent(db, "campus", "123456", "校园新鲜事", "user", 3, 66,
                "同城校园动态与学习生活分享", 2, 14, "2026-06-26 09:15");
        insertUserIfAbsent(db, "tech", "123456", "数码观察员", "user", 4, 130,
                "关注 Android、SQLite 与产品设计", 6, 18, "2026-06-26 09:18");
        insertUserIfAbsent(db, "sports", "123456", "篮球大历史", "user", 4, 160,
                "体育热点、赛事讨论和精彩瞬间", 7, 22, "2026-06-26 09:21");

        insertTopicIfAbsent(db, "课程实践", 96, "2026-06-26 09:20");
        insertTopicIfAbsent(db, "SQLite", 88, "2026-06-26 09:25");
        insertTopicIfAbsent(db, "热搜广场", 138, "2026-06-26 09:30");
        insertTopicIfAbsent(db, "Android Studio", 76, "2026-06-26 09:35");
        insertTopicIfAbsent(db, "同城生活", 63, "2026-06-26 09:40");
        insertTopicIfAbsent(db, "世界杯", 152, "2026-06-26 09:45");
        insertTopicIfAbsent(db, "高考加油", 71, "2026-06-26 09:50");
        insertTopicIfAbsent(db, "数码科技", 105, "2026-06-26 09:55");

        insertFollowIfAbsent(db, "user1", "user2", "2026-06-26 10:00");
        insertFollowIfAbsent(db, "user1", "campus", "2026-06-26 10:01");
        insertFollowIfAbsent(db, "user1", "tech", "2026-06-26 10:02");
        insertFollowIfAbsent(db, "user1", "sports", "2026-06-26 10:03");
        insertFollowIfAbsent(db, "user2", "user1", "2026-06-26 10:04");
        insertFollowIfAbsent(db, "user2", "tech", "2026-06-26 10:05");
        insertFollowIfAbsent(db, "campus", "user1", "2026-06-26 10:06");
        insertFollowIfAbsent(db, "tech", "user1", "2026-06-26 10:07");

        int postCourse = insertPostIfAbsent(db, "user1",
                "今天把手机微博 APP 的首页、发布、评论和 SQLite 持久化串起来了，终于不是空白页面了。 #课程实践#",
                "课程实践", 32, 8, 4, 0, "public", "2026-06-26 10:20");
        int postDb = insertPostIfAbsent(db, "user2",
                "数据库初始化数据已写入，第一次打开也能看到热搜、私信、通知和互动记录。 #SQLite#",
                "SQLite", 41, 12, 5, 0, "public", "2026-06-26 10:28");
        int postCampus = insertPostIfAbsent(db, "campus",
                "同城校园墙：图书馆三楼今晚还有自习座位，期末周一起加油。 #同城生活#",
                "同城生活", 27, 6, 2, 0, "public", "2026-06-26 10:36");
        int postStudio = insertPostIfAbsent(db, "tech",
                "Android Studio 的 Logcat 和 Database Inspector 很适合检查本地数据，调试 SQLite 会轻松很多。 #Android Studio#",
                "Android Studio", 58, 15, 7, 0, "public", "2026-06-26 10:44");
        int postWorldCup = insertPostIfAbsent(db, "sports",
                "世界杯话题持续升温，今晚的讨论区已经准备好了，欢迎来聊你支持的球队。 #世界杯#",
                "世界杯", 86, 24, 11, 0, "public", "2026-06-26 10:52");
        int postNotice = insertPostIfAbsent(db, "admin",
                "社区公告：欢迎文明发言，支持点赞、评论、转发、私信和举报，管理员后台可完成内容审核。 #热搜广场#",
                "热搜广场", 45, 10, 3, 0, "public", "2026-06-26 11:00");
        int postPublish = insertPostIfAbsent(db, "user1",
                "发布页支持公开、粉丝可见和私密草稿，课程验收时可以演示完整流程。 #课程实践#",
                "课程实践", 35, 7, 6, 0, "public", "2026-06-26 11:12");
        int postDigital = insertPostIfAbsent(db, "tech",
                "数码科技榜更新：折叠屏、AI 手机和本地数据库性能优化都很热，做 App 时可以作为话题素材。 #数码科技#",
                "数码科技", 64, 16, 8, 0, "public", "2026-06-26 11:25");
        int postRepost = insertPostIfAbsent(db, "user2",
                "转发动态 //@ Steven同学: 今天把手机微博 APP 的首页、发布、评论和 SQLite 持久化串起来了，终于不是空白页面了。 #课程实践#",
                "课程实践", 19, 4, 1, postCourse, "public", "2026-06-26 11:38");

        insertCommentIfAbsent(db, postCourse, "user2", "首页底栏已经有微博味道了，下一步可以继续打磨卡片细节。", "2026-06-26 11:45");
        insertCommentIfAbsent(db, postCourse, "tech", "建议把主题色统一放在 colors.xml，后面换肤会很方便。", "2026-06-26 11:47");
        insertCommentIfAbsent(db, postDb, "user1", "这个初始化数据很关键，老师第一次运行就能看到完整效果。", "2026-06-26 11:50");
        insertCommentIfAbsent(db, postStudio, "admin", "调试时也可以查看 app 的数据库文件，确认表结构和数据字典一致。", "2026-06-26 11:54");
        insertCommentIfAbsent(db, postWorldCup, "campus", "这个话题可以放到发现页热搜里，页面会更像真实微博。", "2026-06-26 12:02");

        insertLikeIfAbsent(db, postCourse, "admin", "2026-06-26 12:05");
        insertLikeIfAbsent(db, postCourse, "user2", "2026-06-26 12:06");
        insertLikeIfAbsent(db, postCourse, "tech", "2026-06-26 12:07");
        insertLikeIfAbsent(db, postDb, "user1", "2026-06-26 12:08");
        insertLikeIfAbsent(db, postStudio, "user1", "2026-06-26 12:09");
        insertLikeIfAbsent(db, postWorldCup, "user1", "2026-06-26 12:10");
        insertLikeIfAbsent(db, postDigital, "user2", "2026-06-26 12:11");
        seedFavoriteData(db);

        insertNotificationIfAbsent(db, "user1", "comment", "user2", postCourse,
                "评论了你的动态", 0, "2026-06-26 11:45");
        insertNotificationIfAbsent(db, "user1", "comment", "tech", postCourse,
                "评论了你的动态", 0, "2026-06-26 11:47");
        insertNotificationIfAbsent(db, "user1", "like", "admin", postCourse,
                "点赞了你的动态", 0, "2026-06-26 12:05");
        insertNotificationIfAbsent(db, "user1", "repost", "user2", postRepost,
                "转发了你的动态", 0, "2026-06-26 11:38");
        insertNotificationIfAbsent(db, "user2", "comment", "user1", postDb,
                "评论了你的动态", 0, "2026-06-26 11:50");
        insertNotificationIfAbsent(db, "tech", "like", "user1", postStudio,
                "点赞了你的动态", 0, "2026-06-26 12:09");

        insertMessageIfAbsent(db, "user2", "user1",
                "我刚看了你的课程实践动态，首页比之前丰富多了。", 0, "2026-06-26 12:12");
        insertMessageIfAbsent(db, "user1", "user2",
                "谢谢！我正在继续优化底栏图标和消息入口。", 1, "2026-06-26 12:15");
        insertMessageIfAbsent(db, "admin", "user1",
                "记得测试举报处理和内容管理流程，验收时会比较完整。", 0, "2026-06-26 12:18");
        insertMessageIfAbsent(db, "tech", "user1",
                "如果要查 SQLite，可以用 Android Studio 的 App Inspection。", 0, "2026-06-26 12:21");
        insertMessageIfAbsent(db, "campus", "user1",
                "同城生活话题已经放到发现页了，可以点进去看关联动态。", 1, "2026-06-26 12:25");

        insertReportIfAbsent(db, "user1", postNotice,
                "示例举报：测试管理员审核流程", 0, "2026-06-26 12:30", "");
    }

    private void createFavoritesTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS favorites (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "post_id INTEGER NOT NULL," +
                "created_at TEXT," +
                "UNIQUE(user_id, post_id))");
    }

    private void createDraftsTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS drafts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "content TEXT NOT NULL," +
                "image_path TEXT," +
                "visibility TEXT DEFAULT 'public'," +
                "created_at TEXT," +
                "updated_at TEXT)");
    }

    private void createHistoryTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS view_history (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "post_id INTEGER NOT NULL," +
                "viewed_at TEXT," +
                "UNIQUE(user_id, post_id))");
    }

    private void seedFavoriteData(SQLiteDatabase db) {
        insertFavoriteIfAbsent(db, "user1", "数据库初始化数据已写入，第一次打开也能看到热搜、私信、通知和互动记录。 #SQLite#",
                "2026-06-26 12:35");
        insertFavoriteIfAbsent(db, "user1", "Android Studio 的 Logcat 和 Database Inspector 很适合检查本地数据，调试 SQLite 会轻松很多。 #Android Studio#",
                "2026-06-26 12:36");
        insertFavoriteIfAbsent(db, "user2", "今天把手机微博 APP 的首页、发布、评论和 SQLite 持久化串起来了，终于不是空白页面了。 #课程实践#",
                "2026-06-26 12:37");
    }

    private void insertUserIfAbsent(SQLiteDatabase db, String username, String password, String nickname,
                                    String role, int level, int score, String signature,
                                    int followCount, int fanCount, String createdAt) {
        if (getIdByValue(db, "users", "username", username) > 0) {
            return;
        }
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("password", password);
        values.put("nickname", nickname);
        values.put("role", role);
        values.put("level", level);
        values.put("score", score);
        values.put("avatar_path", "");
        values.put("signature", signature);
        values.put("follow_count", followCount);
        values.put("fan_count", fanCount);
        values.put("status", 1);
        values.put("created_at", createdAt);
        db.insert("users", null, values);
    }

    private void insertTopicIfAbsent(SQLiteDatabase db, String name, int heat, String createdAt) {
        if (getIdByValue(db, "topics", "name", name) > 0) {
            return;
        }
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("heat", heat);
        values.put("created_at", createdAt);
        db.insert("topics", null, values);
    }

    private void insertFollowIfAbsent(SQLiteDatabase db, String username, String followedUsername, String createdAt) {
        int userId = getIdByValue(db, "users", "username", username);
        int followedUserId = getIdByValue(db, "users", "username", followedUsername);
        if (userId <= 0 || followedUserId <= 0) {
            return;
        }
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("followed_user_id", followedUserId);
        values.put("created_at", createdAt);
        db.insertWithOnConflict("follows", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private int insertPostIfAbsent(SQLiteDatabase db, String username, String content, String topicName,
                                   int likeCount, int commentCount, int repostCount, int sourcePostId,
                                   String visibility, String createdAt) {
        int existingId = getIdByValue(db, "posts", "content", content);
        if (existingId > 0) {
            bindPostTopic(db, existingId, topicName);
            return existingId;
        }
        int userId = getIdByValue(db, "users", "username", username);
        if (userId <= 0) {
            return -1;
        }
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("content", content);
        values.put("image_path", "");
        values.put("topic_text", topicName == null || topicName.isEmpty() ? "" : "#" + topicName + "#");
        values.put("like_count", likeCount);
        values.put("comment_count", commentCount);
        values.put("repost_count", repostCount);
        values.put("source_post_id", sourcePostId);
        values.put("visibility", visibility);
        values.put("status", 1);
        values.put("created_at", createdAt);
        values.put("updated_at", createdAt);
        long postId = db.insert("posts", null, values);
        if (postId > 0) {
            bindPostTopic(db, (int) postId, topicName);
        }
        return (int) postId;
    }

    private void bindPostTopic(SQLiteDatabase db, int postId, String topicName) {
        if (postId <= 0 || topicName == null || topicName.isEmpty()) {
            return;
        }
        int topicId = getIdByValue(db, "topics", "name", topicName);
        if (topicId <= 0) {
            return;
        }
        ContentValues values = new ContentValues();
        values.put("post_id", postId);
        values.put("topic_id", topicId);
        db.insertWithOnConflict("post_topics", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private void insertCommentIfAbsent(SQLiteDatabase db, int postId, String username, String content, String createdAt) {
        if (postId <= 0 || getIdByValue(db, "comments", "content", content) > 0) {
            return;
        }
        int userId = getIdByValue(db, "users", "username", username);
        if (userId <= 0) {
            return;
        }
        ContentValues values = new ContentValues();
        values.put("post_id", postId);
        values.put("user_id", userId);
        values.put("content", content);
        values.put("status", 1);
        values.put("created_at", createdAt);
        db.insert("comments", null, values);
    }

    private void insertLikeIfAbsent(SQLiteDatabase db, int postId, String username, String createdAt) {
        int userId = getIdByValue(db, "users", "username", username);
        if (postId <= 0 || userId <= 0) {
            return;
        }
        ContentValues values = new ContentValues();
        values.put("post_id", postId);
        values.put("user_id", userId);
        values.put("created_at", createdAt);
        db.insertWithOnConflict("likes", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private void insertFavoriteIfAbsent(SQLiteDatabase db, String username, String postContent, String createdAt) {
        int userId = getIdByValue(db, "users", "username", username);
        int postId = getIdByValue(db, "posts", "content", postContent);
        if (userId <= 0 || postId <= 0) {
            return;
        }
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("post_id", postId);
        values.put("created_at", createdAt);
        db.insertWithOnConflict("favorites", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private void insertNotificationIfAbsent(SQLiteDatabase db, String receiverUsername, String type,
                                            String actorUsername, int postId, String content,
                                            int isRead, String createdAt) {
        int receiverId = getIdByValue(db, "users", "username", receiverUsername);
        int actorId = getIdByValue(db, "users", "username", actorUsername);
        if (receiverId <= 0 || actorId <= 0 ||
                notificationExists(db, receiverId, actorId, type, postId, content)) {
            return;
        }
        ContentValues values = new ContentValues();
        values.put("receiver_user_id", receiverId);
        values.put("type", type);
        values.put("actor_user_id", actorId);
        values.put("post_id", postId);
        values.put("content", content);
        values.put("is_read", isRead);
        values.put("created_at", createdAt);
        db.insert("notifications", null, values);
    }

    private boolean notificationExists(SQLiteDatabase db, int receiverId, int actorId,
                                       String type, int postId, String content) {
        Cursor cursor = db.query("notifications", new String[]{"id"},
                "receiver_user_id=? AND actor_user_id=? AND type=? AND post_id=? AND content=?",
                new String[]{String.valueOf(receiverId), String.valueOf(actorId), type,
                        String.valueOf(postId), content}, null, null, null);
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    private void insertMessageIfAbsent(SQLiteDatabase db, String senderUsername, String receiverUsername,
                                       String content, int isRead, String createdAt) {
        int senderId = getIdByValue(db, "users", "username", senderUsername);
        int receiverId = getIdByValue(db, "users", "username", receiverUsername);
        if (senderId <= 0 || receiverId <= 0 || getIdByValue(db, "messages", "content", content) > 0) {
            return;
        }
        ContentValues values = new ContentValues();
        values.put("sender_id", senderId);
        values.put("receiver_id", receiverId);
        values.put("content", content);
        values.put("is_read", isRead);
        values.put("created_at", createdAt);
        db.insert("messages", null, values);
    }

    private void insertReportIfAbsent(SQLiteDatabase db, String reporterUsername, int postId, String reason,
                                      int status, String createdAt, String handledAt) {
        int reporterId = getIdByValue(db, "users", "username", reporterUsername);
        if (reporterId <= 0 || postId <= 0 || getIdByValue(db, "reports", "reason", reason) > 0) {
            return;
        }
        ContentValues values = new ContentValues();
        values.put("reporter_id", reporterId);
        values.put("target_post_id", postId);
        values.put("reason", reason);
        values.put("status", status);
        values.put("created_at", createdAt);
        values.put("handled_at", handledAt);
        db.insert("reports", null, values);
    }

    private int getIdByValue(SQLiteDatabase db, String table, String column, String value) {
        Cursor cursor = db.query(table, new String[]{"id"}, column + "=?",
                new String[]{value}, null, null, null);
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : -1;
        } finally {
            cursor.close();
        }
    }
}
