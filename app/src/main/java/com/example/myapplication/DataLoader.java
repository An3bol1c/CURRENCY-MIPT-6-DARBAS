package com.example.myapplication;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DataLoader {
    private static final String TAG = "DataLoader";
    public static final String API_URL =
            "https://www.ecb.europa.eu/stats/eurofxref/eurofxref-daily.xml";

    public interface LoadListener {
        void onLoaded(String data);
        void onError(String message);
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public void loadData(final LoadListener listener) {
        Log.d(TAG, "Download started: " + API_URL);
        executor.execute(() -> {
            try {
                URL url = new URL(API_URL);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream()));
                StringBuilder builder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line).append("\n");
                }
                reader.close();
                connection.disconnect();

                Log.d(TAG, "Download finished, characters: " + builder.length());
                mainHandler.post(() -> listener.onLoaded(builder.toString()));
            } catch (Exception e) {
                Log.e(TAG, "Download failed: " + e.getMessage());
                mainHandler.post(() -> listener.onError(e.getMessage()));
            }
        });
    }
}