// Task 3 (10% weight): Create multiple versions of a brush.

//  Given the image of a brush create various versions at S = 5 different sizes, scaled by
// factors S/S, (S − 1)/S, . . . 1/S; you can just use the simplest sampling scheme.
//  For each of the scaled brushes, also create versions rotated around the centre of the image
// by regular increments through 360◦ degrees to generate A = 16 orientations.
//  Note: The brush image is a binary mask with 0 indicating that a pixel is a brush pixel,
// and 255 indicating that the pixel is background, and can be ignored


public class Task3 {
    
    public double[][][][] createBrushSet(Image img, int NumBrushSizes, int NumRotations){
        //main function for task 3
        //indexed at [s][a][row][col]
        // don't hard code s and a in preperation for task 6

        double[][] brush = getBrushMask(img);

        double[][][][] output = new double[NumBrushSizes][NumRotations][][];
        for (int s = 0; s < NumBrushSizes; s++) {
            // factors S/S, (S − 1)/S, . . . 1/S
            double factor = (NumBrushSizes - s) / (double) NumBrushSizes;
            double[][] scaled = scaleBrush(brush, factor);

            for (int a = 0; a < NumRotations; a++) {
                // by regular increments through 360◦ degrees to generate A = 16 orientations
                double angle = a * 2 * Math.PI / NumRotations;
                output[s][a] = rotateBrush(scaled, angle);
            }
        }
        return output;
    }

    public double[][] getBrushMask(Image img){
        //this is to process grey and colour pixels PGM and PPM
        if(img.getGreyPixels() != null){
            return img.getGreyPixels();//pgm use as is 
        }
        if (img.getColorPixels() != null){
            double[][][] colour = img.getColorPixels();// ppm averaging the RGB
            double[][] grey = new double[colour[0].length][colour[0][0].length];
            for (int row = 0; row < grey.length; row++){
                for(int coloumn = 0; coloumn <grey[0].length; coloumn++){
                    grey[row][coloumn] = (colour[0][row][coloumn] + colour[1][row][coloumn] +colour[2][row][coloumn])/3.0;

                }
            }
            return grey;
        }
        throw new  IllegalArgumentException("Task3: brush image has no pixels data you screwed up opp");
    }
    
    public double[][] scaleBrush(double[][] src, double factor){
        //makes a smaller copy of the brush mask
        //look at the down sizing in task 1 but instead of a fixed size it is variable
        // the factor is likely going to be decimal so times
        int newHeight = Math.max(1, (int) Math.round(src.length*factor));// need to at least be one pixel and can't have percentage pixels
        int newWidth = Math.max(1, (int) Math.round(src[0].length*factor));
        double[][] downSized = new double[newHeight][newWidth];
        for(int row =0; row < newHeight; row++){
            for(int column = 0; column < newWidth; column++){
                //when shrinking some pixels r missed. so which pixel of the original made it to the new image DEATH TO THE OTHER PIXELS!!!!!
                int originalRow = Math.min((int) (row/factor), src.length-1);
                int originalCol = Math.min((int) (column/factor), src[0].length-1);
                downSized[row][column]= src[originalRow][originalCol];              
            }
        }
        return downSized;
    }

    public double[][] rotateBrush(double[][] src, double angleRad){
        //rotates around the center mapping using inverse mapping AKA building transformed image from output to input
        // the centre is at (n-1)/2.0 in both directions
        double[][] output = new double[src.length][src[0].length];
        //need to find the origin of the grid and angles
        double centreRow =(src.length-1)/2.0;
        double centreCol = (src[0].length-1)/2.0;
        double cosA = Math.cos(angleRad);
        double sinA = Math.sin(angleRad);
        for(int row =0; row < src.length; row++){
            for(int column = 0; column < src[0].length; column++){

                // and then you move the point to the origin to make it easier to compute
                double originx = column - centreCol;
                double originy = row - centreRow;
                //inverse mapping step- also the rotating maths part look week 4 for maths
                double srcx = (originx * cosA) + (originy * sinA);
                double srcy = ((-originx) * sinA) + (originy * cosA);
                //move back to origin and round to nearest pixel
                int newCol = (int) Math.round(srcx+centreCol);
                int newRow = (int) Math.round(srcy+centreRow);
               if (newRow < 0 || newRow >= src.length || newCol < 0 || newCol >= src[0].length) {
                    output[row][column] = 255;
                } else {
                    output[row][column] = src[newRow][newCol];
                }
            }
        }
        return output;

    }

}
