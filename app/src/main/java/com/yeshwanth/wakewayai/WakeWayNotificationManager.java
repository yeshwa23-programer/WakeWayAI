package com.yeshwanth.wakewayai;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class WakeWayNotificationManager {

    private static final String PREF_NAME =
            "wakeway_notifications";

    private static final String KEY_NOTIFICATIONS =
            "notifications";

    // =========================================================
    // ADD NOTIFICATION
    // =========================================================

    public static void addNotification(
            Context context,
            String title,
            String message
    ) {

        try {

            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            String oldData =
                    preferences.getString(
                            KEY_NOTIFICATIONS,
                            "[]"
                    );

            JSONArray oldArray =
                    new JSONArray(oldData);

            JSONArray newArray =
                    new JSONArray();

            JSONObject notification =
                    new JSONObject();

            notification.put(
                    "title",
                    title
            );

            notification.put(
                    "message",
                    message
            );

            notification.put(
                    "time",
                    System.currentTimeMillis()
            );

            notification.put(
                    "read",
                    false
            );

            // New notification first
            newArray.put(notification);

            for (int i = 0;
                 i < oldArray.length();
                 i++) {

                newArray.put(
                        oldArray.getJSONObject(i)
                );
            }

            preferences.edit()
                    .putString(
                            KEY_NOTIFICATIONS,
                            newArray.toString()
                    )
                    .apply();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    // =========================================================
    // GET NOTIFICATIONS
    // =========================================================

    public static ArrayList<JSONObject> getNotifications(
            Context context
    ) {

        ArrayList<JSONObject> list =
                new ArrayList<>();

        try {

            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            String data =
                    preferences.getString(
                            KEY_NOTIFICATIONS,
                            "[]"
                    );

            JSONArray array =
                    new JSONArray(data);

            for (int i = 0;
                 i < array.length();
                 i++) {

                list.add(
                        array.getJSONObject(i)
                );
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return list;
    }

    // =========================================================
    // MARK ALL AS READ
    // =========================================================

    public static void markAllAsRead(
            Context context
    ) {

        try {

            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            String data =
                    preferences.getString(
                            KEY_NOTIFICATIONS,
                            "[]"
                    );

            JSONArray array =
                    new JSONArray(data);

            for (int i = 0;
                 i < array.length();
                 i++) {

                array.getJSONObject(i)
                        .put("read", true);
            }

            preferences.edit()
                    .putString(
                            KEY_NOTIFICATIONS,
                            array.toString()
                    )
                    .apply();

        } catch (Exception e) {

            e.printStackTrace();
        }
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

        preferences.edit()
                .remove(KEY_NOTIFICATIONS)
                .apply();
    }

    // =========================================================
    // UNREAD COUNT
    // =========================================================

    public static int getUnreadCount(
            Context context
    ) {

        int count = 0;

        ArrayList<JSONObject> list =
                getNotifications(context);

        for (JSONObject object : list) {

            if (!object.optBoolean(
                    "read",
                    false
            )) {

                count++;
            }
        }

        return count;
    }
}