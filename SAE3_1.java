import com.google.gson.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class SAE3_1 {
    public static final String API_KEY = "0d2a50125839012c248d06c9f11a8704";

    public static void main(String[] args) throws UnsupportedEncodingException {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter a town : ");
        String city = scanner.nextLine();

        System.out.print("Enter now a country : ");
        String country = scanner.nextLine();

        System.out.print("Enter now a continent : ");
        String continent = scanner.nextLine();

        scanner.close();
        if (city.isEmpty()) {
            System.err.println("Please enter values !");
            return;
        }

        // Appel aux API
        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8.toString());
        String encodedCountry = URLEncoder.encode(country, StandardCharsets.UTF_8.toString());
        String encodedContinent = URLEncoder.encode(continent, StandardCharsets.UTF_8.toString());

        String weather = "http://api.openweathermap.org/data/2.5/weather?q=" + encodedCity + "&units=metric&cnt=2&appid=" + API_KEY;
        System.out.println(weather);
        String currency = "https://restcountries.com/v3.1/name/" + encodedCountry;
        city = city.replace(" ","_");
        String timezone = "https://worldtimeapi.org/api/timezone/"+encodedContinent+"/"+city;
        System.out.println(timezone);
        try {
            String weatherResponse = sendHttpRequest(weather);
            String currencyResponse = sendHttpRequest(currency);
            String timezoneResponse = sendHttpRequest(timezone);

            // Affichage de la météo
            displayWeatherData(weatherResponse,continent,city);

            // Affichage de la devise
            displayCurrencyData(currencyResponse);
            //
            displayTimezoneData(timezoneResponse);

        } catch (IOException | URISyntaxException e) {
            System.err.println("It seems like an exception was caught : " + e.getMessage());
        }
    }

    private static void displayWeatherData(String weatherResponse,String continent ,String city) {
        Gson gson = new Gson();

        try {
            JsonObject jsonObject = gson.fromJson(weatherResponse, JsonObject.class);

            if (jsonObject != null) {
                // Accéder au tableau "weather"
                JsonArray weatherArray = jsonObject.getAsJsonArray("weather");

                // Vérifier si le tableau contient des éléments
                if (!weatherArray.isJsonNull() && weatherArray.size() > 0) {
                    // Accéder au premier élément du tableau
                    JsonObject weatherObject = weatherArray.get(0).getAsJsonObject();

                    // Accéder à la propriété "description"
                    JsonElement descriptionElement = weatherObject.get("description");

                    // Afficher la description
                    System.out.println("Description of time : " + descriptionElement);
                } else {
                    System.out.println("No data found. Something went wrong");
                }

                // Afficher d'autres informations météo si nécessaire
                String temperature = getJsonValue(jsonObject, "main.temp");
                String humidity = getJsonValue(jsonObject, "main.humidity");
                String sunriseTimestamp = getJsonValue(jsonObject, "sys.sunrise");
                String countryISO = getJsonValue(jsonObject, "sys.country");
                System.out.println("The temperature is: " + temperature + " °C");
                System.out.println("Humidity is : " + humidity + "%");
                System.out.println("Sunrise is at : " + convertUnixTimestampToDateTime(sunriseTimestamp,continent,city));
                System.out.println("Country ISO code is : " + countryISO);
            }
        } catch (JsonSyntaxException e) {
            System.err.println("An error occured in the process of retrieving weather data. Please try again : " + e.getMessage());
        }
    }

    private static void displayCurrencyData(String currencyResponse) {
        Gson gson = new Gson();
        try {
            JsonArray jsonArray = gson.fromJson(currencyResponse, JsonArray.class);

            if (jsonArray != null && jsonArray.size() > 0) {
                JsonObject countryObject = jsonArray.get(0).getAsJsonObject();
                JsonObject currenciesObject = countryObject.getAsJsonObject("currencies");
                if (currenciesObject != null && currenciesObject.size() > 0) {
                    // Assuming there is only one currency for simplicity
                    String currencyCode = currenciesObject.keySet().iterator().next();
                    JsonObject currencyInfo = currenciesObject.getAsJsonObject(currencyCode);

                    String currencyName = currencyInfo.get("name").getAsString();
                    String region = countryObject.get("region").getAsString();

                    System.out.println("Currency Code: " + currencyCode);
                    System.out.println("Currency Name: " + currencyName);
                    System.out.println("The region is: " + region);
                } else {
                    System.out.println("No currency data found for the country.");
                }
            } else {
                System.out.println("No data found in the Array.");
            }
        } catch (JsonSyntaxException e) {
            System.err.println("A Json exception occurred while processing currency data: " + e.getMessage());
        }
    }

    private static void displayTimezoneData(String timezoneResponse) {
        Gson gson = new Gson();
        try {
            JsonElement jsonElement = JsonParser.parseString(timezoneResponse);

            if (jsonElement.isJsonObject()) {
                JsonObject jsonObject = jsonElement.getAsJsonObject();

                // Check for the existence of fields before extracting values
                String abbreviation = jsonObject.get("abbreviation").getAsString();
                String datetime = jsonObject.get("datetime").getAsString();
                String timezone = jsonObject.get("timezone").getAsString();
                String utc_offset = jsonObject.get("utc_offset").getAsString();

                // Display information only if the field is present
                if (abbreviation != null) {
                    System.out.println("Abbreviation: " + abbreviation);
                }
                if (datetime != null) {
                    System.out.println("Datetime: " + datetime);
                }
                if (timezone != null) {
                    System.out.println("Timezone: " + timezone);
                }
                if (utc_offset != null) {
                    System.out.println("UTC Offset: " + utc_offset);
                }
            } else if (jsonElement.isJsonArray()) {
                System.out.println("Received a JSON array. Trying to extract information from the first element.");
                JsonArray jsonArray = gson.fromJson(timezoneResponse, JsonArray.class);

                if (jsonArray.size() > 0) {
                    JsonObject firstElement = jsonArray.get(0).getAsJsonObject();
                    displayTimezoneData(firstElement.toString());
                } else {
                    System.out.println("No data found in the array.");
                }
            } else {
                System.out.println("Unexpected JSON format. Unable to process.");
            }

        } catch (JsonSyntaxException e) {
            System.err.println("A Json exception occurred while retrieving timezone data. Please try again");
            e.printStackTrace();
        }
    }

    // De cette façon, si l'un des champs attendus n'est pas présent dans la réponse JSON,
    // le code imprimera un message indiquant que les informations ne sont pas disponibles,
    // plutôt que de potentiellement lancer une exception NullPointerException.


    private static String sendHttpRequest(String urlString) throws IOException, URISyntaxException {
        URI uri = new URI(urlString);
        URL url = uri.toURL();

        HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();

        // Configuration de la requête
        urlConnection.setRequestMethod("GET");

        // Lecture de la réponse
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(urlConnection.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            return response.toString();
        } finally {
            urlConnection.disconnect();
        }
    }

    private static String getJsonValue(JsonObject jsonObject, String key) {
        String[] keys = key.split("\\.");

        for (int i = 0; i < keys.length - 1; i++) {
            if (jsonObject.has(keys[i])) {
                jsonObject = jsonObject.getAsJsonObject(keys[i]);
            } else {
                return null;
            }
        }

        return jsonObject.has(keys[keys.length - 1]) ? jsonObject.get(keys[keys.length - 1]).getAsString() : null;
    }

    public static String convertUnixTimestampToDateTime(String unixTimestamp,String continent, String city) {
        try {
            long timestamp = Long.parseLong(unixTimestamp) * 1000L;
            Instant instant = Instant.ofEpochMilli(timestamp);

            // Obtention de la zone horaire locale
            ZoneId zoneId = ZoneId.of(continent+"/"+city);

            // Conversion en LocalDateTime dans le fuseau horaire local
            LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, zoneId);

            // Formatage de la date et de l'heure
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
            return localDateTime.format(formatter);
        } catch (NumberFormatException e) {
            // Gestion de l'exception (par exemple, journalisation d'une erreur ou retour d'une valeur par défaut)
            e.printStackTrace();  // Journalisation de la trace de la pile de l'exception pour le débogage
            return "Invalid timestamp";
        }
    }
}