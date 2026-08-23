package com.nabta.app.network;

import android.content.Context;

import com.nabta.app.R;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static ApiService apiService;

    // Base URL comes from res/values/strings.xml (api_base_url) — set it once
    // there and every screen uses it. Never hardcode a token or secret here.
    public static ApiService getService(Context context) {
        if (apiService == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BASIC);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(new AuthInterceptor(context))
                    .addInterceptor(logging)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    // Render's free tier can take 30-60s to wake up from sleep —
                    // give it enough time instead of failing fast.
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();

            String baseUrl = context.getApplicationContext().getString(R.string.api_base_url);

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            apiService = retrofit.create(ApiService.class);
        }
        return apiService;
    }
}
