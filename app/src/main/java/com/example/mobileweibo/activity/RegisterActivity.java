package com.example.mobileweibo.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.dao.UserDao;

public class RegisterActivity extends AppCompatActivity {
    private EditText usernameEdit;
    private EditText passwordEdit;
    private EditText nicknameEdit;
    private UserDao userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        userDao = new UserDao(this);
        usernameEdit = findViewById(R.id.editRegisterUsername);
        passwordEdit = findViewById(R.id.editRegisterPassword);
        nicknameEdit = findViewById(R.id.editRegisterNickname);
        Button registerButton = findViewById(R.id.buttonRegister);
        Button backButton = findViewById(R.id.buttonBackLogin);
        Button backTopButton = findViewById(R.id.buttonRegisterBack);

        registerButton.setOnClickListener(v -> register());
        backButton.setOnClickListener(v -> finish());
        backTopButton.setOnClickListener(v -> finish());
    }

    private void register() {
        String username = usernameEdit.getText().toString().trim();
        String password = passwordEdit.getText().toString().trim();
        String nickname = nicknameEdit.getText().toString().trim();
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "用户名和密码不能为空", Toast.LENGTH_SHORT).show();
            return;
        }
        if (userDao.usernameExists(username)) {
            Toast.makeText(this, "用户名已存在", Toast.LENGTH_SHORT).show();
            return;
        }
        long id = userDao.register(username, password, TextUtils.isEmpty(nickname) ? username : nickname);
        if (id > 0) {
            Toast.makeText(this, "注册成功，请登录", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "注册失败", Toast.LENGTH_SHORT).show();
        }
    }
}
