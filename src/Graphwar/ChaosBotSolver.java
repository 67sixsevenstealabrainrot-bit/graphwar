package Graphwar;

import java.util.List;
import java.util.Random;

public class ChaosBotSolver {

    private static final Random rng = new Random();

    public static String generateEquation(PeaceBotSolver.Point self, List<PeaceBotSolver.Point> enemies) {
        if (enemies.isEmpty()) {
            return "0";
        }

        // 1. Pick a random living enemy to target
        PeaceBotSolver.Point target = enemies.get(rng.nextInt(enemies.size()));

        double dx = target.x - self.x;
        if (Math.abs(dx) < 1e-4) dx = (dx >= 0) ? 1e-4 : -1e-4;
        double slope = (target.y - self.y) / dx;

        // 2. Choose between a direct sniper line or an obstacle-curving wave
        int style = rng.nextInt(3);

        if (style == 0) {
            // Direct sniper shot (hits if no obstacle blocks the line)
            return String.format("%.4f*x", slope);
        } else if (style == 1) {
            // Sine-wave arc anchored so sin(0) = 0 at self.x and target.x
            double amplitude = (rng.nextDouble() * 4.0) + 1.5; // 1.5 to 5.5 height
            if (rng.nextBoolean()) amplitude = -amplitude;
            double freq = Math.PI / Math.abs(dx);
            return String.format("%.4f*x + %.4f*sin(%.4f*(x - (%.4f)))", slope, amplitude, freq, self.x);
        } else {
            // Double-hump wave to jump over mid-map terrain circles
            double amplitude = (rng.nextDouble() * 3.5) + 1.0;
            if (rng.nextBoolean()) amplitude = -amplitude;
            double freq = (2.0 * Math.PI) / Math.abs(dx);
            return String.format("%.4f*x + %.4f*sin(%.4f*(x - (%.4f)))", slope, amplitude, freq, self.x);
        }
    }
}
