public class Image{
    private String fileType;
    private int width;
    private int height;
    private int maxValue;
    private double[][] greyPixels;      //PGM [row][col]
    private double[][][] colorPixels;    //PPM [0=R, 1=G, 2=B][row][col]
    
    //constructors
    public Image(){
    }

    //getters 
    public String getFileType(){
        return fileType;
    }
    public int getWidth(){
        return width;
    }
    public int getHeight(){
        return height;
    }
    public int getMaxValue(){
            return maxValue;
    }
    public double[][] getGreyPixels(){
            return greyPixels;
    }
    public double[][][] getColorPixels(){
            return colorPixels;
    }

    //setters
    public void setFileType(String fileType){
        this.fileType = fileType;
    }
    public void setWidth(int width){
        this.width = width;
    }
    public void setHeight(int height){
        this.height = height;
    }
    public void setMaxValue(int maxValue){
            this.maxValue = maxValue;
    }
    public void setGreyPixels(double[][] greyPixels){
            this.greyPixels = greyPixels;
    }
    public void setColorPixels(double[][][] colorPixels){
            this.colorPixels = colorPixels;
    }
    
    @Override 
    public String toString(){
        return "Type: " + fileType +
            "\nWidth: " + width +
            "\nHeight: " + height +
            "\nMax Value: " + maxValue +
            "\nGrey Pixels: " + (greyPixels != null ? "loaded, first = " + greyPixels[0][0] : "none") +
            "\nColor Pixels: " + (colorPixels != null
                ? "loaded, first = (" + colorPixels[0][0][0] + ", "
                  + colorPixels[0][0][1] + ", " + colorPixels[0][0][2] + ")"
                : "none");
    } 

    public boolean isGrey(){
        return greyPixels != null;
    }

    public boolean isColor(){
        return colorPixels != null;
    }
    
    
}