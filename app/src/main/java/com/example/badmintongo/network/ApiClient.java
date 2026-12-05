package com.example.badmintongo.network;

import android.content.Context;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {


    public static String BASE_URL = "http://192.168.1.65:8080/";

    private static Retrofit retrofit = null;

    public static Retrofit getClient(Context context) {
        if (retrofit == null) {
            SessionManager sessionManager = new SessionManager(context);

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .addInterceptor(chain -> {
                        Request original = chain.request();
                        Request.Builder builder = original.newBuilder()
                                .header("Accept", "application/json");

                        String token = sessionManager.getToken();
                        if (token != null && !token.isEmpty()) {
                            builder.header("Authorization", "Bearer " + token);
                        }
                        return chain.proceed(builder.build());
                    })
                    .addInterceptor(logging)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static void resetClient() {
        retrofit = null;
    }

    public static void setBaseUrl(String baseUrl) {
        if (baseUrl != null && !baseUrl.trim().isEmpty()) {
            String normalized = baseUrl.trim();
            if (!normalized.endsWith("/")) {
                normalized += "/";
            }
            BASE_URL = normalized;
            resetClient();
        }
    }

    /**
     * Trích xuất thông báo lỗi từ JSON ErrorResponse của Spring Boot GlobalExceptionHandler.
     */
    public static String parseErrorMessage(Response<?> response, String defaultMessage) {
        if (response == null) {
            return defaultMessage;
        }
        try (ResponseBody errorBody = response.errorBody()) {
            if (errorBody == null) {
                return defaultMessage;
            }
            String raw = errorBody.string();
            if (raw == null || raw.trim().isEmpty()) {
                return defaultMessage;
            }
            JsonElement rootElement = JsonParser.parseString(raw);
            if (!rootElement.isJsonObject()) {
                return defaultMessage;
            }
            JsonObject obj = rootElement.getAsJsonObject();

            if (obj.has("errors") && obj.get("errors").isJsonObject()) {
                JsonObject errors = obj.getAsJsonObject("errors");
                StringBuilder sb = new StringBuilder();
                for (Map.Entry<String, JsonElement> entry : errors.entrySet()) {
                    if (entry.getValue() != null && !entry.getValue().isJsonNull()) {
                        if (sb.length() > 0) sb.append("\n");
                        sb.append(entry.getValue().getAsString());
                    }
                }
                if (sb.length() > 0) {
                    return sb.toString();
                }
            }

            if (obj.has("message") && !obj.get("message").isJsonNull()) {
                String msg = obj.get("message").getAsString();
                if (msg != null && !msg.trim().isEmpty()) {
                    return msg;
                }
            }
        } catch (Exception ignored) {
        }
        return defaultMessage;
    }
}
