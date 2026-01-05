public class Main {
    public static void main(String[] args) {
        String inputFile = null;
        String outputFile = null;
        boolean compress = false;
        boolean edgeDetect = false;
        boolean showTree = false;
        
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("-i")) {
                if (i + 1 < args.length) {
                    inputFile = args[i + 1];
                    i++;
                }
            } else if (args[i].equals("-o")) {
                if (i + 1 < args.length) {
                    outputFile = args[i + 1];
                    i++;
                }
            } else if (args[i].equals("-c")) {
                compress = true;
            } else if (args[i].equals("-e")) {
                edgeDetect = true;
            } else if (args[i].equals("-t")) {
                showTree = true;
            }
        }
        
        if (inputFile == null) {
            System.err.println("Hata: Girdi dosyası belirtilmedi. -i <dosyaadı> kullanın");
            return;
        }
        
        if (outputFile == null) {
            System.err.println("Hata: Çıktı dosyası belirtilmedi. -o <dosyaadı> kullanın");
            return;
        }
        
        try {
            PPMImage image = PPMImage.readPPM(inputFile);
            
            if (image.getWidth() != image.getHeight()) {
                System.err.println("Hata: Görüntü kare olmalı. Mevcut boyutlar: " 
                    + image.getWidth() + "x" + image.getHeight());
                return;
            }
            
            if (compress) {
                performCompression(image, outputFile, showTree);
            } else if (edgeDetect) {
                performEdgeDetection(image, outputFile, showTree);
            } else {
                System.err.println("Hata: -c (sıkıştırma) veya -e (kenar tespiti) seçilmeli");
            }
            
        } catch (Exception e) {
            System.err.println("Görüntü işlenirken hata oluştu: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void performCompression(PPMImage image, String outputBase, boolean showTree) {
        double[] compressionLevels = {0.002, 0.004, 0.01, 0.033, 0.077, 0.2, 0.5, 0.65};
        int totalPixels = image.getWidth() * image.getHeight();
        
        for (int i = 0; i < compressionLevels.length; i++) {
            double targetLevel = compressionLevels[i];
            int targetLeaves = (int)(totalPixels * targetLevel);
            
            double threshold = findThreshold(image, targetLeaves, totalPixels);
            
            if (threshold < 0) {
                System.out.println("Sıkıştırma seviyesi " + targetLevel + " bu görüntü için ulaşılamıyor.");
                continue;
            }
            
            Quadtree tree = new Quadtree(image, threshold);
            int leaves = tree.getLeafCount();
            double actualLevel = (double)leaves / totalPixels;
            
            PPMImage compressed = tree.generateImage(showTree);
            
            String outputFile = outputBase + "-" + (i + 1) + ".ppm";
            compressed.writePPM(outputFile);
            
            System.out.println("Görüntü " + (i + 1) + ":");
            System.out.println("  Quadtree yaprak sayısı: " + leaves);
            System.out.println("  Toplam piksel: " + totalPixels);
            System.out.println("  Sıkıştırma oranı: " + String.format("%.6f", actualLevel));
            System.out.println("  Çıktı dosyası: " + outputFile);
            System.out.println();
        }
    }
    
    private static double findThreshold(PPMImage image, int targetLeaves, int totalPixels) {
        double low = 0;
        double high = 255 * 255 * 3;
        double bestThreshold = -1;
        int bestDiff = Integer.MAX_VALUE;
        
        for (int iter = 0; iter < 50; iter++) {
            double mid = (low + high) / 2.0;
            Quadtree tree = new Quadtree(image, mid);
            int leaves = tree.getLeafCount();
            
            int diff = Math.abs(leaves - targetLeaves);
            
            if (diff < bestDiff) {
                bestDiff = diff;
                bestThreshold = mid;
            }
            
            if (leaves > targetLeaves) {
                low = mid;
            } else {
                high = mid;
            }
            
            if (diff < totalPixels * 0.001) {
                break;
            }
        }
        
        return bestThreshold;
    }
    
    private static void performEdgeDetection(PPMImage image, String outputBase, boolean showTree) {
        double threshold = 200;
        Quadtree tree = new Quadtree(image, threshold);
        
        PPMImage result = tree.applyEdgeDetection(showTree);
        
        String outputFile = outputBase;
        if (!outputFile.endsWith(".ppm")) {
            outputFile = outputFile + ".ppm";
        }
        
        result.writePPM(outputFile);
        
        System.out.println("Kenar tespiti tamamlandı.");
        System.out.println("Çıktı dosyası: " + outputFile);
    }
}