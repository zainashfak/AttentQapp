package com.attendiq.app;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(AttendanceRecord record, int position);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(AttendanceRecord record, int position, View view);
    }

    public interface OnOverflowClickListener {
        void onOverflowClick(AttendanceRecord record, int position, View anchor);
    }

    private List<AttendanceRecord> records;
    private OnItemClickListener itemClickListener;
    private OnItemLongClickListener itemLongClickListener;
    private OnOverflowClickListener overflowClickListener;

    public AttendanceAdapter(List<AttendanceRecord> records) {
        this.records = records;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.itemLongClickListener = listener;
    }

    public void setOnOverflowClickListener(OnOverflowClickListener listener) {
        this.overflowClickListener = listener;
    }

    public void updateData(List<AttendanceRecord> newRecords) {
        this.records = newRecords;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance, parent, false);
        return new AttendanceViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
        AttendanceRecord record = records.get(position);
        holder.tvSubject.setText(record.getSubject());
        holder.tvDateTime.setText(record.getDate() + "  •  " + record.getTime());

        String status = record.getStatus() != null ? record.getStatus() : "Present";
        holder.tvStatusBadge.setText(status);

        if ("Present".equalsIgnoreCase(status)) {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_present);
            holder.tvStatusBadge.setTextColor(Color.parseColor("#2E7D32"));
        } else if ("Absent".equalsIgnoreCase(status)) {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_absent);
            holder.tvStatusBadge.setTextColor(Color.parseColor("#C62828"));
        } else if ("Late".equalsIgnoreCase(status)) {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_late);
            holder.tvStatusBadge.setTextColor(Color.parseColor("#EF6C00"));
        } else {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_present);
            holder.tvStatusBadge.setTextColor(Color.parseColor("#2E7D32"));
        }

        if (record.getRemarks() != null && !record.getRemarks().trim().isEmpty()) {
            holder.tvRemarks.setVisibility(View.VISIBLE);
            holder.tvRemarks.setText("Note: " + record.getRemarks());
        } else {
            holder.tvRemarks.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (itemClickListener != null) {
                itemClickListener.onItemClick(record, holder.getAdapterPosition());
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (itemLongClickListener != null) {
                itemLongClickListener.onItemLongClick(record, holder.getAdapterPosition(), v);
                return true;
            }
            return false;
        });

        holder.btnOverflow.setOnClickListener(v -> {
            if (overflowClickListener != null) {
                overflowClickListener.onOverflowClick(record, holder.getAdapterPosition(), v);
            }
        });
    }

    @Override
    public int getItemCount() {
        return records != null ? records.size() : 0;
    }

    public static class AttendanceViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubject, tvDateTime, tvRemarks, tvStatusBadge;
        ImageButton btnOverflow;

        public AttendanceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvRemarks = itemView.findViewById(R.id.tvRemarks);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
            btnOverflow = itemView.findViewById(R.id.btnOverflow);
        }
    }
}
