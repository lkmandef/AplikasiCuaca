package util;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.io.IOException;

public class FavoriteStore {
    private static final Path PATH = Paths.get(System.getProperty("user.home"), ".weather_favorites.txt");

    public static List<String> load() throws IOException {
        if (!Files.exists(PATH)) return new ArrayList<>();
        List<String> lines = Files.readAllLines(PATH, StandardCharsets.UTF_8);
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (String s : lines) {
            String t = s.trim();
            if (!t.isEmpty()) set.add(t);
        }
        return new ArrayList<>(set);
    }

    public static void addOne(String city) throws IOException {
        List<String> cur = load();
        if (cur.stream().noneMatch(s -> s.equalsIgnoreCase(city))) {
            cur.add(city);
            save(cur);
        }
    }

    public static void save(List<String> favorites) throws IOException {
        Files.write(PATH, favorites, StandardCharsets.UTF_8);
    }
}
