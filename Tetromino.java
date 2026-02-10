import java.awt.Color;
import java.util.Random;

public class Tetromino {
    private static final int[][][][] SHAPES = {
        {
            {{0,0,0,0}, {1,1,1,1}, {0,0,0,0}, {0,0,0,0}},
            {{0,0,1,0}, {0,0,1,0}, {0,0,1,0}, {0,0,1,0}},
            {{0,0,0,0}, {0,0,0,0}, {1,1,1,1}, {0,0,0,0}},
            {{0,1,0,0}, {0,1,0,0}, {0,1,0,0}, {0,1,0,0}}
        },
        {
            {{1,0,0}, {1,1,1}, {0,0,0}},
            {{0,1,1}, {0,1,0}, {0,1,0}},
            {{0,0,0}, {1,1,1}, {0,0,1}},
            {{0,1,0}, {0,1,0}, {1,1,0}}
        },
        {
            {{0,0,1}, {1,1,1}, {0,0,0}},
            {{0,1,0}, {0,1,0}, {0,1,1}},
            {{0,0,0}, {1,1,1}, {1,0,0}},
            {{1,1,0}, {0,1,0}, {0,1,0}}
        },
        {
            {{1,1}, {1,1}},
            {{1,1}, {1,1}},
            {{1,1}, {1,1}},
            {{1,1}, {1,1}}
        },
        {
            {{0,1,1}, {1,1,0}, {0,0,0}},
            {{0,1,0}, {0,1,1}, {0,0,1}},
            {{0,0,0}, {0,1,1}, {1,1,0}},
            {{1,0,0}, {1,1,0}, {0,1,0}}
        },
        {
            {{0,1,0}, {1,1,1}, {0,0,0}},
            {{0,1,0}, {0,1,1}, {0,1,0}},
            {{0,0,0}, {1,1,1}, {0,1,0}},
            {{0,1,0}, {1,1,0}, {0,1,0}}
        },
        {
            {{1,1,0}, {0,1,1}, {0,0,0}},
            {{0,0,1}, {0,1,1}, {0,1,0}},
            {{0,0,0}, {1,1,0}, {0,1,1}},
            {{0,1,0}, {1,1,0}, {1,0,0}}
        }
    };
    
    private static final Color[] COLORS = {
        new Color(0, 240, 240), 
        new Color(0, 0, 240),    
        new Color(240, 160, 0),  
        new Color(240, 240, 0), 
        new Color(0, 240, 0),    
        new Color(160, 0, 240),  
        new Color(240, 0, 0)    
    };
    
    private int[][] shape;
    private Color color;
    private int x, y;
    private int type;
    private int rotation;
    
    public Tetromino() {
        Random random = new Random();
        type = random.nextInt(7);
        rotation = 0;
        shape = SHAPES[type][rotation];
        color = COLORS[type];
        x = 3; 
        y = 0;
    }
    
    public void rotate() {
        rotation = (rotation + 1) % 4;
        shape = SHAPES[type][rotation];
    }
    
    public void rotateBack() {
        rotation = (rotation - 1 + 4) % 4;
        shape = SHAPES[type][rotation];
    }
    
    public void moveLeft() {
        x--;
    }
    
    public void moveRight() {
        x++;
    }
    
    public void moveDown() {
        y++;
    }
    
    public void moveUp() {
        y--;
    }
    
    public void resetPosition() {
        x = 3;
        y = 0;
        rotation = 0;
        shape = SHAPES[type][rotation];
    }
    
    public int[][] getShape() {
        return shape;
    }
    
    public Color getColor() {
        return color;
    }
    
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }
    
    public int getWidth() {
        return shape[0].length;
    }
    
    public int getHeight() {
        return shape.length;
    }
}

