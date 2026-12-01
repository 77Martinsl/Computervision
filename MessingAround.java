//things i have added
//- boundaries, manhatten calculations, adjusting compactness and k value
//- inverting colours

public class MessingAround {
    public static void main(String[] args) throws Exception {
        ImageReader reader = new ImageReader();
        Image img =reader.readHeader("testImages/BillGates.ppm");

        double[][][] rgb =img.getColorPixels();
        int[][] labels =slic(rgb, 100, 15);
        double[][][] result = visualise(rgb, labels);
        Image out = new Image();
        out.setWidth(img.getWidth());
        out.setHeight(img.getHeight());
        out.setMaxValue(255);
        out.setFileType("P3");
        out.setColorPixels(result);
        new ImageViewer().display(out, "Superpixels");
    }

    public static int[][] slic(double[][][] rgb,int K,double compactness) {
        int height = rgb[0].length;
        int width = rgb[0][0].length;
        int[][] labels = new int[height][width];
        double[][] distances = new double[height][width];
        double S =Math.sqrt(height * width / (double) K);
        int maxCentres =(int)((height / S + 2) * (width / S + 2));
        double[] centreR = new double[maxCentres];
        double[] centreG = new double[maxCentres];
        double[] centreB = new double[maxCentres];
        double[] centreRow = new double[maxCentres];
        double[] centreCol = new double[maxCentres];
        int centres = 0;
        //build grey scale image aka sobel edge detection
        double[][]grey = new double[height][width];//here
        for(int row = (int)(S / 2);row < height;row += S){
            for(int col = (int)(S / 2);col < width;col += S){
                // move to a low gradient - going to use task 1
                grey[row][col] =(rgb[0][row][col]+ rgb[1][row][col]+ rgb[2][row][col])/ 3.0;

                centreR[centres] =rgb[0][row][col];
                centreG[centres] =rgb[1][row][col];
                centreB[centres] =rgb[2][row][col];
                centreRow[centres] =row;
                centreCol[centres] =col;
                centres++;
            }
        }
        Task1 task1 = new Task1();
        double[][] edgeMap = task1.sobelMagnitudeEdgeDetection(grey);
        for(int iteration = 0;iteration < 10;iteration++){
            for(int row = 0;row < height;row++){
                for(int col = 0;col < width;col++){
                    distances[row][col] =Double.MAX_VALUE;
                }
            }
            for(int k = 0;k < centres;k++){
                int startRow =Math.max(0,(int)(centreRow[k] - S));
                int endRow =Math.min(height - 1,(int)(centreRow[k] + S));
                int startCol =Math.max(0,(int)(centreCol[k] - S));
                int endCol =Math.min(width - 1,(int)(centreCol[k] + S));
                for(int row = startRow;row <= endRow;row++){
                    for(int col = startCol;col <= endCol;col++){
                        double dr =rgb[0][row][col]- centreR[k];
                        double dg =rgb[1][row][col]- centreG[k];
                        double db =rgb[2][row][col]- centreB[k];
                        //double dc =Math.sqrt(dr * dr + dg * dg + db * db);
                        double dc = Math.abs(dr)+Math.abs(dg)+Math.abs(db);// manhatten
                        double ds = Math.sqrt((row - centreRow[k]) * (row - centreRow[k])+(col - centreCol[k]) *(col - centreCol[k]));
                        double D = Math.sqrt(dc * dc +Math.pow(compactness / S, 2)* ds * ds);
                        if(D < distances[row][col]){
                            distances[row][col] = D;
                            labels[row][col] = k;
                        }
                    }
                }
            }

            double[] sumR =new double[centres];
            double[] sumG = new double[centres];
            double[] sumB =new double[centres];
            double[] sumRow =new double[centres];
            double[] sumCol =new double[centres];
            int[] count = new int[centres];
            for(int row = 0;row < height;row++){
                for(int col = 0;col < width;col++){
                    int label =labels[row][col];
                    sumR[label] +=rgb[0][row][col];
                    sumG[label] +=rgb[1][row][col];
                    sumB[label] +=rgb[2][row][col];
                    sumRow[label] += row;
                    sumCol[label] += col;
                    count[label]++;
                }
            }

            for(int k = 0;k < centres;k++){
                if(count[k] == 0){
                    continue;
                }
                centreR[k] =sumR[k] / count[k];
                centreG[k] =sumG[k] / count[k];
                centreB[k] =sumB[k] / count[k];
                centreRow[k] =sumRow[k] / count[k];
                centreCol[k] =sumCol[k] / count[k];
            }
        }
        return labels;
    }

    public static double[][][] visualise(double[][][] rgb, int[][] labels){

        int h = rgb[0].length;
        int w = rgb[0][0].length;

        int maxLabel = 0;
        for(int row = 0; row < h; row++){
            for(int col = 0; col < w; col++){
                if(labels[row][col] > maxLabel){
                    maxLabel = labels[row][col];
                }
            }
        }

        double[] rSum = new double[maxLabel + 1];
        double[] gSum = new double[maxLabel + 1];
        double[] bSum = new double[maxLabel + 1];
        int[] count = new int[maxLabel + 1];

        for(int row = 0; row < h; row++){
            for(int col = 0; col < w; col++){

                int label = labels[row][col];

                rSum[label] += rgb[0][row][col];
                gSum[label] += rgb[1][row][col];
                bSum[label] += rgb[2][row][col];

                count[label]++;
            }
        }

        double[][][] out = new double[3][h][w];

        for(int row = 0; row < h; row++){
            for(int col = 0; col < w; col++){

                int label = labels[row][col];

                double red = rSum[label] / count[label];
                double green = gSum[label] / count[label];
                double blue = bSum[label] / count[label];

                // invert colours
                out[0][row][col] = 255 - red;
                out[1][row][col] = 255 - green;
                out[2][row][col] = 255 - blue;

                boolean boundary = false;

                if(col < w - 1 && labels[row][col] != labels[row][col + 1]){
                    boundary = true;
                }

                if(row < h - 1 && labels[row][col] != labels[row + 1][col]){
                    boundary = true;
                }

                if(boundary){
                    out[0][row][col] = 0;
                    out[1][row][col] = 0;
                    out[2][row][col] = 0;
                }
            }
        }

        return out;
    }
    public static double[] averageColourForSuperPixel(double[][][] rgb, int[][] labels, int superPixel){
        double[] colour = new double[3];
        double sumRed = 0;
        double sumGreen = 0;
        double sumBlue = 0;
        int count = 0;
        for(int row = 0; row < labels.length; row++){
            for(int col = 0; col < labels[0].length; col++){
                if(labels[row][col] == superPixel){
                    sumRed += rgb[0][row][col];
                    sumGreen += rgb[1][row][col];
                    sumBlue += rgb[2][row][col];
                    count++;
                }
            }
        }
        if(count > 0){
            colour[0] = sumRed / count;
            colour[1] = sumGreen / count;
            colour[2] = sumBlue / count;
        }

        return colour;
    }
    public static double[] alternateColourForSuperPixel(double[] averageColours){
        double[] inverseColour = new double[3];
        inverseColour[0] = 255 - averageColours[0];
        inverseColour[1] = 255 - averageColours[1];
        inverseColour[2] = 255 - averageColours[2];
        return inverseColour;
    }
}