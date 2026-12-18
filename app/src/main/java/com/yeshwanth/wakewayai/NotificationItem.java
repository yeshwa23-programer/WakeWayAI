package com.yeshwanth.wakewayai;

public class NotificationItem {

    private final String title;
    private final String message;
    private final String time;
    private final boolean read;

    public NotificationItem(
            String title,
            String message,
            String time,
            boolean read) {

        this.title = title;
        this.message = message;
        this.time = time;
        this.read = read;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getTime() {
        return time;
    }

    public boolean isRead() {
        return read;
    }
}