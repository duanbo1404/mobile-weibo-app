package com.example.mobileweibo.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.adapter.PostAdapter;
import com.example.mobileweibo.dao.CommentDao;
import com.example.mobileweibo.dao.DraftDao;
import com.example.mobileweibo.dao.FavoriteDao;
import com.example.mobileweibo.dao.HistoryDao;
import com.example.mobileweibo.dao.PostDao;
import com.example.mobileweibo.dao.UserDao;
import com.example.mobileweibo.model.Post;
import com.example.mobileweibo.model.User;
import com.example.mobileweibo.util.LevelUtil;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {
    private int userId;
    private String role;
    private UserDao userDao;
    private PostDao postDao;
    private CommentDao commentDao;
    private FavoriteDao favoriteDao;
    private DraftDao draftDao;
    private HistoryDao historyDao;
    private TextView infoText;
    private TextView postsStatText;
    private TextView followStatText;
    private TextView fansStatText;
    private TextView visitorsStatText;
    private ImageView avatarImage;
    private ImageView bannerImage;
    private final List<Post> myPosts = new ArrayList<>();
    private PostAdapter postAdapter;
    private String pendingImageTarget = "";
    private static final String PREFS_VISUAL = "profile_visuals";
    private static final String KEY_BANNER_PREFIX = "banner_";

    private final ActivityResultLauncher<Intent> imagePicker = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() != RESULT_OK || result.getData() == null) {
                    return;
                }
                Uri imageUri = result.getData().getData();
                if (imageUri == null) {
                    return;
                }
                int flags = result.getData().getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION;
                if (flags != 0) {
                    try {
                        getContentResolver().takePersistableUriPermission(imageUri, flags);
                    } catch (SecurityException ignored) {
                        // Some providers grant temporary read access only; the current preview still works.
                    }
                }
                String path = imageUri.toString();
                if ("avatar".equals(pendingImageTarget)) {
                    if (userDao.updateAvatarPath(userId, path)) {
                        Toast.makeText(this, "头像已更新", Toast.LENGTH_SHORT).show();
                    }
                } else if ("banner".equals(pendingImageTarget)) {
                    getSharedPreferences(PREFS_VISUAL, MODE_PRIVATE)
                            .edit()
                            .putString(KEY_BANNER_PREFIX + userId, path)
                            .apply();
                    Toast.makeText(this, "个人背景已更新", Toast.LENGTH_SHORT).show();
                }
                loadProfile();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        userId = getIntent().getIntExtra("userId", -1);
        role = getIntent().getStringExtra("role");
        userDao = new UserDao(this);
        postDao = new PostDao(this);
        commentDao = new CommentDao(this);
        favoriteDao = new FavoriteDao(this);
        draftDao = new DraftDao(this);
        historyDao = new HistoryDao(this);

        infoText = findViewById(R.id.textProfileInfo);
        avatarImage = findViewById(R.id.imageProfileAvatar);
        bannerImage = findViewById(R.id.imageProfileBanner);
        postsStatText = findViewById(R.id.textStatPosts);
        followStatText = findViewById(R.id.textStatFollow);
        fansStatText = findViewById(R.id.textStatFans);
        visitorsStatText = findViewById(R.id.textStatVisitors);
        ListView postList = findViewById(R.id.listMyPosts);
        android.view.View profileBannerLayout = findViewById(R.id.layoutProfileBanner);
        Button backButton = findViewById(R.id.buttonProfileBack);
        Button editButton = findViewById(R.id.buttonEditProfile);
        Button logoutButton = findViewById(R.id.buttonProfileLogout);
        TextView favoritesButton = findViewById(R.id.buttonFavorites);
        TextView historyButton = findViewById(R.id.buttonHistory);
        TextView draftsButton = findViewById(R.id.buttonDrafts);
        TextView creatorButton = findViewById(R.id.buttonCreator);

        postAdapter = new PostAdapter(this, myPosts, true, new PostAdapter.OnPostActionListener() {
            @Override
            public void onDelete(Post post) {
                confirmDelete(post);
            }

            @Override
            public void onLike(Post post) {
                if (postDao.likePost(post.getId(), userId)) {
                    Toast.makeText(ProfileActivity.this, "点赞成功", Toast.LENGTH_SHORT).show();
                    loadProfile();
                } else {
                    Toast.makeText(ProfileActivity.this, "已经点过赞了", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onRepost(Post post) {
                postDao.repost(post.getId(), userId, "");
                Toast.makeText(ProfileActivity.this, "转发成功", Toast.LENGTH_SHORT).show();
                loadProfile();
            }

            @Override
            public void onFavorite(Post post) {
                if (favoriteDao.addFavorite(userId, post.getId())) {
                    Toast.makeText(ProfileActivity.this, "已收藏到我的收藏夹", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ProfileActivity.this, "这条动态已经收藏过了", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onOpen(Post post) {
                openPostDetail(post);
            }

            @Override
            public void onComment(Post post) {
                showCommentDialog(post);
            }

            @Override
            public void onTopic(Post post) {
                openFeature("我的话题", "话题 " + post.getTopicText() + " 已经和这条动态绑定，可在首页发现页继续查看。", "返回首页后点击发现或对应频道即可筛选话题动态。");
            }
        });
        postList.setAdapter(postAdapter);
        postList.setOnItemClickListener((parent, view, position, id) -> {
            openPostDetail(myPosts.get(position));
        });

        avatarImage.setOnClickListener(v -> openAvatarOrChoose());
        profileBannerLayout.setOnClickListener(v -> openBannerOrChoose());
        bannerImage.setOnClickListener(v -> openBannerOrChoose());
        editButton.setOnClickListener(v -> showEditMenu());
        postsStatText.setOnClickListener(v -> openPostList("mine"));
        followStatText.setOnClickListener(v -> openUserList("following"));
        fansStatText.setOnClickListener(v -> openUserList("fans"));
        visitorsStatText.setOnClickListener(v -> openPostList("likes"));
        favoritesButton.setOnClickListener(v -> startActivity(new Intent(this, FavoritesActivity.class)
                .putExtra("userId", userId)
                .putExtra("role", role)));
        historyButton.setOnClickListener(v -> openPostList("history"));
        draftsButton.setOnClickListener(v -> startActivity(new Intent(this, DraftsActivity.class)
                .putExtra("userId", userId)));
        creatorButton.setOnClickListener(v -> startActivity(new Intent(this, CreatorCenterActivity.class)
                .putExtra("userId", userId)
                .putExtra("role", role)));
        backButton.setOnClickListener(v -> finish());
        logoutButton.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfile();
    }

    private void loadProfile() {
        User user = userDao.getById(userId);
        if (user == null) {
            Toast.makeText(this, "用户不存在", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        infoText.setText(user.getDisplayName() + "\n账号：" + user.getUsername() +
                "\n角色：" + user.getRole() +
                "\n签名：" + user.getSignature() +
                "\n等级：" + LevelUtil.levelName(user.getLevel()) +
                "\n积分：" + user.getScore());
        myPosts.clear();
        myPosts.addAll(postDao.getPostsByUser(userId));
        TextView favoritesButton = findViewById(R.id.buttonFavorites);
        TextView historyButton = findViewById(R.id.buttonHistory);
        TextView draftsButton = findViewById(R.id.buttonDrafts);
        favoritesButton.setText("收藏\n" + favoriteDao.getFavoriteCount(userId) + " 条收藏");
        historyButton.setText("记录\n" + historyDao.getHistoryCount(userId) + " 条浏览");
        draftsButton.setText("草稿\n" + draftDao.getDraftCount(userId) + " 条草稿");
        postsStatText.setText(myPosts.size() + "\n微博");
        followStatText.setText(user.getFollowCount() + "\n关注");
        fansStatText.setText(user.getFanCount() + "\n粉丝");
        visitorsStatText.setText(postDao.getReceivedLikeCount(userId) + "\n获赞");
        applyAvatar(user);
        applyBanner();
        postAdapter.notifyDataSetChanged();
    }

    private void showEditMenu() {
        new AlertDialog.Builder(this)
                .setTitle("修改个人资料")
                .setItems(new String[]{"更换背景", "更换头像", "个人资料修改"}, (dialog, which) -> {
                    if (which == 0) {
                        chooseImage("banner");
                    } else if (which == 1) {
                        chooseImage("avatar");
                    } else {
                        openProfileEditor();
                    }
                })
                .show();
    }

    private void openProfileEditor() {
        User user = userDao.getById(userId);
        if (user == null) return;
        android.widget.EditText nameInput = new android.widget.EditText(this);
        nameInput.setText(user.getDisplayName());
        nameInput.setHint("显示名称");
        android.widget.EditText sigInput = new android.widget.EditText(this);
        sigInput.setText(user.getSignature());
        sigInput.setHint("个性签名");
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(nameInput);
        layout.addView(sigInput);
        new AlertDialog.Builder(this)
                .setTitle("个人资料修改")
                .setView(layout)
                .setPositiveButton("保存", (dialog, which) -> {
                    String newName = nameInput.getText().toString().trim();
                    String newSig = sigInput.getText().toString().trim();
                    if (!TextUtils.isEmpty(newName)) {
                        userDao.updateDisplayName(userId, newName);
                    }
                    userDao.updateSignature(userId, newSig);
                    Toast.makeText(this, "资料已更新", Toast.LENGTH_SHORT).show();
                    loadProfile();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void applyAvatar(User user) {
        String avatarPath = user.getAvatarPath();
        if (TextUtils.isEmpty(avatarPath)) {
            avatarImage.setPadding(12, 12, 12, 12);
            avatarImage.setImageResource(R.drawable.ic_mine);
        } else {
            avatarImage.setPadding(0, 0, 0, 0);
            avatarImage.setImageURI(Uri.parse(avatarPath));
        }
    }

    private void applyBanner() {
        String bannerPath = getBannerPath();
        if (TextUtils.isEmpty(bannerPath)) {
            bannerImage.setImageResource(R.drawable.default_banner);
        } else {
            bannerImage.setImageURI(Uri.parse(bannerPath));
        }
    }

    private void chooseImage(String target) {
        pendingImageTarget = target;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        imagePicker.launch(intent);
    }

    private void openAvatarOrChoose() {
        User user = userDao.getById(userId);
        if (user == null || TextUtils.isEmpty(user.getAvatarPath())) {
            chooseImage("avatar");
            return;
        }
        openImagePreview(user.getAvatarPath(), "头像预览");
    }

    private void openBannerOrChoose() {
        String bannerPath = getBannerPath();
        if (TextUtils.isEmpty(bannerPath)) {
            chooseImage("banner");
            return;
        }
        openImagePreview(bannerPath, "背景预览");
    }

    private void previewBanner() {
        String bannerPath = getBannerPath();
        if (TextUtils.isEmpty(bannerPath)) {
            Toast.makeText(this, "还没有设置背景图片", Toast.LENGTH_SHORT).show();
            return;
        }
        openImagePreview(bannerPath, "背景预览");
    }

    private String getBannerPath() {
        SharedPreferences preferences = getSharedPreferences(PREFS_VISUAL, MODE_PRIVATE);
        return preferences.getString(KEY_BANNER_PREFIX + userId, "");
    }

    private void openPostDetail(Post post) {
        Intent intent = new Intent(this, PostDetailActivity.class);
        intent.putExtra("postId", post.getId());
        intent.putExtra("userId", userId);
        intent.putExtra("role", role);
        startActivity(intent);
    }

    private void showMyPostMenu(Post post) {
        String[] actions = {"查看详情", "评论这条微博", "删除这条微博"};
        new AlertDialog.Builder(this)
                .setTitle("微博操作")
                .setItems(actions, (dialog, which) -> {
                    if (which == 2) {
                        confirmDelete(post);
                    } else {
                        openPostDetail(post);
                    }
                })
                .show();
    }

    private void showCommentDialog(Post post) {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("写下你的评论");
        input.setMinLines(2);
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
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
                        loadProfile();
                    } else {
                        Toast.makeText(this, "评论失败", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消评论", null)
                .show();
    }

    private void openFeature(String title, String content, String action) {
        Intent intent = new Intent(this, FeatureActivity.class);
        intent.putExtra("title", title);
        intent.putExtra("content", content);
        intent.putExtra("action", action);
        startActivity(intent);
    }

    private void openPostList(String mode) {
        Intent intent = new Intent(this, PostListActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("role", role);
        intent.putExtra("mode", mode);
        startActivity(intent);
    }

    private void openUserList(String mode) {
        Intent intent = new Intent(this, UserListActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("mode", mode);
        startActivity(intent);
    }

    private void openImagePreview(String imageUri, String title) {
        Intent intent = new Intent(this, ImagePreviewActivity.class);
        intent.putExtra("title", title);
        intent.putExtra("imageUri", imageUri);
        startActivity(intent);
    }

    private void confirmDelete(Post post) {
        new AlertDialog.Builder(this)
                .setTitle("删除我的微博")
                .setMessage("确定删除这条微博吗？")
                .setPositiveButton("确认删除动态", (dialog, which) -> {
                    postDao.softDeletePost(post.getId());
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                    loadProfile();
                })
                .setNegativeButton("取消删除", null)
                .show();
    }
}
