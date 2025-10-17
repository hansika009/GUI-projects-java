import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
// A simple library to help read the data from the weather service.
// You may need to add this library (e.g., json-20231013.jar) to your project.
import org.json.JSONObject;


public class WeatherApp {

    // IMPORTANT: Replace with your own free API key from OpenWeatherMap
    private static final String API_KEY = "YOUR_API_KEY_HERE";
    private static final String API_URL = "http://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric";

    private static JFrame frame;
    private static JTextField cityField;
    private static JTextArea weatherDisplay;
    private static JLabel statusLabel;

    public static void main(String[] args) {
        // Create and set up the main window
        frame = new JFrame("Live Weather Dashboard");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(450, 400);
        frame.setLayout(new BorderLayout(10, 10));
        frame.setLocationRelativeTo(null); // Center the frame

        // --- UI Components ---

        // Input Panel
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JLabel cityLabel = new JLabel("Enter City Name:");
        cityField = new JTextField(15);
        JButton fetchButton = new JButton("Get Weather");

        inputPanel.add(cityLabel);
        inputPanel.add(cityField);
        inputPanel.add(fetchButton);

        // Display Panel
        weatherDisplay = new JTextArea();
        weatherDisplay.setEditable(false);
        weatherDisplay.setFont(new Font("Monospaced", Font.PLAIN, 16));
        weatherDisplay.setOpaque(false);
        weatherDisplay.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane scrollPane = new JScrollPane(weatherDisplay);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Weather Information"));

        // Status Panel
        statusLabel = new JLabel("Enter a city and click 'Get Weather'.");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Add components to frame
        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(statusLabel, BorderLayout.SOUTH);

        // --- Action Listener ---
        fetchButton.addActionListener(e -> fetchWeatherData());
        cityField.addActionListener(e -> fetchWeatherData()); // Allow pressing Enter

        // Make the frame visible
        frame.setVisible(true);
    }

    private static void fetchWeatherData() {
        String city = cityField.getText().trim();
        if (city.isEmpty()) {
            statusLabel.setText("Please enter a city name.");
            return;
        }

        if (API_KEY.equals("YOUR_API_KEY_HERE")) {
            weatherDisplay.setText("");
            statusLabel.setText("ERROR: Please replace 'YOUR_API_KEY_HERE' in the code.");
            return;
        }
        
        statusLabel.setText("Fetching data for " + city + "...");
        weatherDisplay.setText("");

        // Use SwingWorker to perform network operations off the Event Dispatch Thread
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                URL url = new URL(String.format(API_URL, city, API_KEY));
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    String inputLine;
                    StringBuilder response = new StringBuilder();
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();
                    return response.toString();
                } else {
                    // Return error message with response code
                    return "Error: " + responseCode;
                }
            }

            @Override
            protected void done() {
                try {
                    String result = get();
                    if (result.startsWith("Error:")) {
                        statusLabel.setText("Failed to fetch data. City not found or network issue.");
                    } else {
                        parseAndDisplayWeather(result);
                        statusLabel.setText("Successfully fetched data for " + city + ".");
                    }
                } catch (Exception e) {
                    statusLabel.setText("An error occurred: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        };

        worker.execute();
    }

    private static void parseAndDisplayWeather(String jsonResponse) {
        try {
            JSONObject jsonObject = new JSONObject(jsonResponse);

            // Extract main weather information
            JSONObject main = jsonObject.getJSONObject("main");
            double temp = main.getDouble("temp");
            double feelsLike = main.getDouble("feels_like");
            int humidity = main.getInt("humidity");

            // Extract weather description
            JSONObject weather = jsonObject.getJSONArray("weather").getJSONObject(0);
            String description = weather.getString("description");
            
            // Extract wind information
            JSONObject wind = jsonObject.getJSONObject("wind");
            double windSpeed = wind.getDouble("speed");

            // Format and display the data
            String displayText = String.format(
                "City: %s, %s\n\n" +
                "Temperature: %.1f°C\n" +
                "Feels Like:  %.1f°C\n" +
                "Condition:   %s\n" +
                "Humidity:    %d%%\n" +
                "Wind Speed:  %.1f m/s",
                jsonObject.getString("name"),
                jsonObject.getJSONObject("sys").getString("country"),
                temp,
                feelsLike,
                description,
                humidity,
                windSpeed
            );

            weatherDisplay.setText(displayText);
        } catch (Exception e) {
            weatherDisplay.setText("Error parsing weather data.");
            e.printStackTrace();
        }
    }
}

