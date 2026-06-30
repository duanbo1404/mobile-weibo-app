package com.example.mobileweibo.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.adapter.UserAdapter;
import com.example.mobileweibo.dao.FollowDao;
import com.example.mobileweibo.dao.UserDao;
import com.example.mobileweibo.model.User;

import java.util.ArrayList;
import java.util.List;

public class UserListActivity extends AppCompatActivity {
    private int userId;
    private String mode;
    private UserDao userDao;
    private FollowDao followDao;
    private TextView emptyText;
    private UserAdapter userAdapter;
    private final List<User> users = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_list);

        userId = getIntent().getIntExtra("userId", -1);
        mode = getIntent().getStringExtra("mode");
        userDao = new UserDao(this);
        followDao = new FollowDao(this);

        Button backButton = findViewById(R.id.buttonSimpleBack);
        TextView titleText = findViewById(R.id.textSimpleTitle);
        emptyText = findViewById(R.id.textSimpleEmpty);
        ListView listView = findViewById(R.id.listSimple);

        titleText.setText("fans".equals(mode) ? "我的粉丝" : "我的关注");
        emptyText.setText("fans".equals(mode) ? "还没有粉丝" : "还没有关注的人");
        userAdapter = new UserAdapter(this, users);
        listView.setAdapter(userAdapter);
        listView.setOnItemClickListener((parent, view, position, id) -> showUserActions(users.get(position)));
        backButton.setOnClickListener(v -> finish());
        loadUsers();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUsers();
    }

    private void loadUsers() {
        users.clear();
        if ("fans".equals(mode)) {
            users.addAll(userDao.getFanUsers(userId));
        } else {
            users.addAll(userDao.getFollowingUsers(userId));
        }
        emptyText.setVisibility(users.isEmpty() ? TextView.VISIBLE : TextView.GONE);
        userAdapter.notifyDataSetChanged();
    }

    private void showUserActions(User user) {
        boolean following = followDao.isFollowing(userId, user.getId());
        String followAction = following ? "取消关注" : "关注";
        String[] actions = {"发送私信", followAction};
        new AlertDialog.Builder(this)
                .setTitle(user.getDisplayName())
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) {
                        openChat(user.getId());
                    } else {
                        toggleFollow(user, following);
                    }
                })
                .show();
    }

    private void toggleFollow(User user, boolean following) {
        if (following) {
            followDao.unfollow(userId, user.getId());
            Toast.makeText(this, "已取消关注", Toast.LENGTH_SHORT).show();
        } else {
            followDao.follow(userId, user.getId());
            Toast.makeText(this, "关注成功", Toast.LENGTH_SHORT).show();
        }
        loadUsers();
    }

    private void openChat(int targetUserId) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("targetUserId", targetUserId);
        startActivity(intent);
    }
}
