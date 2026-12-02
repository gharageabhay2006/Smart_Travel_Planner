
import java.util.HashMap;
import java.util.Map;
public class City {
    String name;
    Map<City, Integer> neighbors;

    public City(String name) {
        this.name = name;
        this.neighbors = new HashMap<>();
    }

    public void addNeighbor(City neighbor, int distance) {
        neighbors.put(neighbor, distance);
    }
}