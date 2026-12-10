package com.supptic.spamguard.network;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    public static final String URL_DISTANTE = "https://spamguard.sikapal.org/";
    public static final String URL_LOCAL_EMULATEUR = "http://10.0.2.2:8000/";
    private static final String PREF_NAME = "SpamGuardPrefs";
    private static final String KEY_BASE_URL = "base_url";

    private static ApiService api;
    private static String currentBaseUrl;

    public static synchronized ApiService getApi(Context context) {
        String baseUrl = getBaseUrl(context);
        if (api == null || !baseUrl.equals(currentBaseUrl)) {
            currentBaseUrl = baseUrl;
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .build();
            api = new Retrofit.Builder()
                    .baseUrl(currentBaseUrl)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService.class);
        }
        return api;
    }

    public static synchronized ApiService getApi() {
        if (api == null) {
            currentBaseUrl = URL_DISTANTE;
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .build();
            api = new Retrofit.Builder()
                    .baseUrl(currentBaseUrl)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService.class);
        }
        return api;
    }

    public static String getBaseUrl(Context context) {
        if (context == null) return URL_DISTANTE;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_BASE_URL, URL_DISTANTE);
    }

    public static void setBaseUrl(Context context, String newUrl) {
        if (!newUrl.endsWith("/")) {
            newUrl += "/";
        }
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_BASE_URL, newUrl).apply();
        synchronized (RetrofitClient.class) {
            api = null; // Réinitialise l'instance Retrofit avec la nouvelle URL
        }
    }
}
