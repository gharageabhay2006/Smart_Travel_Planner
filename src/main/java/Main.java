// Main.java
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.*;

public class Main {
    private static TelegramBot bot;
    private static TravelPlanner planner;
    private static Map<Long, String> userState = new HashMap<>();
    private static Map<Long, String[]> tempRouteData = new HashMap<>();

    public static void main(String[] args) {
        String botToken = System.getenv("TELEGRAM_BOT_TOKEN");
        if (botToken == null || botToken.trim().isEmpty()) {
            System.err.println("Error: TELEGRAM_BOT_TOKEN environment variable is missing or empty.");
            System.err.println("Please set TELEGRAM_BOT_TOKEN before running SmartTravelPlanner.");
            System.exit(1);
        }
        bot = new TelegramBot(botToken.trim());
        planner = new TravelPlanner();

        bot.setUpdatesListener(updates -> {
            for (Update update : updates) {
                if (update.message() != null && update.message().text() != null) {
                    long chatId = update.message().chat().id();
                    String message = update.message().text().trim();
                    String state = userState.getOrDefault(chatId, "");

                    if (message.equalsIgnoreCase("/start")) {
                        showMainMenu(chatId);
                    }
                    else if (state.startsWith("route_source")) {
                        handleRouteSource(chatId, message);
                    }
                    else if (state.startsWith("route_dest")) {
                        handleRouteDest(chatId, message);
                    }
                    else if (state.startsWith("alert_source")) {
                        handleAlertSource(chatId, message);
                    }
                    else if (state.startsWith("alert_dest")) {
                        handleAlertDest(chatId, message);
                    }
                    else if (state.startsWith("alert_message")) {
                        handleAlertMessage(chatId, message);
                    }
                    else if (state.startsWith("fuel_source")) {
                        handleFuelSource(chatId, message);
                    }
                    else if (state.startsWith("fuel_dest")) {
                        handleFuelDest(chatId, message);
                    }
                    else if (state.startsWith("fuel_price")) {
                        handleFuelPrice(chatId, message);
                    }
                    else {
                        handleMainMenu(chatId, message);
                    }
                }
            }
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });
    }

    private static void showMainMenu(long chatId) {
        String menu = "🚗 *Welcome to Travel Planner Bot!* 🚗\n\n" +
                "Please choose an option:\n" +
                "a. Find the shortest route\n" +
                "b. Add traffic alert for a route\n" +
                "c. Update fuel cost for a route\n" +
                "d. Exit\n\n" +
                "Type your choice (a/b/c/d):";

        bot.execute(new SendMessage(chatId, menu).parseMode(ParseMode.Markdown));
        userState.put(chatId, "main_menu");
    }

    private static void handleMainMenu(long chatId, String choice) {
        choice = choice.toLowerCase();
        switch (choice) {
            case "a":
                bot.execute(new SendMessage(chatId, "Please enter your starting city:"));
                userState.put(chatId, "route_source");
                break;
            case "b":
                bot.execute(new SendMessage(chatId, "Enter source city for traffic alert:"));
                userState.put(chatId, "alert_source");
                break;
            case "c":
                bot.execute(new SendMessage(chatId, "Enter source city for fuel cost update:"));
                userState.put(chatId, "fuel_source");
                break;
            case "d":
                bot.execute(new SendMessage(chatId, "Conversation ended. Type /start to begin again."));
                userState.remove(chatId);
                break;
            default:
                bot.execute(new SendMessage(chatId, "Invalid choice. Please select a, b, c, or d."));
                showMainMenu(chatId);
        }
    }

    private static void handleRouteSource(long chatId, String source) {
        if (!planner.cities.containsKey(source.toLowerCase())) {
            bot.execute(new SendMessage(chatId, "City not found. Please enter a valid starting city:"));
            return;
        }
        bot.execute(new SendMessage(chatId, "Now enter your destination city:"));
        userState.put(chatId, "route_dest:" + source);
    }

    private static void handleRouteDest(long chatId, String dest) {
        String[] parts = userState.get(chatId).split(":");
        String source = parts[1];

        if (!planner.cities.containsKey(dest.toLowerCase())) {
            bot.execute(new SendMessage(chatId, "City not found. Please enter a valid destination city:"));
            return;
        }

        List<String> shortestPath = planner.findShortestPath(source, dest);

        if (shortestPath.isEmpty()) {
            bot.execute(new SendMessage(chatId, "No routes found between " + source + " and " + dest));
        } else {
            StringBuilder response = new StringBuilder();
            response.append("📍 *Shortest route from ").append(source).append(" to ").append(dest).append("*:\n\n");
            response.append(String.join(" → ", shortestPath)).append("\n\n");

            int distance = planner.calculateTotalDistance(shortestPath);
            double cost = planner.calculateFuelCost(shortestPath);
            String alerts = planner.getRouteAlerts(shortestPath);

            response.append("📏 *Distance*: ").append(distance).append(" km\n");
            response.append("⛽ *Fuel Cost*: ₹").append(String.format("%.2f", cost)).append("\n");
            response.append("🚦 *Traffic Alerts*: ").append(alerts).append("\n");

            bot.execute(new SendMessage(chatId, response.toString()).parseMode(ParseMode.Markdown));
        }

        showMainMenu(chatId);
    }

    private static void handleAlertSource(long chatId, String source) {
        if (!planner.cities.containsKey(source.toLowerCase())) {
            bot.execute(new SendMessage(chatId, "City not found. Please enter a valid source city:"));
            return;
        }
        tempRouteData.put(chatId, new String[]{source.toLowerCase(), null});
        bot.execute(new SendMessage(chatId, "Enter destination city for traffic alert:"));
        userState.put(chatId, "alert_dest");
    }

    private static void handleAlertDest(long chatId, String dest) {
        String[] route = tempRouteData.get(chatId);
        if (!planner.cities.containsKey(dest.toLowerCase())) {
            bot.execute(new SendMessage(chatId, "City not found. Please enter a valid destination city:"));
            return;
        }
        route[1] = dest.toLowerCase();

        tempRouteData.put(chatId, route);
        bot.execute(new SendMessage(chatId, "Enter traffic alert message for this route:"));
        userState.put(chatId, "alert_message");
    }

    private static void handleAlertMessage(long chatId, String message) {
        String[] route = tempRouteData.get(chatId);
        planner.addRouteAlert(route[0], route[1], message);
        bot.execute(new SendMessage(chatId, "✅ Traffic alert added for route " + route[0] + " to " + route[1]));
        tempRouteData.remove(chatId);
        showMainMenu(chatId);
    }

    private static void handleFuelSource(long chatId, String source) {
        if (!planner.cities.containsKey(source.toLowerCase())) {
            bot.execute(new SendMessage(chatId, "City not found. Please enter a valid source city:"));
            return;
        }
        tempRouteData.put(chatId, new String[]{source.toLowerCase(), null});
        bot.execute(new SendMessage(chatId, "Enter destination city for fuel cost update:"));
        userState.put(chatId, "fuel_dest");
    }

    private static void handleFuelDest(long chatId, String dest) {
        String[] route = tempRouteData.get(chatId);
        if (!planner.cities.containsKey(dest.toLowerCase())) {
            bot.execute(new SendMessage(chatId, "City not found. Please enter a valid destination city:"));
            return;
        }
        route[1] = dest.toLowerCase();
        tempRouteData.put(chatId, route);
        bot.execute(new SendMessage(chatId, "Enter fuel price adjustment for this route (e.g., +5.0 or -2.5):"));
        userState.put(chatId, "fuel_price");
    }

    private static void handleFuelPrice(long chatId, String message) {
        try {
            double adjustment = Double.parseDouble(message);
            String[] route = tempRouteData.get(chatId);
            planner.addRouteFuelAdjustment(route[0], route[1], adjustment);
            bot.execute(new SendMessage(chatId, "✅ Fuel price adjusted by ₹" + adjustment + " for route " + route[0] + " to " + route[1]));
            tempRouteData.remove(chatId);
            showMainMenu(chatId);
        } catch (NumberFormatException e) {
            bot.execute(new SendMessage(chatId, "Invalid price adjustment. Please enter a valid number (e.g., +5.0 or -2.5)"));
        }
    }
}