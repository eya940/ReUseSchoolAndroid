
package com.example.reuseschoolandroid;

import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class HttpHandler {

    private static final String TAG = "HTTP_HANDLER";

    // GET Request
    public static String makeServiceCall(String urlString) {

        HttpURLConnection connection = null;

        try {

            URL url = new URL(urlString);

            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.setUseCaches(false);

            int code = connection.getResponseCode();

            InputStream input;

            if (code >= 200 && code < 300) {
                input = connection.getInputStream();
            } else {
                input = connection.getErrorStream();
            }

            if (input == null) {
                throw new Exception("Réponse vide. Code HTTP : " + code);
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(input, StandardCharsets.UTF_8)
            );

            StringBuilder result = new StringBuilder();

            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            }

            reader.close();

            Log.d(TAG, "GET Code : " + code);
            Log.d(TAG, "GET Response : " + result);

            return result.toString();

        } catch (Exception e) {

            Log.e(TAG, "GET Error : " + e.getMessage(), e);

            return null;

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    // POST Request
    public static String sendPostRequest(
            String urlString,
            String params
    ) {

        HttpURLConnection connection = null;

        try {

            URL url = new URL(urlString);

            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");
            connection.setDoOutput(true);

            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            connection.setRequestProperty(
                    "Content-Type",
                    "application/x-www-form-urlencoded; charset=UTF-8"
            );

            byte[] data = params.getBytes(StandardCharsets.UTF_8);

            OutputStream output = connection.getOutputStream();

            output.write(data);
            output.flush();
            output.close();

            int code = connection.getResponseCode();

            InputStream input;

            if (code >= 200 && code < 300) {
                input = connection.getInputStream();
            } else {
                input = connection.getErrorStream();
            }

            if (input == null) {
                throw new Exception("Réponse vide. Code HTTP : " + code);
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(input, StandardCharsets.UTF_8)
            );

            StringBuilder result = new StringBuilder();

            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            }

            reader.close();

            Log.d(TAG, "POST Code : " + code);
            Log.d(TAG, "POST Response : " + result);

            return result.toString();

        } catch (Exception e) {

            Log.e(TAG, "POST Error : " + e.getMessage(), e);

            return null;

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    // Encoder les données
    public static String encode(String value) throws Exception {

        return URLEncoder.encode(value, "UTF-8");
    }
}
