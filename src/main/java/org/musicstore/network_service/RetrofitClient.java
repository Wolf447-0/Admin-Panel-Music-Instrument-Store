package org.musicstore.network_service;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import org.musicstore.network_service.api_interface.AuthApi;
import org.musicstore.network_service.api_interface.ProductApi;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class RetrofitClient {

    private static RetrofitClient mInstance;
    private static final String BASE_URL = "http://192.168.1.13:8080/";

    private final Retrofit mRetrofit;
    private final TokenManager tokenManager;

    private RetrofitClient() {
        this.tokenManager = TokenManager.getInstance();

        HttpLoggingInterceptor loggInterceptor = new HttpLoggingInterceptor();
        loggInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        Interceptor authInterceptor = new Interceptor() {
            @Override
            public Response intercept(Chain chain) throws IOException {
                Request originalRequest = chain.request();
                String authToken = tokenManager.getAccessToken();

                if (authToken == null || authToken.isEmpty()) {
                    return chain.proceed(originalRequest);
                }

                Request newRequest = originalRequest.newBuilder()
                        .header("Authorization", "Bearer " + authToken)
                        .build();
                return chain.proceed(newRequest);
            }
        };

        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(loggInterceptor)
                .readTimeout(15, TimeUnit.SECONDS)
                .connectTimeout(15, TimeUnit.SECONDS)
                .build();

        this.mRetrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(okHttpClient)
                .build();
    }

    public static synchronized RetrofitClient getInstance() {
        if (mInstance == null) {
            mInstance = new RetrofitClient();
        }
        return mInstance;
    }

    public Retrofit getRetrofit() {
        return mRetrofit;
    }

    public AuthApi getAuthApi(){
        return mRetrofit.create(AuthApi.class);
    }

    public ProductApi getProductApi(){
        return mRetrofit.create(ProductApi.class);
    }
}