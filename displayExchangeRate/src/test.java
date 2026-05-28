import com.google.gson.*;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class test {

    public static final String API_KEY = "27af73c64e3f65320ff9709b";

    public static void main(String[] args) {
        try {
            // Remplacez "EUR" par le code de la monnaie locale que vous souhaitez convertir en dollars
            Scanner scan = new Scanner(System.in);

            System.out.println("Veuillez saisir la devise locale: ");
            String fromCurrency = scan.nextLine();

            System.out.println("Veuillez maintenant saisir la devise vers laquelle convertir: ");
            String toCurrency = scan.nextLine();

            System.out.println("Veuillez maintenant saisir le montant à convertir: ");
            double amount = scan.nextDouble(); 
            scan.nextLine();

            scan.close();

            // Appel à l'API ExchangeRate
            String exchangeRateResponse = getExchangeRate(fromCurrency, toCurrency);

            // Affichage du taux de conversion
            displayExchangeRate(exchangeRateResponse, fromCurrency, toCurrency, amount);

        } catch (IOException | URISyntaxException e) {
            System.err.println("Une erreur est survenue : " + e.getMessage());
        }
    }

    private static String getExchangeRate(String fromCurrency, String toCurrency)
            throws IOException, URISyntaxException {
        String apiUrl = "https://v6.exchangerate-api.com/v6/" + API_KEY + "/pair/" + fromCurrency + "/" + toCurrency;
        return sendHttpRequest(apiUrl);
    }

    private static void displayExchangeRate(String exchangeRateResponse, String fromCurrency, String toCurrency, double amountToConvert) {
        Gson gson = new Gson();
    
        try {
            JsonObject jsonObject = gson.fromJson(exchangeRateResponse, JsonObject.class);
    
            if (jsonObject != null && jsonObject.has("result") && jsonObject.get("result").getAsString().equals("success")) {
                double exchangeRate = getDoubleValue(jsonObject, "conversion_rate");
    
                if (!Double.isNaN(exchangeRate)) {
                    System.out.println("Le taux de change de " + fromCurrency + " vers " + toCurrency + " est : " + exchangeRate);
    
                    double convertedAmount = exchangeRate * amountToConvert;
    
                    System.out.println("Le montant converti est : " + convertedAmount + " " + toCurrency);
                } else {
                    System.err.println("Valeur de taux de change non valide.");
                }
            } else {
                System.err.println("Réponse invalide de l'API de taux de change.");
            }
        } catch (Exception e) {
            System.err.println("Une erreur est survenue lors de l'analyse de la réponse : " + e.getMessage());
        }
    }

    private static double getDoubleValue(JsonObject jsonObject, String key) {
        try {
            if (jsonObject != null && jsonObject.has(key) && !jsonObject.get(key).isJsonNull()) {
                return jsonObject.get(key).getAsBigDecimal().doubleValue();
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de l'extraction de la valeur double pour la clé '" + key + "'.");
        }
        return Double.NaN;
    }

    private static String sendHttpRequest(String urlString) throws IOException, URISyntaxException {
        URI uri = new URI(urlString);
        URL url = uri.toURL();

        HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();

        // Configuration de la requête
        urlConnection.setRequestMethod("GET");

        // Lecture de la réponse
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()))) {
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
}
