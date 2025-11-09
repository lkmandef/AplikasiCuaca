package service;

import com.google.gson.*;
import model.WeatherData;

public class WeatherParser {
    private static final Gson G = new Gson();

    public static WeatherData parse(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();

        String city = root.get("name").getAsString();
        long dt     = root.get("dt").getAsLong();

        JsonObject main = root.getAsJsonObject("main");
        double temp     = main.get("temp").getAsDouble();
        double hum      = main.get("humidity").getAsDouble();
        double press    = main.get("pressure").getAsDouble();

        JsonObject wind = root.getAsJsonObject("wind");
        double windSpd  = wind.has("speed") ? wind.get("speed").getAsDouble() : 0.0;

        JsonArray weArr = root.getAsJsonArray("weather");
        JsonObject w    = weArr.get(0).getAsJsonObject();
        String wMain    = w.get("main").getAsString();
        String wDesc    = w.has("description") ? w.get("description").getAsString() : "";
        String wIcon    = w.has("icon") ? w.get("icon").getAsString() : "";

        return new WeatherData(city, wMain, wDesc, wIcon, temp, hum, windSpd, press, dt);
    }
}
