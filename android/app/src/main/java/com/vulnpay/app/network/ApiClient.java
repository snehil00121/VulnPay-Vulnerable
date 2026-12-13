package com.vulnpay.app.network;

import com.vulnpay.app.BuildConfig;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static VulnPayApi instance;

    private static String getBaseUrl() {
        String url = BuildConfig.API_BASE_URL;
        if (url == null || url.trim().isEmpty()) {
            return "http://10.0.2.2:8888/";
        }
        return url.endsWith("/") ? url : url + "/";
    }

    public static synchronized VulnPayApi getApi() {
        if (instance == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(getBaseUrl())
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            instance = retrofit.create(VulnPayApi.class);
        }
        return instance;
    }
}