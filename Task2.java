/* Task 2 (5% weight): Compute the Sobel edge orientation map.
 Convert the input image to grayscale by averaging.
 Filter the grayscale image using a box filter of size 5 × 5.
 Compute the standard Sobel edge orientation map from the filtered image.
 Scale the image to the range 0-255.
 */


public class Task2 {

    public double[][] computeSobelOrientation(Image img){
        //runs Task 2
        //returns orientation map scaled to 0-255
        double[][] greyaverage = toGreyAverage(img);
        double[][] boxFilter = boxFilter5x5(greyaverage);
        double[][] orientation = sobelOrientation(boxFilter);
        double[][] scale255 = ScaleOrientationTo255(orientation);

        return scale255;        
    }
    public double[][] toGreyAverage(Image img){
        //for each pixel (r+g+b)/3 reading from Image object colorPixels[][][]
        // if image already grey just return grey pixels
        //keep double - no rounding- no data lost
        double[][][] colorPixels = img.getColorPixels();
        double[][] greyPixels = img.getGreyPixels();

        if(colorPixels== null){
            if(greyPixels == null){
                //makes sure there actually is an image to process
                throw new IllegalArgumentException("Task2: Image has no pixel data");
            }
            return greyPixels;
        }
        if(greyPixels == null){
            double[][] grey = new double[colorPixels[0].length][colorPixels[0][0].length];
            for(int row =0; row < colorPixels[0].length; row++){
                for(int column = 0; column < colorPixels[0][0].length; column++){
                    double red = colorPixels[0][row][column];
                    double green =colorPixels[1][row][column];
                    double blue = colorPixels[2][row][column];
                    grey[row][column] = (red+green+blue)/3;          
                }
            }
            return grey;
        }
        else{
            throw new IllegalArgumentException("Task2: Image has some funky pixel data");
        }
    }
    public double[][] boxFilter5x5(double[][] src){
        //each pixel output mean of 25 pixels in the 5x5 window centered on it
        //reuse Clamp from task 1 so output same size as input
        //box filter weights r equal so = sum()/25
        Task1 task1 = new Task1();
        double[][] filtered = new double[src.length][src[0].length];
        
        for(int row =0; row < src.length; row++){
            for(int column = 0; column < src[0].length; column++){
                
                double sum = 0;
                
                for(int r = -2; r <= 2; r++){
                    for(int c = -2; c <= 2; c++){
                        sum += src[task1.clamp(row + r, src.length - 1)][task1.clamp(column + c, src[0].length - 1)];
                    }
                }
                filtered[row][column]= sum/25.0;
            }
        }
        return filtered;
    }

    public double[][] sobelOrientation(double[][] src){
        // uses task 1 gy gx in sobelMagnitudeEdgeDetection 
        // returns Math.atan2(gy, gx) - an angle in radians between positive and negative pi
        double[][] orientation = new double[src.length][src[0].length];
        Task1 task1 = new Task1();
        for(int row =0; row < src.length; row++){
            for(int column = 0; column < src[0].length; column++){
                //(abc)(def)(ghi)
                double a = src[task1.clamp(row-1, src.length-1)][task1.clamp(column-1, src[0].length-1)];
                double b = src[task1.clamp(row-1, src.length-1)][task1.clamp(column, src[0].length-1)];
                double c = src[task1.clamp(row-1, src.length-1)][task1.clamp(column+1, src[0].length-1)];
                double d = src[task1.clamp(row, src.length-1)][task1.clamp(column-1, src[0].length-1)];
                double e = src[task1.clamp(row, src.length-1)][task1.clamp(column, src[0].length-1)]; // this is the main target aka the center of matrix
                double f = src[task1.clamp(row, src.length-1)][task1.clamp(column+1, src[0].length-1)];
                double g = src[task1.clamp(row+1, src.length-1)][task1.clamp(column-1, src[0].length-1)];
                double h = src[task1.clamp(row+1, src.length-1)][task1.clamp(column, src[0].length-1)];
                double i = src[task1.clamp(row+1, src.length-1)][task1.clamp(column+1, src[0].length-1)];            
                
                double gx = (a + (2*d) + g) - (c + (2*f) + i);    // simplies this matrix (1,0,-1),(2,0,-2),(1,0,-1) look week 3
                double gy = (a + (2*b) + c) - (g + (2*h) + i);    // simplies this matrix (1,2,1),(0,0,0),(-1,-2,-1)
                double magnitude = Math.atan2(gy, gx);
                orientation[row][column] = magnitude; 
            }
        }return  orientation; 
    }

    public double[][] ScaleOrientationTo255(double[][] angles){
        // map angle range onto 0-255
        // output written to sobelDir.pgm - coursework required outputs
        //(angle + pi) / (2*pi) * 255
        double[][] output = new double[angles.length][angles[0].length];
        for(int row =0; row < angles.length; row++){
            for(int column = 0; column < angles[0].length; column++){
                output[row][column]= (angles[row][column]+ Math.PI)/(2*Math.PI)*255;
                //Math.PI is being added to keep in range 0 to 2Pi
                //2*Math.PI is to normalise
                //255 is to scale to intensity
            }
        }
        return output;
    }
    
}
