package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChatAdapter
        extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private final Context context;
    private final List<ChatMessage> messages;

    public ChatAdapter(
            Context context,
            List<ChatMessage> messages) {

        this.context = context;
        this.messages = messages;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(
                        R.layout.item_chat_message,
                        parent,
                        false
                );

        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ChatViewHolder holder,
            int position) {

        ChatMessage message =
                messages.get(position);

        holder.tvMessage.setText(
                message.getMessage()
        );

        holder.tvTime.setText(
                message.getTime()
        );

        if (message.getType()
                == ChatMessage.TYPE_USER) {

            holder.messageContainer.setGravity(
                    Gravity.END
            );

            holder.tvMessage.setBackgroundResource(
                    R.drawable.bg_chat_user
            );

            holder.tvMessage.setTextColor(
                    Color.WHITE
            );

            holder.tvTime.setGravity(
                    Gravity.END
            );

            holder.botIcon.setVisibility(
                    View.GONE
            );

        } else {

            holder.messageContainer.setGravity(
                    Gravity.START
            );

            holder.tvMessage.setBackgroundResource(
                    R.drawable.bg_chat_bot
            );

            holder.tvMessage.setTextColor(
                    context.getResources()
                            .getColor(
                                    R.color.text_secondary,
                                    null
                            )
            );

            holder.tvTime.setGravity(
                    Gravity.START
            );

            holder.botIcon.setVisibility(
                    View.VISIBLE
            );
        }
    }

    @Override
    public int getItemCount() {

        return messages.size();
    }

    static class ChatViewHolder
            extends RecyclerView.ViewHolder {

        LinearLayout messageContainer;

        TextView tvMessage;
        TextView tvTime;
        TextView botIcon;

        ChatViewHolder(
                @NonNull View itemView) {

            super(itemView);

            messageContainer =
                    itemView.findViewById(
                            R.id.message_container
                    );

            tvMessage =
                    itemView.findViewById(
                            R.id.tv_message
                    );

            tvTime =
                    itemView.findViewById(
                            R.id.tv_time
                    );

            botIcon =
                    itemView.findViewById(
                            R.id.tv_bot_icon
                    );
        }
    }
}