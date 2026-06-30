package com.example.mobileweibo.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobileweibo.R;
import com.example.mobileweibo.adapter.MessageAdapter;
import com.example.mobileweibo.dao.MessageDao;
import com.example.mobileweibo.dao.UserDao;
import com.example.mobileweibo.model.MessageBean;
import com.example.mobileweibo.model.User;

import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {
    private int userId;
    private int targetUserId;
    private MessageDao messageDao;
    private EditText inputEdit;
    private ListView messageList;
    private MessageAdapter adapter;
    private final List<MessageBean> messages = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        userId = getIntent().getIntExtra("userId", -1);
        targetUserId = getIntent().getIntExtra("targetUserId", -1);
        messageDao = new MessageDao(this);
        User target = new UserDao(this).getById(targetUserId);

        TextView titleText = findViewById(R.id.textChatTitle);
        Button backButton = findViewById(R.id.buttonChatBack);
        Button sendButton = findViewById(R.id.buttonSendMessage);
        inputEdit = findViewById(R.id.editMessageContent);
        messageList = findViewById(R.id.listMessages);

        titleText.setText(target == null ? "私信" : "私信 · " + target.getDisplayName());
        adapter = new MessageAdapter(this, messages, userId);
        messageList.setAdapter(adapter);

        backButton.setOnClickListener(v -> finish());
        sendButton.setOnClickListener(v -> sendMessage());
        loadMessages();
    }

    private void loadMessages() {
        messages.clear();
        messages.addAll(messageDao.getChatHistory(userId, targetUserId));
        adapter.notifyDataSetChanged();
        if (!messages.isEmpty()) {
            messageList.setSelection(messages.size() - 1);
        }
    }

    private void sendMessage() {
        String content = inputEdit.getText().toString().trim();
        if (TextUtils.isEmpty(content)) {
            Toast.makeText(this, "私信内容不能为空", Toast.LENGTH_SHORT).show();
            return;
        }
        long id = messageDao.sendMessage(userId, targetUserId, content);
        if (id > 0) {
            inputEdit.setText("");
            loadMessages();
        } else {
            Toast.makeText(this, "发送失败", Toast.LENGTH_SHORT).show();
        }
    }
}
