//this file preprocesses the images reades them and stores them in an image object
//i have coded this myself and then rreread the coursework and realised i have made things painful
//but oh well at least i can doe this myself now
//the image object is filtered

import java.io.BufferedInputStream;
import java.io.EOFException;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;

public class ImageReader {

    // Skips whitespace and comments, returns the next token.
    // Consumes exactly ONE whitespace char after the token, which is what
    // the binary formats (P5/P6) require after the max value.
    private String nextToken(InputStream in) throws IOException {
        int ch = in.read();
        while (ch != -1) {
            if (ch == '#') {
                while ((ch = in.read()) != -1 && ch != '\n') {
                    //remove comment
                }
            } else if (Character.isWhitespace(ch)) {
                ch = in.read();
            } else {
                break;
            }
        }
        if (ch == -1) throw new EOFException("Unexpected end of file");
        StringBuilder token = new StringBuilder();
        while (ch != -1 && !Character.isWhitespace(ch)) {
            token.append((char) ch);
            ch = in.read();
        }
        return token.toString();
    }


    public Image readHeader(String filename) throws IOException{
        try (InputStream input = new BufferedInputStream(new FileInputStream(filename))) {
            Image image = new Image();
            image.setFileType(nextToken(input));
            image.setWidth(Integer.parseInt(nextToken(input)));
            image.setHeight(Integer.parseInt(nextToken(input)));
            image.setMaxValue(Integer.parseInt(nextToken(input)));
            if(image.getFileType().equals("P2")){
                //ASCII PGM (grey)
                readGrey(input, image, true);
                System.out.println("greypixels");
            }    
            if(image.getFileType().equals("P5")){
                //Binary PGM (grey)
                readGrey(input, image, false);
                System.out.println("greypixels");
            }
            if(image.getFileType().equals("P3")){
                //ASCII PPM (colour)
                readColor(input, image, true);
                System.out.println("colorpixels");
            }
            if(image.getFileType().equals("P6")){
                //Binary PPM (grey)
                readColor(input, image, false);
                System.out.println("colorpixels");
            }
            input.close();
            return image;
        }
    }

    private int readBinaryImage(InputStream in) throws IOException {
        int b = in.read();
        if (b == -1) throw new EOFException("Pixel data ended early");
        return b;
    }

    private void readGrey(InputStream in, Image img, boolean ascii) throws IOException {
        double[][] pixels = new double[img.getHeight()][img.getWidth()];
        if (ascii) {
            for (int r = 0; r < img.getHeight(); r++) {
                for (int c = 0; c < img.getWidth(); c++) {
                    pixels[r][c] = Integer.parseInt(nextToken(in));
                }
            }
        } else {
            for (int r = 0; r < img.getHeight(); r++) {
                for (int c = 0; c < img.getWidth(); c++) {
                    pixels[r][c] = readBinaryImage(in);
                }
            }
        }
        img.setGreyPixels(pixels);
    }

    private void readColor(InputStream in, Image img, boolean ascii) throws IOException {
        double[][][] pixels = new double[3][img.getHeight()][img.getWidth()];
        if (ascii) {
            for (int r = 0; r < img.getHeight(); r++) {
                for (int c = 0; c < img.getWidth(); c++) {
                    for (int k = 0; k < 3; k++) {
                        pixels[k][r][c] = Integer.parseInt(nextToken(in));
                    }
                }
            }
        } else {
            for (int r = 0; r < img.getHeight(); r++) {
                for (int c = 0; c < img.getWidth(); c++) {
                    for (int k = 0; k < 3; k++) {
                        pixels[k][r][c] = readBinaryImage(in);
                    }
                }
            }
        }
        img.setColorPixels(pixels);
    }

    public static void dumpAsCharacters(String filename){
        //debug that displays the file in a text file
        try{
            FileInputStream input = new FileInputStream(filename);
            PrintWriter writer =
                new PrintWriter(new FileWriter("dump.txt"));
            int value;
            while((value = input.read()) != -1){
                writer.print((char)value);
            }
            input.close();
            writer.close();
        }
        catch(Exception e){
            System.out.println(e.getMessage());
        }
    }

    
}
