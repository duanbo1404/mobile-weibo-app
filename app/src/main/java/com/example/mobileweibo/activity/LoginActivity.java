package com.example.mobileweibo.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.dao.UserDao;
import com.example.mobileweibo.model.User;

public class LoginActivity extends AppCompatActivity {
    private EditText usernameEdit;
    private EditText passwordEdit;
    private CheckBox rememberCheck;
    private UserDao userDao;
    private boolean useAdminSample = true;
    private static final String PREFS_LOGIN = "login_prefs";
    private static final String KEY_REMEMBER = "remember";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userDao = new UserDao(this);
        usernameEdit = findViewById(R.id.editUsername);
        passwordEdit = findViewById(R.id.editPassword);
        rememberCheck = findViewById(R.id.checkRemember);
        Button loginButton = findViewById(R.id.buttonLogin);
        Button registerButton = findViewById(R.id.buttonGoRegister);
        TextView testAccountText = findViewById(R.id.textTestAccount);

        loadRememberedAccount();

        loginButton.setOnClickListener(v -> login());
        registerButton.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
        testAccountText.setOnClickListener(v -> switchSampleAccount());
        rememberCheck.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isChecked) {
                clearRememberedAccount();
            }
        });
    }

    private void login() {
        String username = usernameEdit.getText().toString().trim();
        String password = passwordEdit.getText().toString().trim();
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "请输入用户名和密码", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = userDao.login(username, password);
        if (user == null) {
            Toast.makeText(this, "用户名或密码错误", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, FeedActivity.class);
        intent.putExtra("userId", user.getId());
        intent.putExtra("username", user.getUsername());
        intent.putExtra("role", user.getRole());
        saveRememberedAccountIfNeeded(username, password);
        startActivity(intent);
        finish();
    }

    private void loadRememberedAccount() {
        SharedPreferences preferences = getSharedPreferences(PREFS_LOGIN, MODE_PRIVATE);
        boolean remembered = preferences.getBoolean(KEY_REMEMBER, true);
        rememberCheck.setChecked(remembered);
        usernameEdit.setText(preferences.getString(KEY_USERNAME, "admin"));
        passwordEdit.setText(preferences.getString(KEY_PASSWORD, "123456"));
    }

    private void switchSampleAccount() {
        useAdminSample = !useAdminSample;
        usernameEdit.setText(useAdminSample ? "admin" : "user1");
        passwordEdit.setText("123456");
        Toast.makeText(this, "已填充示例账号：" + usernameEdit.getText(), Toast.LENGTH_SHORT).show();
    }

    private void saveRememberedAccountIfNeeded(String username, String password) {
        if (!rememberCheck.isChecked()) {
            clearRememberedAccount();
            return;
        }
        getSharedPreferences(PREFS_LOGIN, MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_REMEMBER, true)
                .putString(KEY_USERNAME, username)
                .putString(KEY_PASSWORD, password)
                .apply();
    }

    private void clearRememberedAccount() {
        getSharedPreferences(PREFS_LOGIN, MODE_PRIVATE)
                .edit()
                .clear()
                .apply();
    }
}
