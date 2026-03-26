package com.code.files.utils;

import android.util.Log;

import org.json.JSONObject;

/**
 * Debug instrumentation - logs to logcat.
 * Run: adb logcat -s ExploraCarousel:E
 */
public final class DebugLog {
    private static final String TAG = "ExploraCarousel";

    public static void log(String location, String message, Object data, String hypothesisId) {
        String dataStr = "";
        if (data != null) dataStr = " | " + (data instanceof JSONObject ? data.toString() : data);
        Log.e(TAG, "[" + (hypothesisId != null ? hypothesisId : "") + "] " + location + " | " + message + dataStr);
    }
}
