package Graphwar;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PeaceBotSolver {

    public static class Point {
        public final double x, y;
        public Point(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    public static String generateEquation(Point self, List<Point> allies, List<Point> enemies) {
        // 1. Pacifist mode: deliberately misfire while teammates are still alive
        if (allies.size() > 1) {
            return "100*x";
        }

        // 2. Last-stand mode: build sorted waypoints from self through all enemies
        List<Point> waypoints = new ArrayList<>();
        waypoints.add(self);

        List<Point> sortedEnemies = new ArrayList<>(enemies);
        // Sort left-to-right if shooting right, or right-to-left if shooting left
        boolean shootingRight = sortedEnemies.stream().mapToDouble(p -> p.x).average().orElse(0) >= self.x;
        sortedEnemies.sort(shootingRight
                ? Comparator.comparingDouble(p -> p.x)
                : Comparator.comparingDouble((Point p) -> p.x).reversed());

        waypoints.addAll(sortedEnemies);

        if (waypoints.size() < 2) {
            return "0";
        }

        // 3. Calculate slopes between consecutive waypoints
        int segments = waypoints.size() - 1;
        double[] slopes = new double[segments];
        for (int i = 0; i < segments; i++) {
            Point p1 = waypoints.get(i);
            Point p2 = waypoints.get(i + 1);
            double dx = p2.x - p1.x;
            if (Math.abs(dx) < 1e-4) dx = (dx >= 0) ? 1e-4 : -1e-4; // prevent division by zero
            slopes[i] = (p2.y - p1.y) / dx;
        }

        // 4. Construct the piecewise abs() string for Graphwar's parser
        StringBuilder eq = new StringBuilder();
        eq.append(String.format("%.4f*x", slopes[0]));

        for (int i = 1; i < segments; i++) {
            double halfDelta = (slopes[i] - slopes[i - 1]) / 2.0;
            double hingeX = waypoints.get(i).x;
            eq.append(String.format(" + (%.4f)*abs(x - (%.4f))", halfDelta, hingeX));
        }

        return eq.toString();
    }
}
