public class Color {
    public int r;
    public int g;
    public int b;
    
    public Color(int r, int g, int b) {
        this.r = clamp(r);
        this.g = clamp(g);
        this.b = clamp(b);
    }
    
    public Color(Color other) {
        this.r = other.r;
        this.g = other.g;
        this.b = other.b;
    }
    
    private int clamp(int value) {
        if (value < 0) {
            return 0;
        }
        if (value > 255) {
            return 255;
        }
        return value;
    }
    
    public double squaredDistanceTo(Color other) {
        int dr = this.r - other.r;
        int dg = this.g - other.g;
        int db = this.b - other.b;
        return dr * dr + dg * dg + db * db;
    }
    
    public void add(Color other) {
        this.r = this.r + other.r;
        this.g = this.g + other.g;
        this.b = this.b + other.b;
    }
    
    public void divide(int divisor) {
        if (divisor > 0) {
            this.r = this.r / divisor;
            this.g = this.g / divisor;
            this.b = this.b / divisor;
        }
    }
    
    public String toString() {
        return "(" + r + ", " + g + ", " + b + ")";
    }
}