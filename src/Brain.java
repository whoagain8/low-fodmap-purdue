import com.google.gson.*;
import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

// run: java -cp lib/gson-2.15.0.jar src/Main.java
public class Brain {
    public ArrayList<Item> brain(String args[]) throws MenuException {
        if (args.length != 2) {
            throw new MenuException("Usage: java -cp lib/gson-2.15.0.jar src/Main.java [court] [date].");
        }
        try {
            LocalDate.parse(args[1]);
        } catch (DateTimeParseException e) {
            throw new MenuException("Date not valid. Use YYYY-MM-DD.");
        }
        String court = args[0].substring(0, 1).toUpperCase() + args[0].substring(1).toLowerCase();
        String date = args[1];

        ArrayList<Item> results = new ArrayList<>();
        ArrayList<String> triggers = load();  // loading triggers

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(String.format("https://api.hfs.purdue.edu/menus/v2/locations/%s/%s", court, date)))
            .GET()
            .build();

        HttpResponse<String> response = null;
        try {
            response =
                client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            IO.println("Unable to connect with API");
            throw new MenuException("Unable to connect with API");
        }

        if (response.statusCode() == 500) {
            throw new MenuException("You may have mistyped the court! Available courts: Earhart, Wiley, Ford, Hillenbrand, Windsor");
        }

        if (response.statusCode() != 200) {
            throw new MenuException("Status code: " + response.statusCode());
        }

        IO.println(court + " " + date);
        
        JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
        JsonArray meals = root.getAsJsonArray("Meals");

        for (JsonElement m : meals) {  // for each meal
            JsonObject meal = m.getAsJsonObject();
            String mealName = meal.get("Name").getAsString();
            if (meal.get("Status").getAsString().equals("Closed")) {
                IO.println(mealName + ": CLOSED");
                continue;
            } else {
                JsonArray stations = meal.getAsJsonArray("Stations");
                for (JsonElement s : stations) {  // for each station
                    JsonObject station = s.getAsJsonObject();
                    JsonArray items = station.getAsJsonArray("Items");
                    for (JsonElement i : items) {  // for each item at a station
                        JsonObject item = i.getAsJsonObject();
                        String name = item.get("Name").getAsString();
                        String id = item.get("ID").getAsString();
                        HttpRequest request1 = HttpRequest.newBuilder()
                            .uri(URI.create("https://api.hfs.purdue.edu/menus/v2/items/" + id))
                            .GET()
                            .build();

                        HttpResponse<String> ingList = null;
                        try {
                            ingList =
                                client.send(request1, HttpResponse.BodyHandlers.ofString());
                        } catch (Exception e) {
                            throw new MenuException("Unable to connect with API");
                        }
                        if (ingList.statusCode() != 200) {
                            throw new MenuException("Status code: " + ingList.statusCode());
                        }
                        
                        JsonObject list = JsonParser.parseString(ingList.body()).getAsJsonObject();
                        if (list.get("Ingredients") == null) {
                            ArrayList<String> temp = identify(triggers, name);
                            if (temp.size() == 0) {
                                results.add(new Item(mealName, name, "INGREDIENTS NOT KNOWN", temp));
                            } else {
                                results.add(new Item(mealName, name, "NOT SAFE", temp));
                            }
                            continue;
                        }
                        String ingredients = list.get("Ingredients").getAsString();
                        ArrayList<String> verdict = identify(triggers, ingredients);
                        if (verdict.size() > 0) {
                            results.add(new Item(mealName, name, "NOT SAFE", verdict));
                        } else {
                            results.add(new Item(mealName, name, "SAFE", verdict));
                        }

                    }
                }
            }
        }
        return results;
    }
    public ArrayList<String> load() {
        ArrayList<String> temp = new ArrayList<>();
        String read = "";

        try (BufferedReader br = new BufferedReader(new FileReader("triggers.txt"))) {
            while ((read = br.readLine()) != null) {
                temp.add(read);
            }
        } catch (IOException e) {
            IO.println("CAUTION! triggers.txt not found");
            System.exit(1);
        }
        return temp;
    }

    public ArrayList<String> identify(ArrayList<String> triggers, String ingredients) {
        String ingLower = ingredients.toLowerCase();
        ArrayList<String> identified = new ArrayList<>();
        for (String t : triggers) {
            Pattern p = Pattern.compile("\\b" + t);
            if (p.matcher(ingLower).find()) {
                identified.add(t);
            }
        }
        return identified;
    }
}
