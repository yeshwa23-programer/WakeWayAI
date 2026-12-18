package com.yeshwanth.wakewayai;

public class ChatMessage {

    public static final int TYPE_USER = 0;
    public static final int TYPE_BOT = 1;

    private final String message;
    private final int type;
    private final String time;

    public ChatMessage(
            String message,
            int type,
            String time) {

        this.message = message;
        this.type = type;
        this.time = time;
    }

    public String getMessage() {
        return message;
    }

    public int getType() {
        return type;
    }

    public String getTime() {
        return time;
    }
}