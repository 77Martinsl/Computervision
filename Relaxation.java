import java.io.IOException;

public class Relaxation {

    public static void main(String[] args) {
        try{
            //////////////////////////////////////////////////////////////////////////////
            /// inputs and validating said inputs
            validateArguments(args);
            double density = parseDensity(args[3]);

            System.out.println("loading image");
            ImageReader reader = new ImageReader();
            Image image1 = reader.readHeader(args[0]);
            Image compactBrush = reader.readHeader(args[1]);
            Image elongatedBrush = reader.readHeader(args[2]);

            validateInputImage(image1);
            validateBrush(compactBrush, "Compact brush");
            validateBrush(elongatedBrush, "Elongated brush");
            /////////////////////////////////////////////////////////////////////////////

            //Image brush1 = reader.readHeader("testImages/brushEllipse.pgm");
            //Image image1 = reader.readHeader("testImages/headlight1024.ppm");
            int S= 5;
            int A=16;
            ImageViewer view = new ImageViewer();
            
            //Task1
            System.out.println("Task1 started");
            Task1 task1 = new Task1();
            double[][] task1Output = task1.computeSobelMagnitude(image1);
            view.displayMap(task1Output,"sobelMag.pgm");

            //Task2
            System.out.println("Task2 started");
            Task2 task2 = new Task2();
            double[][] task2Output = task2.computeSobelOrientation(image1);
            view.displayMap(task2Output, "sobelDir.pgm");
            
            //task3
            System.out.println("Task3 started");
            Task3 task3 = new Task3();
            System.out.println(elongatedBrush.getGreyPixels());
            double[][][][] Task3CompactBrushSet = task3.createBrushSet(compactBrush, S, A);
            double[][][][] Task3ElongogatedBrushSet = task3.createBrushSet(elongatedBrush, S, A);
            //displays image by image
            view.displayBrushSetInOneImage(Task3ElongogatedBrushSet, "temp");
            

             //task 4
            System.out.println("Task4 started");
            Task4 task4 = new Task4();
            //converting to radians as completed course work over several weeks so switched without realising opps
            double[][] orientation = new double[image1.getHeight()][image1.getWidth()];
            for (int r = 0; r < image1.getHeight(); r++) {
                for (int c = 0; c < image1.getWidth(); c++) {
                    orientation[r][c] = task2Output[r][c] * 2 * Math.PI / 255 - Math.PI;
                }
            }
            double [][][] layers = new double[S][image1.getHeight()][image1.getWidth()];
            double[][][] task4create = task4.paintImage(image1, task1Output, orientation, Task3ElongogatedBrushSet,density,layers);
            view.displayCanvas(task4create, "result.ppm");

            for (int i = 0; i < S; i++) {
                view.displayMap(layers[i], "intermediate-compact- " + i);        // one window per brush size
            } 

            //TASK 5
            System.out.println("Task5 started");
            Task5 task5 = new Task5();
            double[][] task5Output = task5.computeMultiScaleDoG(image1);
            view.displayMap(task5Output, "DoG.pgm");
            double[][] threshold = task5.thresholdMap(task5Output, 64);
            view.displayMap(threshold, "DoGthresh.pgm");


            //task 6 
            System.out.println("Task6 started");
            Task6 task6 = new Task6();
            //converting to radians as completed course work over several weeks so switched without realising opps
            double[][][] task6create = task6.compressElonPainting(image1, task1Output, orientation, Task3CompactBrushSet, Task3ElongogatedBrushSet,density,threshold);
            view.displayCanvas(task6create, "result-improved.ppm"); 



            //task 7
            /*
            System.out.println("Task7 started");
            Task7 task7 = new Task7();
            double[][][] task7Output = task7.customSLIC(image1, task1Output, Task3ElongogatedBrushSet, orientation);
            view.displayCanvas(task7Output, "result-extended.ppm");
            */


            // Save result
         } catch (IOException e){
            System.out.println("couldnt read image: " + e.getMessage());
        }
        System.out.println("Finished");
    }

    ////////////////////////////////////////////////////////
    /// validation

    private static double parseDensity(String value) {
        final double density;
        try {
            density = Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Density must be a number; received: " + value);
        }
        if (!Double.isFinite(density) || density <= 0) {
            throw new IllegalArgumentException("Density must be finite and greater than 0.");
        }
        return density;
    }

    private static void validateImage(Image image, String label) {
        if (image == null) {
            throw new IllegalArgumentException(label + " could not be loaded.");
        }
        if (image.getWidth() <= 0 || image.getHeight() <= 0) {
            throw new IllegalArgumentException(label + " must have positive width and height.");
        }
        if (image.getMaxValue() <= 0 || image.getMaxValue() > 255) {
            throw new IllegalArgumentException(label + " must have a max value from 1 to 255.");
        }
    }

    private static boolean isPGM(Image image) {
        boolean valid = image.isGrey() && ("P2".equals(image.getFileType()) ||"P5".equals(image.getFileType()));
        return valid;
    }

    private static boolean isPPM(Image image) {
        boolean valid = image.isColor() && ("P3".equals(image.getFileType()) || "P6".equals(image.getFileType()));
        return valid;
    }

    private static void validateInputImage(Image image) {
        validateImage(image, "Output image");
        if (!isPPM(image)) {
            throw new IllegalArgumentException("The output image must be a PPM image (P3 or P6).");
        }
        if (image.getWidth() > 1500 || image.getHeight() > 1500) {
            throw new IllegalArgumentException("The output image must be no larger than 1500 × 1500.");
        }
    }

    private static void validateBrush(Image brush, String label) {
        validateImage(brush, label);
        if (!isPGM(brush)) {
            throw new IllegalArgumentException(label + " must be a PGM image (P2 or P5).");
        }
        if (brush.getWidth() > 500 || brush.getHeight() > 500) {
            throw new IllegalArgumentException(label + " must be no larger than 500 × 500.");
        }
        if (brush.getWidth() != brush.getHeight()) {
            throw new IllegalArgumentException(label + " must be square.");
        }

        double[][] pixels = brush.getGreyPixels();
        boolean hasBrushPixel = false;
        for (double[] row : pixels) {
            for (double pixel : row) {
                if (pixel == 0) {
                    hasBrushPixel = true;
                } else if (pixel != brush.getMaxValue()) {
                    throw new IllegalArgumentException(
                            label + " must contain only black brush pixels (0) "
                            + "and white background pixels ("
                            + brush.getMaxValue() + ").");
                }
            }
        }

        if (!hasBrushPixel) {
            throw new IllegalArgumentException(label + " contains no black brush pixels.");
        }
    }

    private static void validateArguments(String[] args) {
        if (args.length != 4) {
            throw new IllegalArgumentException("Usage: java Relaxation <input.ppm> <compact-brush.pgm> "+ "<elongated-brush.pgm> <density>");
        }
    }


}