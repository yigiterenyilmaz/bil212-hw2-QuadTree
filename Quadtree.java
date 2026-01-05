public class Quadtree {
    private QuadtreeNode root;
    private PPMImage originalImage;
    private double threshold;
    
    public Quadtree(PPMImage image, double threshold) {
        this.originalImage = image;
        this.threshold = threshold;
        this.root = buildTree(0, 0, image.getWidth(), image.getHeight());
    }
    
    private QuadtreeNode buildTree(int x, int y, int size, int fullSize) {
        QuadtreeNode node = new QuadtreeNode(x, y, size);
        
        Color meanColor = calculateMeanColor(x, y, size);
        double error = calculateError(x, y, size, meanColor);
        
        node.color = meanColor;
        
        if (size == 1 || error <= threshold) {
            return node;
        }
        
        int halfSize = size / 2;
        node.nw = buildTree(x, y, halfSize, fullSize);
        node.ne = buildTree(x + halfSize, y, halfSize, fullSize);
        node.sw = buildTree(x, y + halfSize, halfSize, fullSize);
        node.se = buildTree(x + halfSize, y + halfSize, halfSize, fullSize);
        
        return node;
    }
    
    private Color calculateMeanColor(int x, int y, int size) {
        long sumR = 0;
        long sumG = 0;
        long sumB = 0;
        int count = 0;
        
        for (int j = y; j < y + size; j++) {
            for (int i = x; i < x + size; i++) {
                Color c = originalImage.getPixel(i, j);
                sumR += c.r;
                sumG += c.g;
                sumB += c.b;
                count++;
            }
        }
        
        int avgR = (int)(sumR / count);
        int avgG = (int)(sumG / count);
        int avgB = (int)(sumB / count);
        
        return new Color(avgR, avgG, avgB);
    }
    
    private double calculateError(int x, int y, int size, Color meanColor) {
        double totalError = 0;
        int count = 0;
        
        for (int j = y; j < y + size; j++) {
            for (int i = x; i < x + size; i++) {
                Color c = originalImage.getPixel(i, j);
                double dist = c.squaredDistanceTo(meanColor);
                totalError += dist;
                count++;
            }
        }
        
        return totalError / count;
    }
    
    public int getLeafCount() {
        return countLeaves(root);
    }
    
    private int countLeaves(QuadtreeNode node) {
        if (node == null) {
            return 0;
        }
        if (node.isLeaf()) {
            return 1;
        }
        return countLeaves(node.nw) + countLeaves(node.ne) + 
               countLeaves(node.sw) + countLeaves(node.se);
    }
    
    public PPMImage generateImage(boolean showTree) {
        PPMImage result = new PPMImage(originalImage.getWidth(), originalImage.getHeight());
        fillImage(root, result);
        
        if (showTree) {
            drawTreeOutline(root, result);
        }
        
        return result;
    }
    
    private void fillImage(QuadtreeNode node, PPMImage image) {
        if (node == null) {
            return;
        }
        
        if (node.isLeaf()) {
            for (int j = node.y; j < node.y + node.size; j++) {
                for (int i = node.x; i < node.x + node.size; i++) {
                    image.setPixel(i, j, new Color(node.color));
                }
            }
        } else {
            fillImage(node.nw, image);
            fillImage(node.ne, image);
            fillImage(node.sw, image);
            fillImage(node.se, image);
        }
    }
    
    private void drawTreeOutline(QuadtreeNode node, PPMImage image) {
        if (node == null) {
            return;
        }
        
        Color black = new Color(0, 0, 0);
        
        for (int i = node.x; i < node.x + node.size; i++) {
            image.setPixel(i, node.y, black);
        }
        
        for (int i = node.x; i < node.x + node.size; i++) {
            if (node.y + node.size - 1 < image.getHeight()) {
                image.setPixel(i, node.y + node.size - 1, black);
            }
        }
        
        for (int j = node.y; j < node.y + node.size; j++) {
            image.setPixel(node.x, j, black);
        }
        
        for (int j = node.y; j < node.y + node.size; j++) {
            if (node.x + node.size - 1 < image.getWidth()) {
                image.setPixel(node.x + node.size - 1, j, black);
            }
        }
        
        if (!node.isLeaf()) {
            drawTreeOutline(node.nw, image);
            drawTreeOutline(node.ne, image);
            drawTreeOutline(node.sw, image);
            drawTreeOutline(node.se, image);
        }
    }
    
    public PPMImage applyEdgeDetection(boolean showTree) {
        PPMImage result = new PPMImage(originalImage.getWidth(), originalImage.getHeight());
        
        int[] kernel = {-1, -1, -1, -1, 8, -1, -1, -1, -1};
        
        for (int j = 0; j < originalImage.getHeight(); j++) {
            for (int i = 0; i < originalImage.getWidth(); i++) {
                int newR = 0;
                int newG = 0;
                int newB = 0;
                
                for (int ky = -1; ky <= 1; ky++) {
                    for (int kx = -1; kx <= 1; kx++) {
                        Color c = originalImage.getPixel(i + kx, j + ky);
                        int kernelIdx = (ky + 1) * 3 + (kx + 1);
                        int weight = kernel[kernelIdx];
                        newR += weight * c.r;
                        newG += weight * c.g;
                        newB += weight * c.b;
                    }
                }
                
                newR = Math.abs(newR);
                newG = Math.abs(newG);
                newB = Math.abs(newB);
                
                result.setPixel(i, j, new Color(newR, newG, newB));
            }
        }
        
        if (showTree) {
            drawTreeOutlineWhite(root, result);
        }
        
        return result;
    }
    
    private void drawTreeOutlineWhite(QuadtreeNode node, PPMImage image) {
        if (node == null) {
            return;
        }
        
        Color white = new Color(255, 255, 255);
        
        for (int i = node.x; i < node.x + node.size; i++) {
            image.setPixel(i, node.y, white);
        }
        
        for (int i = node.x; i < node.x + node.size; i++) {
            if (node.y + node.size - 1 < image.getHeight()) {
                image.setPixel(i, node.y + node.size - 1, white);
            }
        }
        
        for (int j = node.y; j < node.y + node.size; j++) {
            image.setPixel(node.x, j, white);
        }
        
        for (int j = node.y; j < node.y + node.size; j++) {
            if (node.x + node.size - 1 < image.getWidth()) {
                image.setPixel(node.x + node.size - 1, j, white);
            }
        }
        
        if (!node.isLeaf()) {
            drawTreeOutlineWhite(node.nw, image);
            drawTreeOutlineWhite(node.ne, image);
            drawTreeOutlineWhite(node.sw, image);
            drawTreeOutlineWhite(node.se, image);
        }
    }
    
    private void applyEdgeDetectionToNode(QuadtreeNode node, PPMImage result) {
        if (node == null) {
            return;
        }
        
        if (node.isLeaf()) {
            applyEdgeFilterToRegion(node.x, node.y, node.size, result);
        } else {
            applyEdgeDetectionToNode(node.nw, result);
            applyEdgeDetectionToNode(node.ne, result);
            applyEdgeDetectionToNode(node.sw, result);
            applyEdgeDetectionToNode(node.se, result);
        }
    }
    
    private void applyEdgeFilterToRegion(int x, int y, int size, PPMImage result) {
        int[] kernel = {-1, -1, -1, -1, 8, -1, -1, -1, -1};
        
        for (int j = y; j < y + size; j++) {
            for (int i = x; i < x + size; i++) {
                int newR = 0;
                int newG = 0;
                int newB = 0;
                
                for (int ky = -1; ky <= 1; ky++) {
                    for (int kx = -1; kx <= 1; kx++) {
                        Color c = originalImage.getPixel(i + kx, j + ky);
                        int kernelIdx = (ky + 1) * 3 + (kx + 1);
                        int weight = kernel[kernelIdx];
                        newR += weight * c.r;
                        newG += weight * c.g;
                        newB += weight * c.b;
                    }
                }
                
                newR = Math.abs(newR);
                newG = Math.abs(newG);
                newB = Math.abs(newB);
                
                result.setPixel(i, j, new Color(newR, newG, newB));
            }
        }
    }
    
    private class QuadtreeNode {
        int x;
        int y;
        int size;
        Color color;
        
        QuadtreeNode nw;
        QuadtreeNode ne;
        QuadtreeNode sw;
        QuadtreeNode se;
        
        QuadtreeNode(int x, int y, int size) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.color = null;
            this.nw = null;
            this.ne = null;
            this.sw = null;
            this.se = null;
        }
        
        boolean isLeaf() {
            return nw == null && ne == null && sw == null && se == null;
        }
    }
}