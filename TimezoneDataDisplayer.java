import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

public class TimezoneDataDisplayer {
    private static void displayTimeZoneData(String timezoneResponse) {
    
        Gson gson = new Gson();
        try {
            JsonElement jsonElement = JsonParser.parseString(timezoneResponse);
    
            if (jsonElement.isJsonObject()) {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
    
                // Check for the existence of fields before extracting values
                String abbreviation = jsonObject.get( "abbreviation").getAsString();
                String datetime = jsonObject.get( "datetime").getAsString();
                String timezone = jsonObject.get( "timezone").getAsString();
                String utc_offset = jsonObject.get( "utc_offset").getAsString();
    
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
                    displayTimeZoneData(firstElement.toString());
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
}
