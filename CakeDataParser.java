import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CakeDataParser {

    public static void main(String[] args) {
        String jsonData = """
        {
            "items": {
                "item": [
                    {
                        "name": "Cake",
                        "ppu": 0.55,
                        "batters": {
                            "batter": [
                                { "id": "1001", "type": "Regular" },
                                { "id": "1002", "type": "Chocolate" },
                                { "id": "1003", "type": "Blueberry" },
                                { "id": "1004", "type": "Devil's Food" }
                            ]
                        },
                        "topping": [
                            { "id": "5001", "type": "None" },
                            { "id": "5002", "type": "Glazed" },
                            { "id": "5005", "type": "Sugar" },
                            { "id": "5007", "type": "Powdered Sugar" },
                            { "id": "5006", "type": "Chocolate with Sprinkles" },
                            { "id": "5003", "type": "Chocolate" },
                            { "id": "5004", "type": "Maple" }
                        ]
                    }
                ]
            }
        }
        """;

        List<String> result = extractTypesByIdSuffix(jsonData, "002");

        System.out.println("Type values where ID ends with '002' (sorted):");
        result.forEach(System.out::println);
    }

    public static List<String> extractTypesByIdSuffix(String jsonData, String idSuffix) {
        List<String> types = new ArrayList<>();

        JSONObject root = new JSONObject(jsonData);
        JSONArray items = root.getJSONObject("items").getJSONArray("item");

        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);

            // Check batters
            JSONArray batters = item.getJSONObject("batters").getJSONArray("batter");
            collectMatchingTypes(batters, idSuffix, types);

            // Check toppings
            JSONArray toppings = item.getJSONArray("topping");
            collectMatchingTypes(toppings, idSuffix, types);
        }

        Collections.sort(types);
        return types;
    }

    private static void collectMatchingTypes(JSONArray array, String idSuffix, List<String> types) {
        for (int i = 0; i < array.length(); i++) {
            JSONObject entry = array.getJSONObject(i);
            if (entry.getString("id").endsWith(idSuffix)) {
                types.add(entry.getString("type"));
            }
        }
    }
}
