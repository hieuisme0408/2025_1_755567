import java.awt.Color;
public class Board {
    private static final int BOARD_WIDTH = 10;
    private static final int BOARD_HEIGHT = 20;
    
    private Color[][] board;
    private Tetromino currentPiece;
    private Tetromino nextPiece;
    private Tetromino holdPiece;
    private boolean canHold;
    private int score;
    private boolean gameOver;
    private long startTime;
    private long elapsedTime;
    
    public Board() {
        board = new Color[BOARD_HEIGHT][BOARD_WIDTH];
        currentPiece = new Tetromino();
        nextPiece = new Tetromino();
        holdPiece = null;
        canHold = true;
        score = 0;
        gameOver = false;
        startTime = System.currentTimeMillis();
        elapsedTime = 0;
    }
    
    public void reset() {
        board = new Color[BOARD_HEIGHT][BOARD_WIDTH];
        currentPiece = new Tetromino();
        nextPiece = new Tetromino();
        holdPiece = null;
        canHold = true;
        score = 0;
        gameOver = false;
        startTime = System.currentTimeMillis();
        elapsedTime = 0;
    }
    
    public boolean moveLeft() {
        currentPiece.moveLeft();
        if (isCollision()) {
            currentPiece.moveRight();
            return false;
        }
        return true;
    }
    
    public boolean moveRight() {
        currentPiece.moveRight();
        if (isCollision()) {
            currentPiece.moveLeft();
            return false;
        }
        return true;
    }
    
    public boolean moveDown() {
        return moveDown(false);
    }
    
    public boolean moveDown(boolean addScore) {
        currentPiece.moveDown();
        if (isCollision()) {
            currentPiece.moveUp();
            lockPiece();
            return false;
        }
        if (addScore) {
            score += 1; // Soft drop: +1 point per cell
        }
        return true;
    }
    
    public void drop() {
        int distance = 0;
        while (moveDown(false)) {
            distance++;
        }
        score += distance * 2; // Hard drop: +2 points per cell
    }
    
    public boolean rotate() {
        currentPiece.rotate();
        if (isCollision()) {
            currentPiece.rotateBack();
            return false;
        }
        return true;
    }
    
    public boolean hold() {
        if (!canHold) {
            return false;
        }
        
        if (holdPiece == null) {
            // First time holding - swap with next piece
            holdPiece = currentPiece;
            currentPiece = nextPiece;
            nextPiece = new Tetromino();
        } else {
            // Swap current piece with hold piece
            Tetromino temp = currentPiece;
            currentPiece = holdPiece;
            holdPiece = temp;
            
            // Reset position of swapped piece
            currentPiece.resetPosition();
        }
        
        canHold = false;
        
        // Check if swapped piece causes game over
        if (isCollision()) {
            gameOver = true;
            return false;
        }
        
        return true;
    }
    
    private boolean isCollision() {
        int[][] shape = currentPiece.getShape();
        int pieceX = currentPiece.getX();
        int pieceY = currentPiece.getY();
        
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (shape[row][col] != 0) {
                    int boardX = pieceX + col;
                    int boardY = pieceY + row;
                    
                    if (boardX < 0 || boardX >= BOARD_WIDTH || 
                        boardY >= BOARD_HEIGHT) {
                        return true;
                    }
                    
                    // Check collision with existing blocks
                    if (boardY >= 0 && board[boardY][boardX] != null) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    private void lockPiece() {
        int[][] shape = currentPiece.getShape();
        int pieceX = currentPiece.getX();
        int pieceY = currentPiece.getY();
        Color color = currentPiece.getColor();
        
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (shape[row][col] != 0) {
                    int boardY = pieceY + row;
                    int boardX = pieceX + col;
                    if (boardY >= 0 && boardY < BOARD_HEIGHT && 
                        boardX >= 0 && boardX < BOARD_WIDTH) {
                        board[boardY][boardX] = color;
                    }
                }
            }
        }
        
        clearLines();
        spawnNewPiece();
    }
    
    private void clearLines() {
        int linesCleared = 0;
        
        for (int row = BOARD_HEIGHT - 1; row >= 0; row--) {
            boolean lineFull = true;
            for (int col = 0; col < BOARD_WIDTH; col++) {
                if (board[row][col] == null) {
                    lineFull = false;
                    break;
                }
            }
            
            if (lineFull) {
                linesCleared++;
                // Move all rows above down
                for (int r = row; r > 0; r--) {
                    for (int c = 0; c < BOARD_WIDTH; c++) {
                        board[r][c] = board[r - 1][c];
                    }
                }
                // Clear top row
                for (int c = 0; c < BOARD_WIDTH; c++) {
                    board[0][c] = null;
                }
                row++; // Check this row again
            }
        }
        
        // Update score
        if (linesCleared > 0) {
            score += linesCleared * linesCleared * 100;
        }
    }
    
    private void spawnNewPiece() {
        currentPiece = nextPiece;
        nextPiece = new Tetromino();
        canHold = true; // Allow hold again after spawning new piece
        
        if (isCollision()) {
            gameOver = true;
        }
    }
    
    public Color[][] getBoard() {
        return board;
    }
    
    public Tetromino getCurrentPiece() {
        return currentPiece;
    }
    
    public Tetromino getNextPiece() {
        return nextPiece;
    }
    
    public Tetromino getHoldPiece() {
        return holdPiece;
    }
    
    public boolean canHold() {
        return canHold;
    }
    
    public int getScore() {
        return score;
    }
    
    public boolean isGameOver() {
        return gameOver;
    }
    
    public int getWidth() {
        return BOARD_WIDTH;
    }
    
    public int getHeight() {
        return BOARD_HEIGHT;
    }
    
    public void updateTime() {
        if (!gameOver) {
            elapsedTime = System.currentTimeMillis() - startTime;
        }
    }
    
    public String getElapsedTime() {
        long seconds = elapsedTime / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
    
    public int getLevel() {
        return score / 1000 + 1;
    }
}

