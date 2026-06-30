package com.example.mobileweibo.adapter;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.mobileweibo.R;
import com.example.mobileweibo.model.MessageBean;

import java.util.List;

public class MessageAdapter extends BaseAdapter {
    private final Context context;
    private final List<MessageBean> messages;
    private final int currentUserId;

    public MessageAdapter(Context context, List<MessageBean> messages, int currentUserId) {
        this.context = context;
        this.messages = messages;
        this.currentUserId = currentUserId;
    }

    @Override
    public int getCount() {
        return messages.size();
    }

    @Override
    public MessageBean getItem(int position) {
        return messages.get(position);
    }

    @Override
    public long getItemId(int position) {
        return messages.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_chat_message, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        MessageBean message = getItem(position);
        boolean mine = message.getSenderId() == currentUserId;
        holder.row.setGravity(mine ? Gravity.RIGHT : Gravity.LEFT);
        holder.nameText.setText(mine ? "我" : message.getSenderName());
        holder.nameText.setGravity(mine ? Gravity.RIGHT : Gravity.LEFT);
        holder.contentText.setText(message.getContent());
        holder.contentText.setTextColor(context.getColor(mine ? R.color.white : R.color.weibo_text));
        holder.contentText.setBackgroundResource(mine ? R.drawable.bg_chat_me : R.drawable.bg_chat_other);
        holder.timeText.setText(message.getCreatedAt());
        holder.timeText.setGravity(mine ? Gravity.RIGHT : Gravity.LEFT);
        return convertView;
    }

    private static class ViewHolder {
        final LinearLayout row;
        final TextView nameText;
        final TextView contentText;
        final TextView timeText;

        ViewHolder(View view) {
            row = view.findViewById(R.id.layoutChatRow);
            nameText = view.findViewById(R.id.textChatName);
            contentText = view.findViewById(R.id.textChatContent);
            timeText = view.findViewById(R.id.textChatTime);
        }
    }
}
