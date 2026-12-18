package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class NotificationAdapter
        extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    // =========================================================
    // DATA
    // =========================================================

    private final Context context;

    private final ArrayList<WakeWayNotificationItem>
            notificationList;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public NotificationAdapter(
            Context context,
            ArrayList<WakeWayNotificationItem> notificationList
    ) {

        this.context = context;

        this.notificationList =
                notificationList;
    }

    // =========================================================
    // CREATE VIEW HOLDER
    // =========================================================

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view =
                LayoutInflater.from(context)
                        .inflate(
                                R.layout.item_notification,
                                parent,
                                false
                        );

        return new NotificationViewHolder(view);
    }

    // =========================================================
    // BIND
    // =========================================================

    @Override
    public void onBindViewHolder(
            @NonNull NotificationViewHolder holder,
            int position
    ) {

        WakeWayNotificationItem item =
                notificationList.get(position);

        holder.tvTitle.setText(
                item.getTitle()
        );

        holder.tvMessage.setText(
                item.getMessage()
        );

        // -----------------------------------------------------
        // Time
        // -----------------------------------------------------

        SimpleDateFormat formatter =
                new SimpleDateFormat(
                        "dd MMM yyyy, hh:mm a",
                        Locale.getDefault()
                );

        holder.tvTime.setText(
                formatter.format(
                        new Date(item.getTime())
                )
        );

        // -----------------------------------------------------
        // Read / unread
        // -----------------------------------------------------

        if (item.isRead()) {

            holder.tvTitle.setAlpha(0.7f);

        } else {

            holder.tvTitle.setAlpha(1.0f);
        }
    }

    // =========================================================
    // ITEM COUNT
    // =========================================================

    @Override
    public int getItemCount() {

        return notificationList.size();
    }

    // =========================================================
    // VIEW HOLDER
    // =========================================================

    public static class NotificationViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvTitle;

        TextView tvMessage;

        TextView tvTime;

        public NotificationViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);

            tvTitle =
                    itemView.findViewById(
                            R.id.tv_notification_title
                    );

            tvMessage =
                    itemView.findViewById(
                            R.id.tv_notification_message
                    );

            tvTime =
                    itemView.findViewById(
                            R.id.tv_notification_time
                    );
        }
    }
}