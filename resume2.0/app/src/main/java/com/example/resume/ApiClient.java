package com.example.resume;

import android.content.Context;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static Retrofit retrofit;

    // ⚠️ à adapter : URL de ton backend
    // - Sur l'émulateur Android : http://10.0.2.2:5000/
    // - Sur téléphone réel : http://IP_DE_TON_PC:5000/
    private static final String BASE_URL = "http://10.0.2.2:5000/";

    public static Retrofit getClient(Context context) {
        if (retrofit == null) {

            TokenManager tokenManager = new TokenManager(context.getApplicationContext());

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(360, TimeUnit.SECONDS)
                    .readTimeout(360, TimeUnit.SECONDS)
                    .writeTimeout(360, TimeUnit.SECONDS)
                    .addInterceptor(new AuthInterceptor(tokenManager))
                    .addInterceptor(logging)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
    public static ApiService getApiService(Context context) {
        if (retrofit == null) {
            getClient(context);  // initialise Retrofit si nécessaire
        }
        return retrofit.create(ApiService.class);
    }

}
