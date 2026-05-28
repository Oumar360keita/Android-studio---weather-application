package com.example.sae302;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.*;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.*;

/**
 * Activity for currency conversion functionality.
 */
public class CurrencyConverterActivity extends AppCompatActivity {

    // UI elements
    EditText from_Text, to_Text, amount_Text;
    Button button;
    TextView textView;
    RequestQueue requestQueue;

    // API constants
    private static final String CURRENCY_API_URL = "https://v6.exchangerate-api.com/v6/";
    public static final String CURRENCY_API_KEY = "27af73c64e3f65320ff9709b";

    // Adapter for displaying currency conversion information
    ArrayAdapter<String> currencyAdapter;

    /**
     * Called when the activity is first created.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being
     *                           shut down, this Bundle contains the data it most recently supplied
     *                           in onSaveInstanceState(Bundle).
     */
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_currency_converter);

        // Initialize UI elements
        button = findViewById(R.id.button);
        from_Text = findViewById(R.id.from_Text);
        to_Text = findViewById(R.id.to_Text);
        amount_Text = findViewById(R.id.amount_Text);
        textView = findViewById(R.id.textView);

        // Initialize Volley request queue
        requestQueue = Volley.newRequestQueue(CurrencyConverterActivity.this);

        // Set click listener for the conversion button
        button.setOnClickListener(v -> {
            String fromCurrency = from_Text.getText().toString().trim();
            double amount = 0;
            if (!fromCurrency.isEmpty()) {
                exchangeRate(fromCurrency, amount);
            }
        });
    }

    /**
     * Fetches the exchange rate for the specified currency and updates the UI with the converted amount.
     *
     * @param fromCurrency The base currency for conversion.
     * @param amount       The amount to convert.
     */
    public void exchangeRate(String fromCurrency, double amount) {
        String url = uriBuilder(fromCurrency);

        @SuppressLint("DefaultLocale") JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null, response -> {
            try {
                // Assuming the response contains the exchange rate information
                String baseCode = response.getString("base_code");
                String targetCode = response.getString("target_code");
                double exchangeRate = response.getDouble("conversion_rate");

                double convertedAmount = exchangeRate * amount;
                to_Text.setText(String.valueOf(convertedAmount));

                String output = String.format("Exchange rate from %s to %s: %.2f\nConverted Amount: %.2f",
                        baseCode, targetCode, exchangeRate, convertedAmount);

                currencyAdapter.clear();
                currencyAdapter.add(output);

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            Log.e("Volley_error", "Error : " + error.toString());
            Toast.makeText(CurrencyConverterActivity.this, "Error fetching exchange rate", Toast.LENGTH_SHORT).show();
        });

        requestQueue.add(jsonObjectRequest);
    }

    /**
     * Builds the URL for the currency conversion API.
     *
     * @param fromCurrency The base currency for conversion.
     * @return The complete URL for the currency conversion API.
     */
    private String uriBuilder(String fromCurrency) {
        // Assuming the API uses "/pair/" as part of the URL
        return CURRENCY_API_URL + CURRENCY_API_KEY + "/pair/" + fromCurrency;
    }
}
