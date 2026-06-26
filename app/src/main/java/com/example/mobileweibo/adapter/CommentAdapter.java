package com.example.mobileweibo.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.example.mobileweibo.R;
import com.example.mobileweibo.model.Comment;

import java.util.List;

public class CommentAdapter extends BaseAdapter {
    public interface OnCommentActionListener {
        void onDelete(Comment comment);
    }

    private final Context context;
    private final List<Comment> comments;
    private final boolean showDelete;
    private final OnCommentActionListener listener;

    public CommentAdapter(Context context, List<Comment> comments, boolean showDelete, OnCommentActionListener listener) {
        this.context = context;
        this.comments = comments;
        this.showDelete = showDelete;
        this.listener = listener;
    }

    @Override
    public int getCount() {
        return comments.size();
    }

    @Override
    public Comment getItem(int position) {
        return comments.get(position);
    }

    @Override
    public long getItemId(int position) {
        return comments.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_comment, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Comment comment = getItem(position);
        holder.authorText.setText(comment.getAuthorName() + " · 微博#" + comment.getPostId());
        holder.timeText.setText(comment.getCreatedAt());
        holder.contentText.setText(comment.getContent());
        holder.deleteButton.setVisibility(showDelete ? View.VISIBLE : View.GONE);
        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(comment);
            }
        });
        return convertView;
    }

    private static class ViewHolder {
        final TextView authorText;
        final TextView timeText;
        final TextView contentText;
        final Button deleteButton;

        ViewHolder(View view) {
            authorText = view.findViewById(R.id.textCommentAuthor);
            timeText = view.findViewById(R.id.textCommentTime);
            contentText = view.findViewById(R.id.textCommentContent);
            deleteButton = view.findViewById(R.id.buttonDeleteComment);
        }
    }
}
