package model;

public class WeatherData {
    public final String city;
    public final String main;        // ex: Clear, Clouds
    public final String description; // ex: langit cerah
    public final String icon;        // ex: 10d
    public final double tempC;
    public final double humidity;
    public final double wind;
    public final double pressure;
    public final long   timestamp;   // epoch seconds

    public WeatherData(String city, String main, String description, String icon,
                       double tempC, double humidity, double wind, double pressure, long timestamp) {
        this.city = city; this.main = main; this.description = description; this.icon = icon;
        this.tempC = tempC; this.humidity = humidity; this.wind = wind; this.pressure = pressure; this.timestamp = timestamp;
    }
}
