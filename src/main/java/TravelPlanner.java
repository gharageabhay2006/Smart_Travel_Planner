import java.util.*;
public class TravelPlanner {
    // Data structures to store cities and route information
     Map<String, City> cities;
    private Map<String, Double> fuelPrices;
    private Map<String, String> routeAlerts;
    private Map<String, Double> routeFuelAdjustments;

    public TravelPlanner() {
        cities = new HashMap<>();
        fuelPrices = new HashMap<>();
        routeAlerts = new HashMap<>();
        routeFuelAdjustments = new HashMap<>();
        initializeSampleData();
    }

    private void initializeSampleData() {
        // 30 major Indian cities
        String[] cityNames = {
                "Mumbai", "Delhi", "Bangalore", "Hyderabad", "Chennai",
                "Kolkata", "Ahmedabad", "Pune", "Jaipur", "Lucknow",
                "Surat", "Kanpur", "Nagpur", "Visakhapatnam", "Indore",
                "Thane", "Bhopal", "Patna", "Vadodara", "Ghaziabad",
                "Ludhiana", "Agra", "Nashik", "Faridabad", "Meerut",
                "Rajkot", "Varanasi", "Srinagar", "Aurangabad", "Dhanbad"
        };

        // Add all cities to the map
        for (String name : cityNames) {
            addCity(name);
        }

        // Add routes with distances (in km)
        addRoute("Mumbai", "Delhi", 1400);
        addRoute("Mumbai", "Bangalore", 1000);
        addRoute("Mumbai", "Hyderabad", 700);
        addRoute("Mumbai", "Pune", 150);
        addRoute("Mumbai", "Surat", 280);
        addRoute("Mumbai", "Nashik", 170);
        addRoute("Mumbai", "Aurangabad", 350);
        addRoute("Delhi", "Bangalore", 1700);
        addRoute("Delhi", "Jaipur", 280);
        addRoute("Delhi", "Lucknow", 550);
        addRoute("Delhi", "Kanpur", 450);
        addRoute("Delhi", "Agra", 200);
        addRoute("Delhi", "Ghaziabad", 30);
        addRoute("Delhi", "Faridabad", 25);
        addRoute("Delhi", "Meerut", 70);
        addRoute("Delhi", "Ludhiana", 300);
        addRoute("Delhi", "Srinagar", 800);
        addRoute("Bangalore", "Hyderabad", 500);
        addRoute("Bangalore", "Chennai", 350);
        addRoute("Hyderabad", "Chennai", 600);
        addRoute("Hyderabad", "Visakhapatnam", 600);
        addRoute("Hyderabad", "Nagpur", 450);
        addRoute("Chennai", "Kolkata", 1300);
        addRoute("Kolkata", "Patna", 500);
        addRoute("Kolkata", "Dhanbad", 250);
        addRoute("Ahmedabad", "Mumbai", 530);
        addRoute("Ahmedabad", "Rajkot", 200);
        addRoute("Ahmedabad", "Vadodara", 100);
        addRoute("Pune", "Hyderabad", 550);
        addRoute("Pune", "Indore", 600);
        addRoute("Jaipur", "Bhopal", 500);
        addRoute("Lucknow", "Varanasi", 300);
        addRoute("Surat", "Vadodara", 150);
        addRoute("Nagpur", "Bhopal", 350);
        addRoute("Indore", "Bhopal", 200);

        // Fuel prices (in ₹ per liter)
        fuelPrices.put("mumbai", 106.3);
        fuelPrices.put("delhi", 102.5);
        fuelPrices.put("bangalore", 104.7);
        fuelPrices.put("hyderabad", 103.2);
        fuelPrices.put("chennai", 102.9);
        fuelPrices.put("kolkata", 104.1);
        fuelPrices.put("ahmedabad", 100.8);
        fuelPrices.put("pune", 105.6);
        fuelPrices.put("jaipur", 101.3);
        fuelPrices.put("lucknow", 100.5);
        fuelPrices.put("surat", 101.0);
        fuelPrices.put("kanpur", 99.8);
        fuelPrices.put("nagpur", 100.2);
        fuelPrices.put("visakhapatnam", 103.5);
        fuelPrices.put("indore", 100.7);
        fuelPrices.put("thane", 106.0);
        fuelPrices.put("bhopal", 101.5);
        fuelPrices.put("patna", 102.8);
        fuelPrices.put("vadodara", 101.1);
        fuelPrices.put("ghaziabad", 102.3);
        fuelPrices.put("ludhiana", 100.9);
        fuelPrices.put("agra", 101.0);
        fuelPrices.put("nashik", 105.2);
        fuelPrices.put("faridabad", 102.4);
        fuelPrices.put("meerut", 102.1);
        fuelPrices.put("rajkot", 100.5);
        fuelPrices.put("varanasi", 101.8);
        fuelPrices.put("srinagar", 105.0);
        fuelPrices.put("aurangabad", 104.5);
        fuelPrices.put("dhanbad", 103.0);
    }

    public void addCity(String name) {
        cities.put(name.toLowerCase(), new City(name));
    }

    public void addRoute(String city1, String city2, int distance) {
        City c1 = cities.get(city1.toLowerCase());
        City c2 = cities.get(city2.toLowerCase());
        if (c1 != null && c2 != null) {
            c1.addNeighbor(c2, distance);
            c2.addNeighbor(c1, distance); // Bidirectional connection
        }
    }

    // Dijkstra's algorithm implementation
    public List<String> findShortestPath(String start, String end) {
        // Input validation
        start = start.toLowerCase();
        end = end.toLowerCase();
        if (!cities.containsKey(start) || !cities.containsKey(end)) {
            return Collections.emptyList();
        }

        // Initialization
        Map<String, Integer> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        PriorityQueue<CityDistance> queue = new PriorityQueue<>();

        // Set all distances to infinity except start (0)
        for (String city : cities.keySet()) {
            distances.put(city, Integer.MAX_VALUE);
        }
        distances.put(start, 0);
        queue.add(new CityDistance(start, 0));

        // Main algorithm loop
        while (!queue.isEmpty()) {
            CityDistance current = queue.poll();
            String currentName = current.cityName;

            // Early exit if we reach the destination
            if (currentName.equals(end)) {
                break;
            }

            // Skip if we already found a better path
            if (current.distance > distances.get(currentName)) {
                continue;
            }

            // Explore all neighbors
            City city = cities.get(currentName);
            for (Map.Entry<City, Integer> neighbor : city.neighbors.entrySet()) {
                String neighborName = neighbor.getKey().name.toLowerCase();
                int newDist = distances.get(currentName) + neighbor.getValue();

                // If found shorter path to neighbor
                if (newDist < distances.get(neighborName)) {
                    distances.put(neighborName, newDist);
                    previous.put(neighborName, currentName);
                    queue.add(new CityDistance(neighborName, newDist));
                }
            }
        }

        // Reconstruct and return the path
        return buildPath(previous, end);
    }

    // Helper class for priority queue
    private static class CityDistance implements Comparable<CityDistance> {
        String cityName;
        int distance;

        public CityDistance(String cityName, int distance) {
            this.cityName = cityName;
            this.distance = distance;
        }

        @Override
        public int compareTo(CityDistance other) {
            return Integer.compare(this.distance, other.distance);
        }
    }

    // Helper method to reconstruct path
    private List<String> buildPath(Map<String, String> previous, String end) {
        LinkedList<String> path = new LinkedList<>();
        for (String at = end; at != null; at = previous.get(at)) {
            path.addFirst(cities.get(at).name); // Add to beginning to reverse
        }
        return path.isEmpty() ? Collections.emptyList() : path;
    }

    public double calculateFuelCost(List<String> path) {
        if (path.size() < 2) return 0.0;
        double totalCost = 0.0;
        double mileage = 15.0; // km per liter

        for (int i = 0; i < path.size() - 1; i++) {
            String city1 = path.get(i).toLowerCase();
            String city2 = path.get(i+1).toLowerCase();
            int distance = getDistance(city1, city2);
            if (distance <= 0) continue;

            String routeKey = city1 + "-" + city2;
            double fuelPrice = fuelPrices.getOrDefault(city1, 100.0);

            // Apply route-specific fuel adjustment if exists
            if (routeFuelAdjustments.containsKey(routeKey)) {
                fuelPrice += routeFuelAdjustments.get(routeKey);
            }

            totalCost += (distance / mileage) * fuelPrice;
        }
        return totalCost;
    }

    public int getDistance(String city1, String city2) {
        city1 = city1.toLowerCase();
        city2 = city2.toLowerCase();
        if (city1.equals(city2)) return 0;

        City c1 = cities.get(city1);
        City c2 = cities.get(city2);
        if (c1 == null || c2 == null) return -1;

        Integer distance = c1.neighbors.get(c2);
        return distance != null ? distance : -1;
    }

    public int calculateTotalDistance(List<String> path) {
        if (path.size() < 2) return 0;
        int total = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            int distance = getDistance(path.get(i), path.get(i+1));
            if (distance > 0) {
                total += distance;
            }
        }
        return total;
    }

    public void addRouteAlert(String city1, String city2, String alert) {
        String routeKey = city1.toLowerCase() + "-" + city2.toLowerCase();
        routeAlerts.put(routeKey, alert);
    }

    public String getRouteAlerts(List<String> path) {
        StringBuilder alerts = new StringBuilder();
        for (int i = 0; i < path.size() - 1; i++) {
            String city1 = path.get(i).toLowerCase();
            String city2 = path.get(i+1).toLowerCase();
            String routeKey = city1 + "-" + city2;
            if (routeAlerts.containsKey(routeKey)) {
                alerts.append("🚨 ").append(routeAlerts.get(routeKey)).append("\n");
            }
        }
        return alerts.length() > 0 ? alerts.toString() : "No traffic alerts for this route";
    }

    public void addRouteFuelAdjustment(String city1, String city2, double adjustment) {
        String routeKey = city1.toLowerCase() + "-" + city2.toLowerCase();
        routeFuelAdjustments.put(routeKey, adjustment);
    }
}

