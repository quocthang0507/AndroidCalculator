package vn.edu.itdlu.a1610207.calculator.Core;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * HTTP client helper built on {@link HttpURLConnection}.
 */
public class ServiceHandler {
    public static final int GET = 1;
    public static final int POST = 2;
    private static final int TIMEOUT_MS = 10000;

    public ServiceHandler() {
    }

    public String makeServiceCall(String url, int method) {
        return makeServiceCall(url, method, null);
    }

    public String makeServiceCall(String requestUrl, int method, Map<String, String> params) {
        HttpURLConnection connection = null;
        try {
            String fullUrl = requestUrl;
            String encodedParams = encodeParams(params);
            if (method == GET && !encodedParams.isEmpty()) {
                fullUrl += (requestUrl.contains("?") ? "&" : "?") + encodedParams;
            }

            URL url = new URL(fullUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "AndroidCalculator/4.0");

            if (method == POST) {
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
                try (OutputStream os = connection.getOutputStream()) {
                    os.write(encodedParams.getBytes(StandardCharsets.UTF_8));
                }
            } else {
                connection.setRequestMethod("GET");
            }

            int responseCode = connection.getResponseCode();
            if (responseCode >= 200 && responseCode < 300) {
                try (InputStream is = connection.getInputStream()) {
                    return readStream(is);
                }
            }
            return null;
        } catch (IOException e) {
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String encodeParams(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (sb.length() > 0) {
                    sb.append('&');
                }
                sb.append(URLEncoder.encode(entry.getKey(), "UTF-8"));
                sb.append('=');
                sb.append(URLEncoder.encode(entry.getValue(), "UTF-8"));
            }
        } catch (IOException e) {
            return "";
        }
        return sb.toString();
    }

    private String readStream(InputStream is) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }
}
