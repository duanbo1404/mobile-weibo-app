package com.example.mobileweibo.adapter;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.mobileweibo.R;
import com.example.mobileweibo.model.Post;
import com.example.mobileweibo.util.LevelUtil;

import java.util.List;

public class PostAdapter extends BaseAdapter {
    public interface OnPostActionListener {
        void onDelete(Post post);

        void onLike(Post post);

        void onRepost(Post post);

        default void onFavorite(Post post) {
        }

        default void onOpen(Post post) {
        }

        default void onComment(Post post) {
            onOpen(post);
        }

        default void onTopic(Post post) {
        }

        default void onFollow(Post post) {
        }
    }

    private final Context context;
    private final List<Post> posts;
    private final boolean showDelete;
    private final OnPostActionListener listener;
    private final boolean favoriteMode;
    private final int currentUserId;

    public PostAdapter(Context context, List<Post> posts, boolean showDelete, OnPostActionListener listener) {
        this(context, posts, showDelete, listener, false, -1);
    }

    public PostAdapter(Context context, List<Post> posts, boolean showDelete,
                       OnPostActionListener listener, boolean favoriteMode) {
        this(context, posts, showDelete, listener, favoriteMode, -1);
    }

    public PostAdapter(Context context, List<Post> posts, boolean showDelete,
                       OnPostActionListener listener, boolean favoriteMode, int currentUserId) {
        this.context = context;
        this.posts = posts;
        this.showDelete = showDelete;
        this.listener = listener;
        this.favoriteMode = favoriteMode;
        this.currentUserId = currentUserId;
    }

    @Override
    public int getCount() {
        return posts.size();
    }

    @Override
    public Post getItem(int position) {
        return posts.get(position);
    }

    @Override
    public long getItemId(int position) {
        return posts.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_post, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Post post = getItem(position);
        holder.authorText.setText(post.getAuthorName() + " · " + LevelUtil.levelName(post.getUserLevel()));
        holder.timeText.setText(post.getCreatedAt());
        holder.contentText.setText(post.getContent());
        holder.topicText.setText(TextUtils.isEmpty(post.getTopicText()) ? "无话题" : post.getTopicText());
        holder.countText.setText("赞 " + post.getLikeCount() +
                " · 评论 " + post.getCommentCount() +
                " · 转发 " + post.getRepostCount());
        holder.favoriteButton.setText(favoriteMode ? "取消收藏" : "收藏");

        if (TextUtils.isEmpty(post.getImagePath())) {
            holder.postImage.setVisibility(View.GONE);
        } else {
            holder.postImage.setVisibility(View.VISIBLE);
            holder.postImage.setImageURI(Uri.parse(post.getImagePath()));
        }

        holder.deleteButton.setVisibility(showDelete ? View.VISIBLE : View.GONE);
        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(post);
        });
        holder.likeButton.setOnClickListener(v -> {
            if (listener != null) listener.onLike(post);
        });
        holder.repostButton.setOnClickListener(v -> {
            if (listener != null) listener.onRepost(post);
        });
        holder.commentButton.setOnClickListener(v -> {
            if (listener != null) listener.onComment(post);
        });
        holder.favoriteButton.setOnClickListener(v -> {
            if (listener != null) listener.onFavorite(post);
        });
        holder.contentText.setOnClickListener(v -> {
            if (listener != null) listener.onOpen(post);
        });
        holder.postImage.setOnClickListener(v -> {
            if (listener != null) listener.onOpen(post);
        });
        holder.topicText.setOnClickListener(v -> {
            if (listener != null) listener.onTopic(post);
        });
        holder.commentPrompt.setOnClickListener(v -> {
            if (listener != null) listener.onComment(post);
        });
        if (currentUserId > 0 && post.getUserId() != currentUserId) {
            holder.followButton.setVisibility(View.VISIBLE);
            holder.followButton.setOnClickListener(v -> {
                if (listener != null) listener.onFollow(post);
            });
        } else {
            holder.followButton.setVisibility(View.GONE);
        }
        return convertView;
    }

    private static class ViewHolder {
        final TextView authorText;
        final TextView timeText;
        final TextView contentText;
        final TextView topicText;
        final TextView countText;
        final ImageView postImage;
        final View commentPrompt;
        final Button likeButton;
        final Button commentButton;
        final Button favoriteButton;
        final Button repostButton;
        final Button deleteButton;
        final TextView followButton;

        ViewHolder(View view) {
            authorText = view.findViewById(R.id.textPostAuthor);
            timeText = view.findViewById(R.id.textPostTime);
            contentText = view.findViewById(R.id.textPostContent);
            topicText = view.findViewById(R.id.textPostTopic);
            countText = view.findViewById(R.id.textPostCommentCount);
            postImage = view.findViewById(R.id.imagePost);
            commentPrompt = view.findViewById(R.id.layoutCommentPrompt);
            likeButton = view.findViewById(R.id.buttonLikePost);
            commentButton = view.findViewById(R.id.buttonCommentPost);
            favoriteButton = view.findViewById(R.id.buttonFavoritePost);
            repostButton = view.findViewById(R.id.buttonRepostPost);
            deleteButton = view.findViewById(R.id.buttonDeletePost);
            followButton = view.findViewById(R.id.buttonFollowPost);
        }
    }
}
