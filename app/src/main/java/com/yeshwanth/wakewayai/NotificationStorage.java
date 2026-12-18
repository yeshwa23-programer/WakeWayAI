package com.yeshwanth.wakewayai;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class NotificationStorage {

    private static final String PREF_NAME =
            "wakeway_notifications";

    private static final String KEY_NOTIFICATIONS =
            "notifications";

    // =========================================================
    // ADD
    // =========================================================

    public static void addNotification(
            Context context,
            String title,
            String message
    ) {

        try {

            ArrayList<WakeWayNotificationItem> list =
                    getNotifications(context);

            WakeWayNotificationItem item =
                    new WakeWayNotificationItem(
                            title,
                            message,
                            System.currentTimeMillis(),
                            false
                    );

            list.add(0, item);

            saveNotifications(
                    context,
                    list
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    // =========================================================
    // GET
    // =========================================================

    public static ArrayList<WakeWayNotificationItem>
    getNotifications(Context context) {

        ArrayList<WakeWayNotificationItem> list =
                new ArrayList<>();

        SharedPreferences preferences =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        String json =
                preferences.getString(
                        KEY_NOTIFICATIONS,
                        "[]"
                );

        try {

            JSONArray array =
                    new JSONArray(json);

            for (int i = 0; i < array.length(); i++) {

                JSONObject object =
                        array.getJSONObject(i);

                String title =
                        object.optString(
                                "title",
                                ""
                        );

                String message =
                        object.optString(
                                "message",
                                ""
                        );

                long time =
                        object.optLong(
                                "time",
                                System.currentTimeMillis()
                        );

                boolean read =
                        object.optBoolean(
                                "read",
                                false
                        );

                list.add(
                        new WakeWayNotificationItem(
                                title,
                                message,
                                time,
                                read
                        )
                );
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return list;
    }

    // =========================================================
    // MARK ALL READ
    // =========================================================

    public static void markAllAsRead(
            Context context
    ) {

        ArrayList<WakeWayNotificationItem> list =
                getNotifications(context);

        for (WakeWayNotificationItem item : list) {

            item.setRead(true);
        }

        saveNotifications(
                context,
                list
        );
    }

    // =========================================================
    // CLEAR ALL
    // =========================================================

    public static void clearAllNotifications(
            Context context
    ) {

        SharedPreferences preferences =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        preferences
                .edit()
                .remove(KEY_NOTIFICATIONS)
                .apply();
    }

    // =========================================================
    // SAVE
    // =========================================================

    private static void saveNotifications(
            Context context,
            ArrayList<WakeWayNotificationItem> list
    ) {

        JSONArray array =
                new JSONArray();

        try {

            for (WakeWayNotificationItem item : list) {

                JSONObject object =
                        new JSONObject();

                object.put(
                        "title",
                        item.getTitle()
                );

                object.put(
                        "message",
                        item.getMessage()
                );

                object.put(
                        "time",
                        item.getTime()
                );

                object.put(
                        "read",
                        item.isRead()
                );

                array.put(object);
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        SharedPreferences preferences =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        preferences
                .edit()
                .putString(
                        KEY_NOTIFICATIONS,
                        array.toString()
                )
                .apply();
    }
}