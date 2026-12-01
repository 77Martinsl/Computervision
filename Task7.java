///Simple Linear Itterative CLustering (super pixel algorithm)
///to determin stroke location 
/// average colour per superpixel
/// invert the average colour


/* Task 7 (20% weight): In addition to generating the above outputs according to the basic
version of the coursework, extend the above stroke-based rendering scheme. There are many
possibilities, some examples are shown below. Note that for full marks a non trivial extension
needs to be provided.
 Consider different strategies for determining the placement of strokes.
 Use a weighted brush that applies semi-transparent strokes.
 Deal with unpainted areas of the canvas. */

public class Task7 {

   public double[][][] customSLIC(Image img, double[][] edgeMagnitude, double[][][][] brushSet, double[][] edgeOrientation){
        if(img.getColorPixels() == null){
            throw new IllegalArgumentException("Task7: need a coloured image to run this one");
        }

        int desiredSuperPixels = 200;
        int iterations = 8;
        double compactness = 15.0;
        double[][] centers = createCentres(img, desiredSuperPixels);
        int PixelCount = img.getHeight()*img.getWidth();
        int spacing = Math.max(1, (int) Math.sqrt(PixelCount/(double) centers.length));

        
        //move centers away from strong gradients
        //keep windows small to prevent centres moving to 1 pixel
        centers = moveCentresLowGradient(centers, edgeMagnitude, 3, img);
        int[][] labels = null;
        //SLIC itteration
        for(int i = 0; i<iterations; iterations++){
            labels = buildSuperPixelMap(img, centers, spacing, compactness);
            centres =updateCentres(img, labels, centers);

        }
        
        double[][][] canvas = new double[3][img.getHeight()][img.getWidth()];
        double[][] layer = new double[img.getHeight()][img.getWidth()];
        
        Task4 task4 = new Task4();
        Task task2 = new Task2();
        int A = brushSet[0].length;
        int S = brushSet.length;
        int[][] sizeMap = task4.buildSizeIndexMap(edgeMagnitude, S);

        for(int supPixel = 0; supPixel < centers.length; supPixel++){
            int centreRow = (int) Math.round(centers[supPixel][0]);
            int centreCol = (int) Math.round(centers[supPixel][1]);
            if(centreRow < 0 || centreRow >= img.getHeight() || centreCol < 0 || centreCol >= img.getWidth()){
                continue;
            }
            int orientation = task4.orientationIndex(edgeOrientation[centreRow][centreCol], A);
            //keep indicies within brush-setbounds
            orientation = clamp(orientation, 0, A-1);
            int brushSize = clamp(sizeMap[centreRow][centreCol];)
            double[][] brush = brushSet[brushSize][orientation];
            double[] colour = averageColourForSuperPixel(img, labels, supPixel);
            colour = alternateColourForSuperPixel(colour);
            drawstroke(canvas, layer, brush, centreRow, centreCol, colour);
        }
        return canvas;
    }



        /* double[][][] output = new double[3][labels.length][labels[0].length];
        for(int supPixel=0; supPixel<centers.length;supPixel++){
            double[] colour = averageColourForSuperPixel(img, labels, supPixel);
            colour = alternateColourForSuperPixel(colour);
            //for each superpixel paint all the colours belonging to that pixel
        
            for(int row = 0; row < labels.length; row++){
                for(int col = 0; col < labels[0].length; col++){
                    if(labels[row][col] == supPixel){
                        output[0][row][col] = colour[0];
                        output[1][row][col] = colour[1];
                        output[2][row][col] = colour[2];

                    }
                    //output[row][col] = labels[row][col] * 255.0 / (centers.length);
                }
            }
        } */
        
        
    ////////////////////////////////////////////////////////////////////////////////
    /// building a SLIC function
    public double[][] createCentres(Image img, int desiredSuperPixels){
            //creates center evenly accross the image 
            //no clustering initals guesses
            double[][] centres = new double[desiredSuperPixels][2];
            int height = img.getHeight();
            int width = img.getWidth();
            //calculate how many super pixels
            int noPixelsPerSuperpixel = Math.max(((height*width)/desiredSuperPixels), 1);
            //SLIC uses spacing not squares-this bit is tourchering me
            int spacing =(int) Math.sqrt(noPixelsPerSuperpixel);
            int centreCount = 0;
            int centreRow = spacing/2;
            while(centreRow < height){
                int centreColumn = spacing/2;
                while(centreColumn < width){
                    if(centreCount>=desiredSuperPixels){
                        break;
                    }
                    centres[centreCount][0] = centreRow;
                    centres[centreCount][1] = centreColumn;
                    centreCount++;
                    centreColumn = centreColumn + spacing;
                }
                centreRow = centreRow + spacing;
            }
            return centres;
        }
    public int[] getNieghbourhood(double[] centre, int windowsize, int width, int height){
            //finds the nightbourhood coordinates that need to be searched
            //returns the 4 corners of these coordinates for future dumb calculations
            Task1 task1 = new Task1();
            int radius = windowsize/2;
            int centreRow = (int) centre[0];
            int centreColumn = (int) centre[1];
            int rowStart = task1.clamp(centreRow-radius, height-1);
            int rowEnd = task1.clamp(centreRow+radius, height-1);
            int columnStart = task1.clamp(centreColumn-radius, height-1);
            int columnEnd = task1.clamp(centreColumn+radius, height-1);
            int[] neighbourhood = new int[4];
            neighbourhood[0]= rowStart;
            neighbourhood[1]=rowEnd;
            neighbourhood[2]=columnStart;
            neighbourhood[3]=columnEnd;
            return neighbourhood;
        }
    public int[] findLowestGradient(int[] neighbourhood, double[][]edgeMagnitudeMap){
            //helper function finds the minimum magnitude
            //returns the coordinates of the lowest gradient
            int bestRow = neighbourhood[0];//toprow
            int bestCol = neighbourhood[2];//
            int[] output = new int[2];
            double lowest = edgeMagnitudeMap[bestRow][bestCol];
            for(int row = neighbourhood[0]; row <= neighbourhood[1]; row++){
                for(int column = neighbourhood[2]; column <= neighbourhood[3]; column++){
                    if(edgeMagnitudeMap[row][column] < lowest){
                        lowest = edgeMagnitudeMap[row][column];
                        bestRow = row;
                        bestCol = column;
                    }
                }
            }  
            output[0] = bestRow;
            output[1] = bestCol;
            return output; 
        }
    public double[][] moveCentresLowGradient(double[][] centres, double[][] edgeMagnitude, int windowSize, Image img){
            //each centre searches winside itself to find the pixel with the lowest gradient
            //moves the cenre pixel to the lowest gradient
            //note for futre me window size make it the spacing thingy but it can just be 5 if you want 
            for(int item =0; item < centres.length; item++){
                int[]neighbourhood = getNieghbourhood(centres[item], windowSize, img.getWidth(), img.getHeight());
                int[] bestPixel = findLowestGradient(neighbourhood, edgeMagnitude);
                centres[item][0]=bestPixel[0];
                centres[item][1]=bestPixel[1];
            }
            return centres;
        }
    public int[][] buildSuperPixelMap(Image img, double[][] centres){
            //for every pixel determin which centre is it closes to 
            //store in labels[row][column]
            int width = img.getWidth();
            int height = img.getHeight();
            int[][]labels = new int[height][width];
            for(int row =0; row < height; row++){
                for(int column = 0; column < width; column++){
                    int bestCentre = 0;
                    double bestDist = Double.MAX_VALUE;
                    for(int cent =0; cent < centres.length; cent++){
                        //compute distance
                        double centreRow = centres[cent][0];
                        double centreCol = centres[cent][1];
                        //pythagoras theroms :) you can never escape mwahahahahahahahahahah
                        double disntance = Math.sqrt(((row-centreRow)*(row-centreRow))+((column-centreCol)*(column-centreCol)));
                        if(disntance < bestDist){
                            bestDist = disntance;
                            bestCentre = cent;                       
                    }
                }
                labels[row][column] = bestCentre;
            }
        }
        return  labels;
    }
    public double[][] updateCentres(Image img, int[][] labels, int desiredSuperPixels){
        //moves each centre to the mean position
        //of the pixels assigned to it
        //basically since i now have a super pixel map that is full of numbers saying 1 super pixel owns this im not trying to fins the centre of this new map again
        //yay
        //labels[row][column] tell me which pixel belongs to superpixel 7
        double[][] centres = new double[desiredSuperPixels][2];
        double[] rowSum = new double[desiredSuperPixels];
        double[] colSum = new double[desiredSuperPixels]; 
        double[] count =  new double[desiredSuperPixels];
        for(int row =0; row < labels.length; row++){
            for(int column = 0; column < labels[0].length; column++){
                //super pixel 7 owns pixel (100, 200)
                int superPixel = labels[row][column];
                rowSum[superPixel] += row;
                colSum[superPixel] += column;
                count[superPixel] += 1; // how many times the number 7 shows in the array
            }
        }
        for(int pixels =0; pixels < desiredSuperPixels; pixels++){
            if(count[pixels] > 0){
                double meanRow = rowSum[pixels]/count[pixels];
                double meanCol = colSum[pixels]/count[pixels];
                centres[pixels][0] = meanRow;
                centres[pixels][1] = meanCol;
            }
        }
        return centres;
    }

    //////////////////////////////////////////////////////////////////////////////
    /// messing around with the paint colour

    public double[] averageColourForSuperPixel(Image img, int[][] labels, int superPixels){
        //helper function that loops through all the pixels and returns the red green and blue
        double[] colour = new double[3];
        Task1 task1 = new Task1();
        int averageRed = 0;
        int averageGreen = 0;
        int averageBlue = 0;
        if(img.getGreyPixels()== null){
            if(img.getColorPixels()==null){
                //makes sure there actually is an image to process
            throw new IllegalArgumentException("Task7: Image has no pixel data");
            }
            double [][][] colourPixels = img.getColorPixels();
            int sumRed = 0;
            int sumGreen = 0;
            int sumBlue = 0;
            int count = 0;
            for(int row =0; row < colourPixels[0].length; row++){
                for(int column = 0; column < colourPixels[0][0].length; column++){
                    //check if the pixel is a superpixel
                    if(labels[row][column] == superPixels){
                        //then find the average colour
                        sumRed += colourPixels[0][row][column];
                        sumGreen += colourPixels[1][row][column];
                        sumBlue += colourPixels[2][row][column];
                        count +=1;
                    }
                }
            }
            if(count>0){
                averageRed = task1.clamp(sumRed/count, 255);
                averageGreen = task1.clamp(sumGreen/count, 255);
                averageBlue = task1.clamp(sumBlue/count, 255);
            }
        }
        colour[0]=averageRed;
        colour[1]=averageGreen;
        colour[2]=averageBlue;
        return colour;
    }

    public double[] alternateColourForSuperPixel(double[] averageColours){
        //finds the colour on the other side of the colour wheel
        double inverseColou[] = new double[3];
        inverseColou[0] = 255- averageColours[0];
        inverseColou[1] = 255- averageColours[1];
        inverseColou[2] = 255- averageColours[2];
        return inverseColou;
    }


    public static void drawstroke(double[][][] canvas, double[][] layer, double[][] brush, int RandomcentreRow, int RandomcentreCol, double[] colour){

        //function that puts the colour on the canvas
        //works out top left corner of the brush on the canvas
        double topcordinate = RandomcentreRow - brush.length/2;
        double leftcordinate = RandomcentreCol - brush[0].length/2;
        //looping over every pixel in brush and paints it onto the canvas
        for(int row =0; row < brush.length; row++){
            for(int column = 0; column < brush[0].length; column++){
                if (brush[row][column] <= 0){// HMMMMMMM THIS WARNING HAS TO BE HERE AGAIN 0 = BACKGROUND LEEVE THE ==
                    int NewRow = (int)topcordinate +row;
                    int NewCol = (int)leftcordinate+column;
                    //need to add check in that it is in the image boundaries
                    if(NewRow <0 || NewRow >= canvas[0].length || NewCol <0|| NewCol>= canvas[0][0].length){
                        continue;
                    }
                    if (brush[row][column]==0){// 0= brush pixel was there
                        canvas[0][NewRow][NewCol]= colour[0];
                        canvas[1][NewRow][NewCol]= colour[1];
                        canvas[2][NewRow][NewCol]= colour[2];
                        layer[NewRow][NewCol]= 255;
                    }
                }
            }
        }
    }
}

