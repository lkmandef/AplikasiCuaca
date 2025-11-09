package service;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class WeatherService {
    private static final String API = "https://api.openweathermap.org/data/2.5/weather";

private static String getKey() {
    String k = System.getProperty("OWM_API_KEY");
    if (k == null || k.trim().isEmpty()) k = System.getenv("OWM_API_KEY");
    if (k == null || k.trim().isEmpty()) {
        throw new IllegalStateException("OWM_API_KEY tidak ditemukan.");
    }
    return k.trim(); 
}

    public String fetchRaw(String city) throws IOException {
        String urlStr = API + "?q=" + URLEncoder.encode(city, "UTF-8")
                + "&appid=" + getKey() + "&units=metric&lang=id";

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10_000);
        conn.setReadTimeout(10_000);

        int code = conn.getResponseCode();
        InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
        String body;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            body = br.lines().collect(Collectors.joining("\n"));
        }
        if (code != 200) throw new IOException("HTTP " + code + ": " + body);
        return body;
    }
}
