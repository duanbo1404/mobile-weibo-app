package com.example.mobileweibo.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.adapter.PostAdapter;
import com.example.mobileweibo.dao.CommentDao;
import com.example.mobileweibo.adapter.TextRowAdapter;
import com.example.mobileweibo.dao.FavoriteDao;
import com.example.mobileweibo.dao.FollowDao;
import com.example.mobileweibo.dao.MessageDao;
import com.example.mobileweibo.dao.NotificationDao;
import com.example.mobileweibo.dao.PostDao;
import com.example.mobileweibo.dao.UserDao;
import com.example.mobileweibo.model.NotificationItem;
import com.example.mobileweibo.model.Post;
import com.example.mobileweibo.model.User;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class FeedActivity extends AppCompatActivity {
    private int userId;
    private String username;
    private String role;
    private PostDao postDao;
    private CommentDao commentDao;
    private FavoriteDao favoriteDao;
    private FollowDao followDao;
    private NotificationDao notificationDao;
    private MessageDao messageDao;
    private UserDao userDao;
    private final List<Post> posts = new ArrayList<>();
    private final List<NotificationItem> notifications = new ArrayList<>();
    private final List<Integer> messageTargetIds = new ArrayList<>();
    private PostAdapter postAdapter;
    private EditText searchEdit;
    private TextView titleText;
    private TextView followText;
    private View menuButton;
    private View recommendTab;
    private View followTab;
    private View recommendUnderline;
    private View followUnderline;
    private Button notificationBackButton;
    private TextView unreadBadgeText;
    private ListView listView;
    private View searchBar;
    private String mode = "home";
    private static final int PAGE_SIZE = 20;
    private int currentOffset = 0;
    private boolean isLoading = false;
    private boolean hasMore = true;
    private View footerLoading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feed);

        userId = getIntent().getIntExtra("userId", -1);
        username = getIntent().getStringExtra("username");
        role = getIntent().getStringExtra("role");
        postDao = new PostDao(this);
        commentDao = new CommentDao(this);
        favoriteDao = new FavoriteDao(this);
        followDao = new FollowDao(this);
        notificationDao = new NotificationDao(this);
        messageDao = new MessageDao(this);
        userDao = new UserDao(this);

        titleText = findViewById(R.id.textFeedTitle);
        followText = findViewById(R.id.buttonFollowFeed);
        searchEdit = findViewById(R.id.editSearch);
        listView = findViewById(R.id.listPosts);
        searchBar = findViewById(R.id.layoutSearchBar);
        menuButton = findViewById(R.id.buttonMenu);
        recommendTab = findViewById(R.id.layoutRecommendTab);
        followTab = findViewById(R.id.layoutFollowTab);
        recommendUnderline = findViewById(R.id.viewRecommendUnderline);
        followUnderline = findViewById(R.id.viewFollowUnderline);
        notificationBackButton = findViewById(R.id.buttonNotificationBack);
        Button searchButton = findViewById(R.id.buttonSearch);
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        unreadBadgeText = findViewById(R.id.textUnreadBadge);

        postAdapter = new PostAdapter(this, posts, isAdmin(), new PostAdapter.OnPostActionListener() {
            @Override
            public void onFollow(Post post) {
                followAuthor(post);
            }
            @Override
            public void onDelete(Post post) {
                confirmDelete(post);
            }

            @Override
            public void onLike(Post post) {
                likePost(post);
            }

            @Override
            public void onRepost(Post post) {
                showRepostDialog(post);
            }

            @Override
            public void onFavorite(Post post) {
                favoritePost(post);
            }

            @Override
            public void onOpen(Post post) {
                openDetail(post.getId());
            }

            @Override
            public void onComment(Post post) {
                showCommentDialog(post);
            }

            @Override
            public void onTopic(Post post) {
                showTopicPosts(post);
            }
        }, isAdmin(), userId);

        menuButton.setOnClickListener(v -> showMenu(menuButton));
        notificationBackButton.setOnClickListener(v -> loadMessages());
        unreadBadgeText.setOnClickListener(v -> startActivity(new Intent(this, PublishPostActivity.class)
                .putExtra("userId", userId)));
        recommendTab.setOnClickListener(v -> {
            if (mode.equals("follow")) {
                recommendTab.requestFocus();
            }
            switchMode("home");
        });
        followTab.setOnClickListener(v -> {
            if (mode.equals("home")) {
                followTab.requestFocus();
            }
            switchMode("follow");
        });
        searchButton.setOnClickListener(v -> loadCurrentMode());
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navHome) {
                switchMode("home");
                return true;
            }
            if (itemId == R.id.navDiscover) {
                switchMode("discover");
                return true;
            }
            if (itemId == R.id.navPublish) {
                startActivity(new Intent(this, PublishPostActivity.class)
                        .putExtra("userId", userId));
                return false;
            }
            if (itemId == R.id.navMessage) {
                switchMode("message");
                return true;
            }
            if (itemId == R.id.navMine) {
                openProfile();
                return false;
            }
            return false;
        });

        switchMode("home");

        // add footer for scroll-to-load-more
        footerLoading = getLayoutInflater().inflate(R.layout.item_loading_footer, null);
        listView.addFooterView(footerLoading, null, false);
        listView.setOnScrollListener(new android.widget.AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(android.widget.AbsListView view, int scrollState) {}

            @Override
            public void onScroll(android.widget.AbsListView view, int firstVisibleItem,
                                 int visibleItemCount, int totalItemCount) {
                if (!isLoading && hasMore && totalItemCount > 0
                        && (firstVisibleItem + visibleItemCount) >= totalItemCount - 1) {
                    loadMore();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCurrentMode();
    }

    private void switchMode(String newMode) {
        mode = newMode;
        if ("home".equals(mode)) {
            searchBar.setVisibility(View.GONE);
            recommendTab.setVisibility(View.VISIBLE);
            followTab.setVisibility(View.VISIBLE);
            // 推荐 active
            titleText.setTextColor(0xFF1F2937);
            titleText.setTextSize(22);
            titleText.setTypeface(null, android.graphics.Typeface.BOLD);
            recommendUnderline.setVisibility(View.VISIBLE);
            // 关注 inactive
            followText.setTextColor(0xFF9CA3AF);
            followText.setTypeface(null, android.graphics.Typeface.NORMAL);
            followUnderline.setVisibility(View.GONE);
            loadPosts();
        } else if ("follow".equals(mode)) {
            searchBar.setVisibility(View.GONE);
            recommendTab.setVisibility(View.VISIBLE);
            followTab.setVisibility(View.VISIBLE);
            // 推荐 inactive
            titleText.setTextColor(0xFF9CA3AF);
            titleText.setTypeface(null, android.graphics.Typeface.NORMAL);
            recommendUnderline.setVisibility(View.GONE);
            // 关注 active
            followText.setTextColor(0xFF1F2937);
            followText.setTypeface(null, android.graphics.Typeface.BOLD);
            followUnderline.setVisibility(View.VISIBLE);
            loadFollowChannel();
        } else if ("discover".equals(mode)) {
            searchEdit.setHint("搜索话题");
            searchBar.setVisibility(View.VISIBLE);
            recommendTab.setVisibility(View.GONE);
            followTab.setVisibility(View.GONE);
            loadCurrentMode();
        } else if ("message".equals(mode)) {
            searchBar.setVisibility(View.GONE);
            recommendTab.setVisibility(View.GONE);
            followTab.setVisibility(View.GONE);
            loadCurrentMode();
        }
    }

    private void loadCurrentMode() {
        if ("discover".equals(mode)) {
            titleText.setText("发现");
            loadDiscover();
        } else if ("message".equals(mode)) {
            titleText.setText("消息");
            loadMessages();
        } else if ("follow".equals(mode)) {
            loadFollowChannel();
        } else {
            loadPosts();
        }
    }

    private void loadPosts() {
        unreadBadgeText.setText("发布动态");
        String keyword = searchEdit.getText().toString().trim();
        posts.clear();
        if (TextUtils.isEmpty(keyword)) {
            posts.addAll(postDao.getFollowPosts(userId));
            if (posts.isEmpty()) {
                posts.addAll(postDao.getHotPosts(userId));
            }
        } else {
            posts.addAll(postDao.searchPosts(keyword, userId));
        }
        bindPostList();
    }

    private void bindPostList() {
        listView.setAdapter(postAdapter);
        listView.setOnItemClickListener((parent, view, position, id) -> openDetail(posts.get(position).getId()));
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Post post = posts.get(position);
            if (isAdmin() || post.getUserId() == userId) {
                confirmDelete(post);
                return true;
            }
            return false;
        });
        postAdapter.notifyDataSetChanged();
    }

    private void loadFollowChannel() {
        unreadBadgeText.setText("发布动态");
        currentOffset = 0;
        hasMore = true;
        posts.clear();
        List<Post> loaded = postDao.getFollowPostsPaged(userId, 0, PAGE_SIZE);
        posts.addAll(loaded);
        if (loaded.size() < PAGE_SIZE) {
            hasMore = false;
        }
        currentOffset = posts.size();
        bindPostList();
        updateFooter();
    }

    private void loadHotChannel() {
        switchMode("home");
        posts.clear();
        posts.addAll(postDao.getHotPosts(userId));
        bindPostList();
    }

    private void loadRealtimeChannel() {
        switchMode("home");
        posts.clear();
        posts.addAll(postDao.getVisiblePosts(userId));
        bindPostList();
    }

    private void loadTopicChannel(String title, String topic) {
        switchMode("home");
        posts.clear();
        posts.addAll(postDao.getPostsByTopic(topic, userId));
        if (posts.isEmpty()) {
            posts.addAll(postDao.searchPosts(topic, userId));
        }

        bindPostList();
    }

    private void loadDiscover() {
        unreadBadgeText.setText("发布动态");
        String keyword = searchEdit.getText().toString().trim();
        currentOffset = 0;
        hasMore = true;
        posts.clear();
        List<Post> loaded;
        if (TextUtils.isEmpty(keyword)) {
            loaded = postDao.getVisiblePostsPaged(userId, 0, PAGE_SIZE);
        } else {
            loaded = postDao.searchPosts(keyword, userId);
            hasMore = false;
        }
        posts.addAll(loaded);
        if (loaded.size() < PAGE_SIZE) {
            hasMore = false;
        }
        currentOffset = posts.size();
        bindPostList();
        updateFooter();
    }

    private void loadMore() {
        if (isLoading || !hasMore) return;
        isLoading = true;
        updateFooter();

        listView.postDelayed(() -> {
            List<Post> loaded;
            if ("discover".equals(mode)) {
                String keyword = searchEdit.getText().toString().trim();
                if (TextUtils.isEmpty(keyword)) {
                    loaded = postDao.getVisiblePostsPaged(userId, currentOffset, PAGE_SIZE);
                } else {
                    loaded = new ArrayList<>();
                }
            } else if ("follow".equals(mode)) {
                loaded = postDao.getFollowPostsPaged(userId, currentOffset, PAGE_SIZE);
            } else {
                loaded = postDao.getVisiblePostsPaged(userId, currentOffset, PAGE_SIZE);
            }
            if (loaded.size() < PAGE_SIZE) {
                hasMore = false;
            }
            posts.addAll(loaded);
            currentOffset += loaded.size();
            isLoading = false;
            postAdapter.notifyDataSetChanged();
            updateFooter();
        }, 300);
    }

    private void updateFooter() {
        if (footerLoading == null) return;
        TextView tv = footerLoading.findViewById(R.id.textLoadingFooter);
        if (tv == null) return;
        if (isLoading) {
            tv.setText("加载中...");
            tv.setVisibility(View.VISIBLE);
        } else if (!hasMore) {
            tv.setText("— 已经到底了 —");
            tv.setVisibility(View.VISIBLE);
        } else {
            tv.setVisibility(View.GONE);
        }
    }

    private void loadMessages() {
        unreadBadgeText.setText("发布动态");
        menuButton.setVisibility(View.VISIBLE);
        unreadBadgeText.setVisibility(View.VISIBLE);
        notificationBackButton.setVisibility(View.GONE);
        notifications.clear();
        messageTargetIds.clear();
        notifications.addAll(notificationDao.getNotifications(userId));
        List<TextRowAdapter.Row> rows = new ArrayList<>();
        rows.add(new TextRowAdapter.Row("@", "@我的", "查看提到我的动态与评论", ""));
        rows.add(new TextRowAdapter.Row("评", "评论", "新的评论会集中出现在这里", ""));
        rows.add(new TextRowAdapter.Row("赞", "赞", "收到的点赞提醒", ""));
        List<Integer> contactIds = messageDao.getRecentContactIds(userId);
        for (int targetId : contactIds) {
            User target = userDao.getById(targetId);
            if (target == null) {
                continue;
            }
            int unreadCount = messageDao.getUnreadCountFrom(userId, targetId);
            String badge = unreadCount > 0 ? String.valueOf(unreadCount) : "";
            rows.add(new TextRowAdapter.Row("信", "私信 · " + target.getDisplayName(),
                    unreadCount > 0 ? "有 " + unreadCount + " 条未读消息，点击进入会话" : "点击进入私信会话",
                    badge));
            messageTargetIds.add(targetId);
        }
        if (messageTargetIds.isEmpty()) {
            rows.add(new TextRowAdapter.Row("信", "私信", "还没有私信，先去动态详情里找用户互动", ""));
        }
        for (NotificationItem item : notifications) {
            String readFlag = item.getIsRead() == 0 ? "未读" : "已读";
            rows.add(new TextRowAdapter.Row("通", item.getActorName() + " " + item.getContent(),
                    item.getCreatedAt(), readFlag));
        }
        listView.setAdapter(new TextRowAdapter(this, rows, TextRowAdapter.MODE_MESSAGE));
        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position == 0) {
                showNotificationType("mention", "@我的");
                return;
            }
            if (position == 1) {
                showNotificationType("comment", "评论");
                return;
            }
            if (position == 2) {
                showNotificationType("like", "赞");
                return;
            }
            int conversationIndex = position - 3;
            if (conversationIndex >= 0 && conversationIndex < messageTargetIds.size()) {
                openChat(messageTargetIds.get(conversationIndex));
                return;
            }
            if (messageTargetIds.isEmpty() && position == 3) {
                Toast.makeText(this, "暂无私信会话", Toast.LENGTH_SHORT).show();
                return;
            }
            int notificationIndex = position - 3 - Math.max(1, messageTargetIds.size());
            if (notificationIndex >= 0 && notificationIndex < notifications.size()) {
                NotificationItem item = notifications.get(notificationIndex);
                notificationDao.markRead(item.getId());
                if (item.getPostId() > 0) {
                    openDetail(item.getPostId());
                } else {
                    loadMessages();
                }
            }
        });
        listView.setOnItemLongClickListener(null);
    }

    private void showTopicPosts(Post post) {
        String topicText = post.getTopicText();
        if (TextUtils.isEmpty(topicText)) {
            Toast.makeText(this, "这条动态还没有绑定话题", Toast.LENGTH_SHORT).show();
            return;
        }
        String topic = topicText.replace("#", "").trim();
        if (TextUtils.isEmpty(topic)) {
            Toast.makeText(this, "这条动态还没有绑定话题", Toast.LENGTH_SHORT).show();
            return;
        }
        loadTopicChannel("话题", topic);
    }

    private void showPostActions(Post post) {
        List<String> actions = new ArrayList<>();
        actions.add("查看详情");
        actions.add("进入评论");
        actions.add(favoriteDao.isFavorite(userId, post.getId()) ? "已收藏" : "收藏动态");
        if (post.getUserId() != userId) {
            actions.add("私信作者");
            actions.add("举报此动态");
        }
        if (isAdmin() || post.getUserId() == userId) {
            actions.add("删除动态");
        }
        String[] items = actions.toArray(new String[0]);
        new AlertDialog.Builder(this)
                .setTitle(post.getAuthorName())
                .setItems(items, (dialog, which) -> {
                    String action = items[which];
                    if ("查看详情".equals(action) || "进入评论".equals(action)) {
                        openDetail(post.getId());
                    } else if ("收藏动态".equals(action) || "已收藏".equals(action)) {
                        favoritePost(post);
                    } else if ("私信作者".equals(action)) {
                        openChat(post.getUserId());
                    } else if ("举报此动态".equals(action)) {
                        openDetail(post.getId());
                    } else if ("删除动态".equals(action)) {
                        confirmDelete(post);
                    }
                })
                .show();
    }

    private void showCommentDialog(Post post) {
        EditText input = new EditText(this);
        input.setHint("写下你的评论");
        input.setMinLines(2);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        new AlertDialog.Builder(this)
                .setTitle("评论 @" + post.getAuthorName())
                .setView(input)
                .setPositiveButton("发送评论", (dialog, which) -> {
                    String content = input.getText().toString().trim();
                    if (TextUtils.isEmpty(content)) {
                        Toast.makeText(this, "评论不能为空", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    long id = commentDao.addComment(post.getId(), userId, content);
                    if (id > 0) {
                        Toast.makeText(this, "评论成功，积分 +3", Toast.LENGTH_SHORT).show();
                        loadCurrentMode();
                    } else {
                        Toast.makeText(this, "评论失败", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消评论", null)
                .show();
    }

    private void showNotificationType(String type, String title) {
        List<TextRowAdapter.Row> rows = new ArrayList<>();
        List<NotificationItem> filtered = new ArrayList<>();
        for (NotificationItem item : notifications) {
            if (type.equals(item.getType())) {
                filtered.add(item);
                String readFlag = item.getIsRead() == 0 ? "未读" : "已读";
                rows.add(new TextRowAdapter.Row("通", item.getActorName() + " " + item.getContent(),
                        item.getCreatedAt(), readFlag));
            }
        }
        if (rows.isEmpty()) {
            rows.add(new TextRowAdapter.Row("0", "暂无" + title + "消息", "有新互动时会出现在这里", ""));
        }
        titleText.setText(title);
        menuButton.setVisibility(View.GONE);
        unreadBadgeText.setVisibility(View.GONE);
        notificationBackButton.setVisibility(View.VISIBLE);
        listView.setAdapter(new TextRowAdapter(this, rows, TextRowAdapter.MODE_MESSAGE));
        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position < filtered.size()) {
                NotificationItem item = filtered.get(position);
                notificationDao.markRead(item.getId());
                if (item.getPostId() > 0) {
                    openDetail(item.getPostId());
                }
            }
        });
    }

    private void showMenu(View anchor) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        popupMenu.inflate(R.menu.menu_feed);
        MenuItem adminItem = popupMenu.getMenu().findItem(R.id.menuAdmin);
        adminItem.setVisible(isAdmin());
        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menuRefresh) {
                searchEdit.setText("");
                loadCurrentMode();
                return true;
            }
            if (id == R.id.menuProfile) {
                openProfile();
                return true;
            }
            if (id == R.id.menuAdmin) {
                startActivity(new Intent(this, AdminActivity.class)
                        .putExtra("userId", userId)
                        .putExtra("role", role));
                return true;
            }
            if (id == R.id.menuLogout) {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    private void openDetail(int postId) {
        Intent intent = new Intent(this, PostDetailActivity.class);
        intent.putExtra("postId", postId);
        intent.putExtra("userId", userId);
        intent.putExtra("role", role);
        startActivity(intent);
    }

    private void openProfile() {
        Intent intent = new Intent(this, ProfileActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("role", role);
        startActivity(intent);
    }

    private void openChat(int targetUserId) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("targetUserId", targetUserId);
        startActivity(intent);
    }

    private void likePost(Post post) {
        if (postDao.likePost(post.getId(), userId)) {
            Toast.makeText(this, "点赞成功", Toast.LENGTH_SHORT).show();
            loadCurrentMode();
        } else {
            Toast.makeText(this, "已经点过赞了", Toast.LENGTH_SHORT).show();
        }
    }

    private void favoritePost(Post post) {
        if (favoriteDao.addFavorite(userId, post.getId())) {
            Toast.makeText(this, "已收藏到我的收藏夹", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "这条动态已经收藏过了", Toast.LENGTH_SHORT).show();
        }
    }

    private void showRepostDialog(Post post) {
        EditText input = new EditText(this);
        input.setHint("说点什么再转发");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(2);
        new AlertDialog.Builder(this)
                .setTitle("转发动态")
                .setView(input)
                .setPositiveButton("确认转发", (dialog, which) -> {
                    postDao.repost(post.getId(), userId, input.getText().toString().trim());
                    Toast.makeText(this, "转发成功", Toast.LENGTH_SHORT).show();
                    loadCurrentMode();
                })
                .setNegativeButton("取消转发", null)
                .show();
    }

    private void confirmDelete(Post post) {
        new AlertDialog.Builder(this)
                .setTitle("删除动态")
                .setMessage("确定删除这条动态吗？")
                .setPositiveButton("确认删除", (dialog, which) -> {
                    postDao.softDeletePost(post.getId());
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                    loadCurrentMode();
                })
                .setNegativeButton("取消删除", null)
                .show();
    }

    private boolean isAdmin() {
        return "admin".equals(role);
    }

    private void followAuthor(Post post) {
        if (post.getUserId() == userId) {
            return;
        }
        if (followDao.isFollowing(userId, post.getUserId())) {
            followDao.unfollow(userId, post.getUserId());
            Toast.makeText(this, "已取消关注", Toast.LENGTH_SHORT).show();
        } else {
            followDao.follow(userId, post.getUserId());
            Toast.makeText(this, "关注成功", Toast.LENGTH_SHORT).show();
        }
        loadCurrentMode();
    }

    private void showReportDialog(Post post) {
        new AlertDialog.Builder(this)
                .setTitle("举报动态")
                .setMessage("确定要举报 @" + post.getAuthorName() + " 的这条动态吗？")
                .setPositiveButton("确认举报", (dialog, which) ->
                        Toast.makeText(FeedActivity.this, "举报已提交", Toast.LENGTH_SHORT).show())
                .setNegativeButton("取消", null)
                .show();
    }
}
