package com.example.mobileweibo.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.mobileweibo.R;
import com.example.mobileweibo.model.User;
import com.example.mobileweibo.util.LevelUtil;

import java.util.List;

public class UserAdapter extends BaseAdapter {
    private final Context context;
    private final List<User> users;

    public UserAdapter(Context context, List<User> users) {
        this.context = context;
        this.users = users;
    }

    @Override
    public int getCount() {
        return users.size();
    }

    @Override
    public User getItem(int position) {
        return users.get(position);
    }

    @Override
    public long getItemId(int position) {
        return users.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        User user = getItem(position);
        holder.nameText.setText(user.getDisplayName() + " (" + user.getUsername() + ")");
        String statusText = user.getStatus() == 1 ? "正常" : "已封禁";
        holder.metaText.setText(user.getRole() + " · " + LevelUtil.levelName(user.getLevel()) +
                " · 积分 " + user.getScore() +
                " · " + statusText +
                " · 关注 " + user.getFollowCount() +
                " · 粉丝 " + user.getFanCount());
        return convertView;
    }

    private static class ViewHolder {
        final TextView nameText;
        final TextView metaText;

        ViewHolder(View view) {
            nameText = view.findViewById(R.id.textUserName);
            metaText = view.findViewById(R.id.textUserMeta);
        }
    }
}
