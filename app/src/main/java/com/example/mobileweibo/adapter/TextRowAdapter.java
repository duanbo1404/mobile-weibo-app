package com.example.mobileweibo.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.mobileweibo.R;

import java.util.List;

public class TextRowAdapter extends BaseAdapter {
    public static final int MODE_HOT = 1;
    public static final int MODE_MESSAGE = 2;

    public static class Row {
        public final String icon;
        public final String title;
        public final String subtitle;
        public final String badge;

        public Row(String icon, String title, String subtitle, String badge) {
            this.icon = icon;
            this.title = title;
            this.subtitle = subtitle;
            this.badge = badge;
        }
    }

    private final Context context;
    private final List<Row> rows;
    private final int mode;

    public TextRowAdapter(Context context, List<Row> rows, int mode) {
        this.context = context;
        this.rows = rows;
        this.mode = mode;
    }

    @Override
    public int getCount() {
        return rows.size();
    }

    @Override
    public Row getItem(int position) {
        return rows.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_text_row, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Row row = getItem(position);
        holder.iconText.setText(row.icon);
        holder.titleText.setText(row.title);
        holder.subtitleText.setText(row.subtitle);
        holder.badgeText.setText(row.badge);
        holder.badgeText.setVisibility(row.badge == null || row.badge.isEmpty() ? View.GONE : View.VISIBLE);

        if (mode == MODE_MESSAGE) {
            int color = position % 4;
            if (color == 0) {
                holder.iconText.setBackgroundResource(R.drawable.bg_message_blue);
            } else if (color == 1) {
                holder.iconText.setBackgroundResource(R.drawable.bg_message_green);
            } else if (color == 2) {
                holder.iconText.setBackgroundResource(R.drawable.bg_message_orange);
            } else {
                holder.iconText.setBackgroundResource(R.drawable.bg_message_red);
            }
        } else {
            holder.iconText.setBackgroundResource(R.drawable.bg_button_soft);
        }
        return convertView;
    }

    private static class ViewHolder {
        final TextView iconText;
        final TextView titleText;
        final TextView subtitleText;
        final TextView badgeText;

        ViewHolder(View view) {
            iconText = view.findViewById(R.id.textRowIcon);
            titleText = view.findViewById(R.id.textRowTitle);
            subtitleText = view.findViewById(R.id.textRowSubtitle);
            badgeText = view.findViewById(R.id.textRowBadge);
        }
    }
}
