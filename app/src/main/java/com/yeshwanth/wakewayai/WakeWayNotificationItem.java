package com.yeshwanth.wakewayai;

public class WakeWayNotificationItem {

    private String title;
    private String message;
    private long time;
    private boolean read;

    public WakeWayNotificationItem(
            String title,
            String message,
            long time,
            boolean read
    ) {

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

    public long getTime() {
        return time;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }
}