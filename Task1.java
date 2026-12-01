/* Task 1 (15% weight): Compute the unsigned Sobel edge magnitude map using a pyramid.
//////////////////////////////////////////////////////////////////////////////////////////////////////
 The width and height at each level decreases in size by a factor of two. Use simple
averaging of the four values to downsample.

 For each colour channel of the input image create a pyramid such that the smallest di-
mension of the top image is at least 20 pixels width or height.

 Compute the unsigned Sobel edge map at each level of the pyramid.

 Combine edge maps across channels using the maximum operation.

 Combine the edge maps across levels of the pyramid using the summation operation.
You will need to upsample the edge maps so that the final edge map is the full resolution
– use bilinear interpolation. */
////////////////////////////////////////////////////////////////////////////////////////////////////////

public class Task1{
    public int width;
    public int height;
    public double[][][] colorPixels;

    public double[][] computeSobelMagnitude(Image img){  
        //runs the task1 
        //returns a full resolution edge map (needed for task4)
        int h = img.getHeight();
        int w = img.getWidth();
        int numberLevels = numLevels(w, h);
        System.out.println("Task1 start: image " + w + "x" + h);

        if(img.getColorPixels() == null){
            if(img.getGreyPixels() == null){
                //makes sure there actually is a bloody image to process
                throw new IllegalArgumentException("Image has no pixel data");
            }
            //grey scale image happening here
            double[][] total = computeSobelGrey(img.getGreyPixels(), h, w, numberLevels);
            System.out.println("completed sobel magnitude edge detection loop");
            return total;
        }

        if(img.getGreyPixels() == null) {
            // colour image here
            double[][][] splittingRGB = splitRGB(img);
            System.out.println("Task1: numberLevels " + numberLevels);

            double[][] red = splittingRGB[0];
            double[][] green =splittingRGB[1];
            double[][] blue = splittingRGB[2];
            System.out.println("Task1: red " + red);
            System.out.println("Task1: green " + green);
            System.out.println("Task1: blue " + blue);

            double[][][] redPyramid = buildPyraimd(red, numberLevels);
            double[][][] greenPyramid = buildPyraimd(green, numberLevels);
            double[][][] bluePyramid = buildPyraimd(blue, numberLevels);
            System.out.println("Task1: redPyramid " + redPyramid);
            System.out.println("Task1: greenPyramid " + greenPyramid);
            System.out.println("Task1: bluePyramid " + bluePyramid);

            double[][] total = new double[h][w];

            for(int level =0; level < numberLevels; level++){
                double[][] sobelRed = sobelMagnitudeEdgeDetection(redPyramid[level]);
                double[][] sobelGreen = sobelMagnitudeEdgeDetection(greenPyramid[level]);
                double[][] sobelBlue = sobelMagnitudeEdgeDetection(bluePyramid[level]);  
            
                double[][] maxChannel = maxAcrossChannels(sobelRed, sobelGreen, sobelBlue);
                double[][] originalsize = upsampleBilinear(maxChannel, h, w);
                addInPlace(total, originalsize);
                
            }
            System.out.println("completed sobel magnitude edge detection loop");
            return total;
            }
        else{
             throw new IllegalArgumentException("something has gone very wrong with loading image");
        }
        
    }

    public double[][][] splitRGB(Image img){
        //splits colourPixels found in the Image class into seperate RGB 2d arrays
        return  img.getColorPixels();
    }

    public int numLevels(int width, int height){
        // works out how many levels to build so top is smallest dimmension but at least still 20
        int smallest = Math.min(width, height);
        int levels = 0;
        while (smallest >= 20) {
            smallest/=2;
            levels++;
        }return Math.max(levels, 1);
    }

    public double[][] downSizing(double[][] src){
        //halves width and height with each output pixel the average of 2x2 block
        //with odd sizes drops the last column - yes it does look at week 3
        int newHeight = src.length/2;
        int newWidth = src[0].length/2;
        double[][] downSized = new double[newHeight][newWidth];
        double a = 0.0;
        double b = 0.0;
        double c = 0.0;
        double d = 0.0;
        for(int row =0; row < newHeight; row++){
            for(int column = 0; column < newWidth; column++){
                a = src[2*row][2*column];
                b = src[2*row][2*column+1];
                c = src[2*row+1][2*column];
                d = src[2*row+1][2*column+1];
                double mean = (a+b+c+d)/4.0;
                downSized[row][column]= mean;                
            }
        }
        return downSized;
    }

    public double[][][] buildPyraimd(double[][] channel, int levels){
        // calls numLevels
        // returns list of levels with O as the original
        //int Numberlevels = numLevels(width, height);
        double[][][] pyramid = new double[levels][][];
        pyramid[0] = channel;                       // level 0 is the original
        for(int lev = 1; lev < levels; lev++){
            pyramid[lev] = downSizing(pyramid[lev - 1]);
        }
        return pyramid;
    }

    public double[][] sobelMagnitudeEdgeDetection(double[][] src){
        // calculates the unsigned magnitude sqrt((gx*gx)+ (gy*gy))
        // has boarder handeling (clamps coordinates)
        //same size as input
        double[][] magnitudeCalculation = new double[src.length][src[0].length];
    
        for(int row =0; row < src.length; row++){
            for(int column = 0; column < src[0].length; column++){
                double a = src[clamp(row-1, src.length-1)][clamp(column-1, src[0].length-1)];
                double b = src[clamp(row-1, src.length-1)][clamp(column, src[0].length-1)];
                double c = src[clamp(row-1, src.length-1)][clamp(column+1, src[0].length-1)];
                double d = src[clamp(row, src.length-1)][clamp(column-1, src[0].length-1)];
                double e = src[clamp(row, src.length-1)][clamp(column, src[0].length-1)]; // this is the main target aka the center of matrix
                double f = src[clamp(row, src.length-1)][clamp(column+1, src[0].length-1)];
                double g = src[clamp(row+1, src.length-1)][clamp(column-1, src[0].length-1)];
                double h = src[clamp(row+1, src.length-1)][clamp(column, src[0].length-1)];
                double i = src[clamp(row+1, src.length-1)][clamp(column+1, src[0].length-1)];            

                double gx = (a + (2*d) + g) - (c + (2*f) + i);    // simplies this matrix (1,0,-1),(2,0,-2),(1,0,-1)
                double gy = (a + (2*b) + c) - (g + (2*h) + i);    // simplies this matrix (1,2,1),(0,0,0),(-1,-2,-1)
                double magnitude = Math.sqrt((gx*gx)+(gy*gy));
                magnitudeCalculation[row][column] = magnitude;
            }
        }
        return magnitudeCalculation;   
    }
    public int clamp(int value, int max){
        //helper function to clamp the values to the max and min to not screw up other calculations
        if(value < 0){
            value = 0;
        }
        if(value > max){
            value = max;
        }
        return value;
        }

    public double[][] computeSobelGrey(double[][] grey, int h, int w, int numberLevels){
    // one channel, so no max step: sobel -> upsample -> sum
        double[][][] greyPyramid = buildPyraimd(grey, numberLevels);
        double[][] total = new double[h][w];
        for(int level = 0; level < numberLevels; level++){
            double[][] sobelGrey = sobelMagnitudeEdgeDetection(greyPyramid[level]);
            double[][] originalsize = upsampleBilinear(sobelGrey, h, w);
            addInPlace(total, originalsize);
        }
        return total;
    }

    public double[][] maxAcrossChannels(double[][] r, double[][] g, double[][] b){
        //per pixel maximum of 3 edge maps at 1 level
        double[][] MaxChannelValue = new double[r.length][r[0].length];
        for(int row =0; row < r.length; row++){
            for(int column = 0; column < r[0].length; column++){
                double maxValue = Math.max(r[row][column], Math.max(g[row][column], b[row][column]));
                MaxChannelValue[row][column] = maxValue;                    
            }
        }
        return MaxChannelValue;
    }
////////////////////////////////////////////////////////////////////////////
    public double[][] upsampleBilinear(double[][] src, int newH, int newW){
        // It resizes a small map up to full resolution. 
        // This is the trickiest function, so test it on its own. 
        // Map each output pixel back to a fractional source coordinate, then blend the four neighbours.
        double[][] largerImage = new double[newH][newW]; //setting up larger image
        double heightRatio = (newH > 1) ? (src.length - 1) / (double)(newH - 1) : 0;
        double lengthRatio = (newW > 1) ? (src[0].length - 1) / (double)(newW - 1) : 0;

        //loops through larger image
        for(int row =0; row < largerImage.length; row++){
            for(int column = 0; column < largerImage[row].length; column++){
                
                double sourceRow = row * heightRatio;
                double sourceColumn = column * lengthRatio;

                double row0 = Math.floor(sourceRow);
                int introw0 = (int) row0;
                double row1 = Math.min(introw0 + 1, src.length - 1);
                int introw1 = (int) row1;
                double col0 = Math.floor(sourceColumn);
                int intcol0 = (int) col0;
                double col1 = Math.min(intcol0 + 1, src[0].length - 1);
                int intcol1 = (int) col1;

                double ratioRow = sourceRow - row0;
                double ratioCol = sourceColumn - col0;

                double a = src[introw0][intcol0];
                double b = src[introw0][intcol1];
                double c = src[introw1][intcol0];
                double d = src[introw1][intcol1];
                //if you are at row 40 on the big image it correlates to row 19.8 on smaller image
                
                //blending 
                double blendtopRow = (a+(b-a)*ratioCol);
                double blendbottomRow = (c+(d-c)*ratioCol);
                largerImage[row][column]= blendtopRow + (blendbottomRow-blendtopRow)*ratioRow;
            }
        }
        return largerImage;
    
    }

    public void addInPlace(double[][] total, double[][] level){
        //adds 1 into the running map total
        for(int row =0; row < total.length; row++){
            for(int column = 0; column < total[row].length; column++){
                total[row][column] += level[row][column];
            }
        }
    }
    public double[][] rescaleTo255(double[][] map){
        //rescales to the maximum become 255 for writting sobelMag.pgm 
        //DO NOT FEED TO TASK 4
        //need to find the maximum value in the double
        double max = map[0][0];
        for (double[] row : map) {
            for (double value : row) {
                if (value > max) {
                    max = value;
                }
            }
        }
        //then ratio it down
        double[][] scaled = new double[map.length][map[0].length];
        if(max == 0){
            return scaled;
        }
        for (int row = 0; row < map.length; row++) {
            for (int column = 0; column < map[row].length; column++) {
                scaled[row][column] = map[row][column] * 255 / max;
            }
        }
        return scaled;
        

    }
}