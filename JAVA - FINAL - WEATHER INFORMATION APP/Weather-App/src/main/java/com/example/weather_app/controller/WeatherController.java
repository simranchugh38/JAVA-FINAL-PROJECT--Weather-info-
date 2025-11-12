package com.example.weather_app.controller;

import org.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Controller
public class WeatherController {

    private final String apiKey = "3bccdcd18df149975925734c20c678e0"; // 🔹 Replace with your actual OpenWeatherMap API key

    @GetMapping("/weather")
    public String getWeather(@RequestParam("city") String city, Model model) {
        try {
            String urlString = "https://api.openweathermap.org/data/2.5/weather?q=" + city
                    + "&appid=" + apiKey + "&units=metric";

            URL url = new URI(urlString).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            JSONObject json = new JSONObject(response.toString());

            // 🌤️ Extract weather details
            JSONObject main = json.getJSONObject("main");
            JSONObject wind = json.getJSONObject("wind");
            JSONObject sys = json.getJSONObject("sys");

            String weatherDescription = json.getJSONArray("weather").getJSONObject(0).getString("description");
            double temperature = main.getDouble("temp");
            int humidity = main.getInt("humidity");
            double windSpeed = wind.getDouble("speed");
            String country = sys.getString("country");

            // 🌅 Convert sunrise/sunset (UNIX → human readable)
            long sunrise = sys.getLong("sunrise");
            long sunset = sys.getLong("sunset");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
            String sunriseTime = Instant.ofEpochSecond(sunrise)
                    .atZone(ZoneId.systemDefault())
                    .format(formatter);
            String sunsetTime = Instant.ofEpochSecond(sunset)
                    .atZone(ZoneId.systemDefault())
                    .format(formatter);

            // 🌎 Add attributes to the model
            model.addAttribute("city", city);
            model.addAttribute("country", country);
            model.addAttribute("weatherDescription", weatherDescription);
            model.addAttribute("temperature", temperature);
            model.addAttribute("humidity", humidity);
            model.addAttribute("windSpeed", windSpeed);
            model.addAttribute("sunrise", sunriseTime);
            model.addAttribute("sunset", sunsetTime);

        } catch (Exception e) {
            model.addAttribute("error", "City not found or API error!");
            e.printStackTrace();
        }
        return "weather"; // renders weather.html
    }
}
