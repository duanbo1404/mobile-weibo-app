package com.example.mobileweibo.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.example.mobileweibo.R;
import com.example.mobileweibo.model.ReportBean;

import java.util.List;

public class ReportAdapter extends BaseAdapter {
    public interface OnReportActionListener {
        void onShield(ReportBean report);

        void onReject(ReportBean report);
    }

    private final Context context;
    private final List<ReportBean> reports;
    private final OnReportActionListener listener;

    public ReportAdapter(Context context, List<ReportBean> reports, OnReportActionListener listener) {
        this.context = context;
        this.reports = reports;
        this.listener = listener;
    }

    @Override
    public int getCount() {
        return reports.size();
    }

    @Override
    public ReportBean getItem(int position) {
        return reports.get(position);
    }

    @Override
    public long getItemId(int position) {
        return reports.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_report, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        ReportBean report = getItem(position);
        holder.titleText.setText("工单 #" + report.getId() + " · " + report.getStatusText());
        holder.metaText.setText("举报人：" + report.getReporterName() + " · " + report.getCreatedAt());
        holder.reasonText.setText("原因：" + report.getReason());
        holder.contentText.setText("动态摘要：" + report.getPostContent());
        boolean pending = report.getStatus() == 0;
        holder.shieldButton.setVisibility(pending ? View.VISIBLE : View.GONE);
        holder.rejectButton.setVisibility(pending ? View.VISIBLE : View.GONE);
        holder.shieldButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onShield(report);
            }
        });
        holder.rejectButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReject(report);
            }
        });
        return convertView;
    }

    private static class ViewHolder {
        final TextView titleText;
        final TextView metaText;
        final TextView reasonText;
        final TextView contentText;
        final Button shieldButton;
        final Button rejectButton;

        ViewHolder(View view) {
            titleText = view.findViewById(R.id.textReportTitle);
            metaText = view.findViewById(R.id.textReportMeta);
            reasonText = view.findViewById(R.id.textReportReason);
            contentText = view.findViewById(R.id.textReportContent);
            shieldButton = view.findViewById(R.id.buttonShieldReport);
            rejectButton = view.findViewById(R.id.buttonRejectReport);
        }
    }
}
