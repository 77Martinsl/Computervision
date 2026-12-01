import java.awt.image.BufferedImage;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;


public class ImageViewer {

    ////DISPLAY METHODS///////////////////////////////////////////////////////////////////////////

    public void display(Image img, String title) {
        // Shows a loaded Image (P2/P5 grey or P3/P6 colour)
        //not needed for coursework just wanted to be able to display the image initially
        int width = img.getWidth();
        int height = img.getHeight();
        int max = img.getMaxValue();
        BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        if (img.getGreyPixels() != null) {
            drawGrey(img.getGreyPixels(), out, max);
        } else if (img.getColorPixels() != null) {
            drawColor(img.getColorPixels(), out, max);
        } else {
            System.out.println("where on earth is the pixel data?????!!!!!!");
            return;
        }
        show(out, title);
    }

    public void displayMap(double[][] map, String title) {
        // shows athe Sobel result by scaling its own max to 255,
        // so you don't need to wrap it in an Image first
        double max = 0;
        for (int row=0; row<map.length;row++){
            for(int column = 0; column < map[0].length; column++){
                double currentPixel = map[row][column];
                if(currentPixel>max){
                    max=currentPixel;
                }
            }
        }
        if (max == 0) max = 1;   // flat map: avoid divide by zero
        int height = map.length;
        int width = map[0].length;
        BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                int value = scale(map[row][column], max);
                out.setRGB(column, row, (value << 16) | (value << 8) | value);
            }
        }
        show(out, title);
    }

    public void displayCanvas(double[][][] canvas, String title) {
        // Shows a painted canvas [channel][row][col] with values already in 0-255
        BufferedImage out = new BufferedImage(canvas[0][0].length, canvas[0].length, BufferedImage.TYPE_INT_RGB);
        for(int row = 0; row < canvas[0].length; row++) {
            for(int column = 0; column < canvas[0][0].length; column++) {
                int red   = scale(canvas[0][row][column], 255);
                int green = scale(canvas[1][row][column], 255);
                int blue  = scale(canvas[2][row][column], 255);
                out.setRGB(column, row, (red << 16) | (green << 8) | blue);
            }
        }
        show(out, title);
    }

    public void displayBrushSet(double[][][][] brushes) {
        for (int s = 0; s < brushes.length; s++) {
            for (int a = 0; a < brushes[s].length; a++) {
                String fileName = "brush-" + s + "-" + a;
                displayMap(brushes[s][a], fileName);
            }
        }
    }

    public void displayBrushSetInOneImage(double[][][][] brushes, String title) {
        //task 3 displays the brushed on one image
        //this method is null and viod but was easier for me to view
        //DELETE BEFORE SUBMITTING PLEASE
        int maxH = 0;
        int maxW = 0;
        for (int s = 0; s < brushes.length; s++) {
            for (int a = 0; a < brushes[0].length; a++) {
                maxH = Math.max(maxH, brushes[s][a].length);
                maxW = Math.max(maxW, brushes[s][a][0].length);
            }
        }
        double[][] canvas = new double[brushes.length * maxH][brushes[0].length * maxW];
        for (int row = 0; row < canvas.length; row++) {
            for (int c = 0; c < canvas[0].length; c++) {
                canvas[row][c] = 255;
            }
        }
        for (int s = 0; s < brushes.length; s++) {
            for (int a = 0; a < brushes[0].length; a++) {
                double[][] brush = brushes[s][a];
                int offsetRow = s * maxH;
                int offsetCol = a * maxW;
                for (int row1 = 0; row1 < brush.length; row1++) {
                    for (int c = 0; c < brush[0].length; c++) {
                        canvas[offsetRow + row1][offsetCol + c] = brush[row1][c];
                    }
                }
            }
        }
        displayMap(canvas, title);
    }


    ////DRAWRING METHOS///////////////////////////////////////////////////////////////////////////

    private void drawGrey(double[][] pixels, BufferedImage out, int max) {
        // greyPixels is [row][col]
        //another one that was made when testing image class
        for (int row = 0; row < pixels.length; row++) {
            for (int column = 0; column < pixels[0].length; column++) {
                int value = scale(pixels[row][column], max);
                out.setRGB(column, row, (value << 16) | (value << 8) | value);
            }
        }
    }
    
    private void drawColor(double[][][] pixels, BufferedImage out, int max) {
        // colorPixels is [channel][row][col], 0 =r, 1 =g, 2 =b
        //another made when testing the image class
        for (int row = 0; row < pixels[0].length; row++) {
            for (int c = 0; c < pixels[0][0].length; c++) {
                int red   = scale(pixels[0][row][c], max);
                int green = scale(pixels[1][row][c], max);
                int blue  = scale(pixels[2][row][c], max);
                out.setRGB(c, row, (red << 16) | (green << 8) | blue);
            }
        }
    }

    
    //////HELPER METHODS///////////////////////////////////////////////////////////////////////////

    private int scale(double value, double max) {
        // Maps 0..max onto 0..255 and keeps it in range
        int v = (int) Math.round(value * 255.0 / max);
        if (v < 0) return 0;
        if (v > 255) return 255;
        return v;
    }

    private void show(BufferedImage out, String title) {
        //makes the output file if it's not there
        
        File outputDir = new File("output");
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }
        String baseName = title.replaceAll("[^a-zA-Z0-9._-]", "_");

        try{
            //saves imagefiles
            ImageIO.write(out, "png", new File(outputDir, baseName + ".png"));
        writePGM(out, new File(outputDir, baseName + ".pgm"));
        writePPM(out, new File(outputDir, baseName + ".ppm"));
        } catch (IOException e){
            e.printStackTrace();
        }
        //displays the image
        /*
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.add(new JLabel(new ImageIcon(out)));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        */
    }

    private void writePGM(BufferedImage image, File file) throws IOException {
        int width = image.getWidth();
        int height = image.getHeight();

        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(file)))) {
            out.writeBytes("P5\n" + width + " " + height + "\n255\n");

            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int rgb = image.getRGB(x, y);
                    int red = (rgb >> 16) & 0xFF;
                    int green = (rgb >> 8) & 0xFF;
                    int blue = rgb & 0xFF;
                    int grey = (int) Math.round(
                            0.299 * red + 0.587 * green + 0.114 * blue);
                    out.writeByte(grey);
                }
            }
        }
    }
    private void writePPM(BufferedImage image, File file) throws IOException {
        int width = image.getWidth();
        int height = image.getHeight();

        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(file)))) {
            out.writeBytes("P6\n" + width + " " + height + "\n255\n");

            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int rgb = image.getRGB(x, y);
                    out.writeByte((rgb >> 16) & 0xFF); // red
                    out.writeByte((rgb >> 8) & 0xFF);  // green
                    out.writeByte(rgb & 0xFF);         // blue
                }
            }
        }
    }


        

}