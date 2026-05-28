package com.example.sae302;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * The main activity of the application.
 */
public class MainActivity extends AppCompatActivity {

    // UI elements
    Button button_GetWeather, button_ExchangeRate;
    EditText et_DataInput, et_DataInput2;
    ListView lv_WeatherReport;
    TextView myTextView;
    ArrayAdapter<String> weatherAdapter;

    // Request queue for Volley
    RequestQueue requestQueue;

    // Calendar for date and time operations
    Calendar calendar;
    String dateTime;

    // OpenWeatherMap API constants
    private static final String WEATHER_API_URL = "XXXXXX";
    private static final String API_KEY = "XXXXX";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI elements
        button_GetWeather = findViewById(R.id.button_GetWeather);
        button_ExchangeRate = findViewById(R.id.button_ExchangeRate);
        et_DataInput = findViewById(R.id.et_DataInput);
        et_DataInput2 = findViewById(R.id.et_DataInput2);
        lv_WeatherReport = findViewById(R.id.lv_WeatherReport);
        myTextView = findViewById(R.id.myTextView);
        weatherAdapter = new ArrayAdapter<>(MainActivity.this, android.R.layout.simple_list_item_1);
        lv_WeatherReport.setAdapter(weatherAdapter);

        // Set the font to the TextView
        Typeface typeface = ResourcesCompat.getFont(this, R.font.sf_pro_medium);
        myTextView.setTypeface(typeface);

        // Initialize Volley request queue
        requestQueue = Volley.newRequestQueue(MainActivity.this);

        // Set click listener for the Get Weather button
        button_GetWeather.setOnClickListener(v -> {
            String cityName = et_DataInput.getText().toString().trim();

            if (!cityName.isEmpty()) {
                getWeatherData(cityName);
            } else {
                Toast.makeText(MainActivity.this, "Please enter a city name before submitting", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Fetches weather data from the OpenWeatherMap API.
     *
     * @param cityName The name of the city for which weather data is requested.
     */
    private void getWeatherData(String cityName) {
        String url = uriBuilder(cityName);

        @SuppressLint("DefaultLocale") JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null, response -> {
            String output;

            try {
                JSONArray weatherArray = response.getJSONArray("weather");
                JSONObject weatherObject = weatherArray.getJSONObject(0);
                String description = weatherObject.getString("description");

                JSONObject mainObject = response.getJSONObject("main");
                double temp = mainObject.getDouble("temp");
                double tempMax = mainObject.getDouble("temp_max");
                double tempMin = mainObject.getDouble("temp_min");
                int humidity = mainObject.getInt("humidity");

                JSONObject sysObject = response.getJSONObject("sys");
                int sunrise = sysObject.getInt("sunrise");
                int sunset = sysObject.getInt("sunset");
                String country = sysObject.getString("country");

                output = String.format("Current Weather of %s\nCurrent Temperature: → %.2f°\nMax/Min Temperature: ↑ %.2f° ↓ %.2f°\nHumidity: %d %%\nDescription: %s\nCountry: %s\nSunrise: %s\nSunset: %s",
                        cityName, temp, tempMax, tempMin, humidity, description, country, formatTime(sunrise), formatTime(sunset));

                weatherAdapter.clear();
                weatherAdapter.add(output);
                weatherAdapter.notifyDataSetChanged();

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            Log.e("Volley error occurred.", "Error: " + error.toString());
            Toast.makeText(getApplicationContext(), error.toString().trim(), Toast.LENGTH_SHORT).show();
        });

        requestQueue.add(jsonObjectRequest);
    }

    /**
     * Formats a timestamp to a human-readable time format.
     *
     * @param timestamp The timestamp to be formatted.
     * @return A formatted date and time string.
     */
    private String formatTime(int timestamp) {
        calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp * 1000L);
        @SuppressLint("SimpleDateFormat") SimpleDateFormat localSdf = new SimpleDateFormat("HH:mm aaa z");
        dateTime = localSdf.format(calendar.getTime());
        return dateTime;
    }

    /**
     * Builds the URL for OpenWeatherMap API based on the city name.
     *
     * @param cityName The name of the city for which the URL is built.
     * @return The complete URL for the OpenWeatherMap API.
     */
    private String uriBuilder(String cityName) {
        Uri.Builder builder = Uri.parse(WEATHER_API_URL).buildUpon();
        builder.appendQueryParameter("q", cityName);
        builder.appendQueryParameter("units", "metric");
        builder.appendQueryParameter("appid", API_KEY);
        return builder.build().toString();
    }

    /**
     * Navigates to the next page (CurrencyConverterActivity).
     *
     * @param view The view that triggered this method (button click).
     */
    public void onNextPageButtonClick(View view) {
        Intent intent = new Intent(MainActivity.this, CurrencyConverterActivity.class);
        startActivity(intent);
    }
}
