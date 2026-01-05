import java.io.*;
import java.util.*;

public class PPMImage {
    private int width;
    private int height;
    private int maxValue;
    private Color[][] pixels;
    
    public PPMImage(int width, int height) {
        this.width = width;
        this.height = height;
        this.maxValue = 255;
        this.pixels = new Color[height][width];
    }
    
    public int getWidth() {
        return width;
    }
    
    public int getHeight() {
        return height;
    }
    
    public Color getPixel(int x, int y) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            return pixels[y][x];
        }
        return new Color(0, 0, 0);
    }
    
    public void setPixel(int x, int y, Color color) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            pixels[y][x] = color;
        }
    }
    
    public static PPMImage readPPM(String filename) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        
        String magic = reader.readLine().trim();
        if (!magic.equals("P3")) {
            throw new IOException("Sadece P3 PPM formatı destekleniyor");
        }
        
        String line = reader.readLine();
        while (line.startsWith("#")) {
            line = reader.readLine();
        }
        
        String[] dims = line.trim().split("\\s+");
        int width = Integer.parseInt(dims[0]);
        int height = Integer.parseInt(dims[1]);
        
        int maxValue = Integer.parseInt(reader.readLine().trim());
        
        PPMImage image = new PPMImage(width, height);
        image.maxValue = maxValue;
        
        Scanner scanner = new Scanner(reader);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int r = scanner.nextInt();
                int g = scanner.nextInt();
                int b = scanner.nextInt();
                image.setPixel(x, y, new Color(r, g, b));
            }
        }
        
        scanner.close();
        reader.close();
        
        return image;
    }
    
    public void writePPM(String filename) {
        try {
            if (!filename.endsWith(".ppm")) {
                filename = filename + ".ppm";
            }
            PrintWriter writer = new PrintWriter(new FileWriter(filename));
            
            writer.println("P3");
            writer.println(width + " " + height);
            writer.println(maxValue);
            
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    Color c = pixels[y][x];
                    writer.print(c.r + " " + c.g + " " + c.b);
                    if (x < width - 1) {
                        writer.print(" ");
                    }
                }
                writer.println();
            }
            
            writer.close();
        } catch (IOException e) {
            System.err.println("PPM dosyası yazılırken hata: " + e.getMessage());
        }
    }
    
    public PPMImage copy() {
        PPMImage newImage = new PPMImage(width, height);
        newImage.maxValue = this.maxValue;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                newImage.pixels[y][x] = new Color(pixels[y][x]);
            }
        }
        return newImage;
    }
}