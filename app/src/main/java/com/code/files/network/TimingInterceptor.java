package com.code.files.network;

import android.util.Log;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Interceptor para medir tiempos de respuesta del backend.
 * Usar solo en debug para diagnosticar problemas de rendimiento.
 * Los logs aparecen en Logcat con el tag "ApiTiming".
 */
public class TimingInterceptor implements Interceptor {

    private static final String TAG = "ApiTiming";

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        long startNs = System.nanoTime();

        Response response = chain.proceed(request);

        long durationMs = (System.nanoTime() - startNs) / 1_000_000;
        String url = request.url().encodedPath();
        int code = response.code();

        Log.i(TAG, String.format("[%d ms] %s -> HTTP %d", durationMs, url, code));

        if (durationMs > 2000) {
            Log.w(TAG, ">>> PETICIÓN LENTA (>2s): " + url);
        }

        return response;
    }
}
