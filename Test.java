// 2012 - TPAMI - Slic superpixels compared to state-of-the-art superpixel methods

import java.util.Arrays;
import java.util.List;

public class Test {
    // Each pixel has Lab color values and image coordinates.
    record Pixel(double l, double a, double b, int x, int y) {}

    record Center(double l, double a, double b, double x, double y) {}

    int width = imageWidth;
    int height = imageHeight;
    int desiredSuperpixels = 400;
    int iterations = 10;
    double compactness = 10.0; // Larger values favor more compact regions.

    int pixelCount = width * height;
    double step = Math.sqrt((double) pixelCount / desiredSuperpixels);

    // labPixels[y][x] contains the pixel's L*, a*, b* values.
    int[][] labels = new int[height][width];
    double[][] distances = new double[height][width];

    List<Center> centers = initializeGridCenters(labPixels, width, height, step);

    // SLIC only compares pixels with nearby centers, within roughly 2*step.
    for (int iteration = 0; iteration < iterations; iteration++) {
        for (int y = 0; y < height; y++) {
            Arrays.fill(distances[y], Double.POSITIVE_INFINITY);
        }

        for (int k = 0; k < centers.size(); k++) {
            Center c = centers.get(k);

            int minX = Math.max(0, (int) (c.x() - 2 * step));
            int maxX = Math.min(width - 1, (int) (c.x() + 2 * step));
            int minY = Math.max(0, (int) (c.y() - 2 * step));
            int maxY = Math.min(height - 1, (int) (c.y() + 2 * step));

            for (int y = minY; y <= maxY; y++) {
                for (int x = minX; x <= maxX; x++) {
                    Pixel p = labPixels[y][x];

                    double colorDistance2 =
                            square(p.l() - c.l())
                        + square(p.a() - c.a())
                        + square(p.b() - c.b());

                    double spatialDistance2 =
                            square(x - c.x()) + square(y - c.y());

                    // Equivalent squared form of the SLIC combined distance.
                    double distance2 = colorDistance2
                            + square(compactness / step) * spatialDistance2;

                    if (distance2 < distances[y][x]) {
                        distances[y][x] = distance2;
                        labels[y][x] = k;
                    }
                }
            }
        }

        // Recompute each center as the mean of its assigned pixels.
        centers = recomputeCenters(labPixels, labels, centers.size(), width, height);
    }

    // Helpers: square(v) = v*v.
    // initializeGridCenters places centers on a regular grid.
    // recomputeCenters averages L*, a*, b*, x, and y per label.


}
