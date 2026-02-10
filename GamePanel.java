import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class GamePanel extends JPanel implements ActionListener {
    private static final int BLOCK_SIZE = 30;
    private static final int INITIAL_SPEED = 500; 
    
    private Board board;
    private Timer timer;
    private boolean isPaused;
    private int currentLevel;
    private boolean highScoreChecked;
    private HighScoreManager highScoreManager;
    
    public GamePanel() {
        board = new Board();
        isPaused = false;
        currentLevel = 1;
        highScoreChecked = false;
        highScoreManager = HighScoreManager.getInstance();
        
        setPreferredSize(new Dimension(
            180 + board.getWidth() * BLOCK_SIZE + 200, 
            board.getHeight() * BLOCK_SIZE + 100  
        ));
        setBackground(Color.BLACK);
        setFocusable(true);
        
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }
        });
        
        timer = new Timer(INITIAL_SPEED, this);
        timer.start();
    }
    
    private void handleKeyPress(KeyEvent e) {
        if (board.isGameOver() && e.getKeyCode() == KeyEvent.VK_ENTER) {
            board.reset();
            currentLevel = 1;
            highScoreChecked = false;
            timer.setDelay(INITIAL_SPEED);
            timer.start();
            repaint();
            return;
        }
        
        if (board.isGameOver()) {
            return;
        }

        if (e.getKeyCode() == KeyEvent.VK_P) {
            isPaused = !isPaused;
            repaint();
            return;
        }

        if (isPaused) {
            return;
        }
        
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT:
                board.moveLeft();
                break;
            case KeyEvent.VK_RIGHT:
                board.moveRight();
                break;
            case KeyEvent.VK_DOWN:
                board.moveDown(true); 
                break;
            case KeyEvent.VK_UP:
                board.rotate();
                break;
            case KeyEvent.VK_SPACE:
                board.drop(); 
                break;
            case KeyEvent.VK_C:
            case KeyEvent.VK_SHIFT:
                board.hold();
                break;
        }
        repaint();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!isPaused && !board.isGameOver()) {
            board.moveDown();
            board.updateTime();
            int newLevel = board.getLevel();
            if (newLevel > currentLevel) {
                currentLevel = newLevel;
                int newSpeed = Math.max(100, INITIAL_SPEED - (currentLevel - 1) * 50);
                timer.setDelay(newSpeed);
            }
            
            repaint();
        } else if (!isPaused && board.isGameOver()) {
            board.updateTime();
            if (!highScoreChecked) {
                highScoreChecked = true;
                checkHighScore();
            }
        }
    }
    
    private void checkHighScore() {
        int currentScore = board.getScore();
        int currentHighScore = highScoreManager.getHighScore();
        if (currentScore > 0 && currentScore >= currentHighScore) {
            SwingUtilities.invokeLater(() -> {
                String message;
                if (currentHighScore == 0) {
                    message = String.format("Chúc mừng! Thành tích đầu tiên!\n\nĐiểm: %d\nLevel: %d\nThời gian: %s\n\nNhập tên của bạn:",
                        currentScore, board.getLevel(), board.getElapsedTime());
                } else {
                    message = String.format(" THÀNH TÍCH MỚI! \n\nĐiểm cũ: %d (%s)\nĐiểm mới: %d\n\nNhập tên của bạn:",
                        currentHighScore, highScoreManager.getPlayerName(), currentScore);
                }
                
                String playerName = JOptionPane.showInputDialog(
                    this,
                    message,
                    "Thành Tích Cao Nhất",
                    JOptionPane.PLAIN_MESSAGE
                );
                
                if (playerName != null && !playerName.trim().isEmpty()) {
                    playerName = playerName.trim();
                    if (playerName.length() > 20) {
                        playerName = playerName.substring(0, 20);
                    }
                    
                    boolean isNewRecord = highScoreManager.checkAndUpdateHighScore(
                        currentScore,
                        playerName,
                        board.getLevel(),
                        board.getElapsedTime()
                    );
                    
                    if (isNewRecord) {
                        JOptionPane.showMessageDialog(
                            this,
                            String.format(" Đã lưu thành tích! \n\nNgười chơi: %s\nĐiểm: %d\nLevel: %d\nThời gian: %s",
                                playerName, currentScore, board.getLevel(), board.getElapsedTime()),
                            "Thành công",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                }
                requestFocusInWindow();
                repaint();
            });
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        drawBoard(g2d);
        drawCurrentPiece(g2d);
        drawNextPiece(g2d);
        drawHoldPiece(g2d);
        drawScore(g2d);
        drawInstructions(g2d);
        
        if (board.isGameOver()) {
            drawGameOver(g2d);
        }
        
        if (isPaused) {
            drawPaused(g2d);
        }
    }
    
    private void drawBoard(Graphics2D g) {
        Color[][] boardArray = board.getBoard();
        int offsetX = 200;  
        int offsetY = 20;
        
        g.setColor(Color.DARK_GRAY);
        for (int row = 0; row <= board.getHeight(); row++) {
            g.drawLine(offsetX, offsetY + row * BLOCK_SIZE,
                      offsetX + board.getWidth() * BLOCK_SIZE, offsetY + row * BLOCK_SIZE);
        }
        for (int col = 0; col <= board.getWidth(); col++) {
            g.drawLine(offsetX + col * BLOCK_SIZE, offsetY,
                      offsetX + col * BLOCK_SIZE, offsetY + board.getHeight() * BLOCK_SIZE);
        }
        for (int row = 0; row < board.getHeight(); row++) {
            for (int col = 0; col < board.getWidth(); col++) {
                if (boardArray[row][col] != null) {
                    drawBlock(g, offsetX + col * BLOCK_SIZE, 
                             offsetY + row * BLOCK_SIZE, boardArray[row][col]);
                }
            }
        }
    }
    
    private void drawCurrentPiece(Graphics2D g) {
        Tetromino piece = board.getCurrentPiece();
        int[][] shape = piece.getShape();
        int offsetX = 200;  
        int offsetY = 20;
        
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (shape[row][col] != 0) {
                    int x = offsetX + (piece.getX() + col) * BLOCK_SIZE;
                    int y = offsetY + (piece.getY() + row) * BLOCK_SIZE;
                    drawBlock(g, x, y, piece.getColor());
                }
            }
        }
    }
    
    private void drawBlock(Graphics2D g, int x, int y, Color color) {
        g.setColor(color);
        g.fillRect(x + 1, y + 1, BLOCK_SIZE - 2, BLOCK_SIZE - 2);
        g.setColor(color.brighter());
        g.fillRect(x + 1, y + 1, BLOCK_SIZE - 2, 3);
        g.fillRect(x + 1, y + 1, 3, BLOCK_SIZE - 2);
        g.setColor(color.darker());
        g.fillRect(x + 1, y + BLOCK_SIZE - 4, BLOCK_SIZE - 2, 3);
        g.fillRect(x + BLOCK_SIZE - 4, y + 1, 3, BLOCK_SIZE - 2);
    }
    
    private void drawNextPiece(Graphics2D g) {
        int offsetX = 200 + board.getWidth() * BLOCK_SIZE + 50;  
        int offsetY = 50;
        
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("NEXT:", offsetX, offsetY);
        
        Tetromino nextPiece = board.getNextPiece();
        int[][] shape = nextPiece.getShape();
        
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (shape[row][col] != 0) {
                    int x = offsetX + col * BLOCK_SIZE;
                    int y = offsetY + 20 + row * BLOCK_SIZE;
                    drawBlock(g, x, y, nextPiece.getColor());
                }
            }
        }
    }
    
    private void drawHoldPiece(Graphics2D g) {
        int offsetX = 20;  
        int offsetY = 50;
        
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("HOLD:", offsetX, offsetY);
        
        Tetromino holdPiece = board.getHoldPiece();
        
        if (holdPiece != null) {
            int[][] shape = holdPiece.getShape();
            if (!board.canHold()) {
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            }
            
            for (int row = 0; row < shape.length; row++) {
                for (int col = 0; col < shape[row].length; col++) {
                    if (shape[row][col] != 0) {
                        int x = offsetX + col * BLOCK_SIZE;
                        int y = offsetY + 20 + row * BLOCK_SIZE;
                        drawBlock(g, x, y, holdPiece.getColor());
                    }
                }
            }
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        } else {
            g.setColor(Color.DARK_GRAY);
            g.drawRect(offsetX, offsetY + 20, BLOCK_SIZE * 4, BLOCK_SIZE * 3);
        }
    }
    
    private void drawScore(Graphics2D g) {
        int offsetX = 200 + board.getWidth() * BLOCK_SIZE + 50;  // Right side
        int offsetY = 200;
        
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("SCORE:", offsetX, offsetY);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString(String.valueOf(board.getScore()), offsetX, offsetY + 30);
        
        // Draw high score
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.setColor(Color.YELLOW);
        g.drawString("HIGH:", offsetX, offsetY + 60);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        int highScore = highScoreManager.getHighScore();
        if (highScore > 0) {
            g.drawString(String.valueOf(highScore), offsetX, offsetY + 80);
            g.setFont(new Font("Arial", Font.PLAIN, 10));
            g.setColor(Color.LIGHT_GRAY);
            g.drawString(highScoreManager.getPlayerName(), offsetX, offsetY + 95);
        } else {
            g.drawString("---", offsetX, offsetY + 80);
        }
        
        // Draw level
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("LEVEL:", offsetX, offsetY + 120);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString(String.valueOf(board.getLevel()), offsetX, offsetY + 150);
        
        // Draw time
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("TIME:", offsetX, offsetY + 190);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString(board.getElapsedTime(), offsetX, offsetY + 220);
    }
    
    private void drawInstructions(Graphics2D g) {
        int offsetX = 200 + board.getWidth() * BLOCK_SIZE + 50;  
        int offsetY = 450;
        
        g.setColor(Color.LIGHT_GRAY);
        g.setFont(new Font("Arial", Font.BOLD, 12));
        g.drawString("CONTROLS:", offsetX, offsetY);
        
        g.setFont(new Font("Arial", Font.PLAIN, 11));
        g.drawString("← → : Move", offsetX, offsetY + 20);
        g.drawString("↑   : Rotate", offsetX, offsetY + 38);
        g.drawString("↓   : Soft Drop", offsetX, offsetY + 56);
        g.drawString("      (+1 pt/cell)", offsetX, offsetY + 70);
        g.drawString("SPACE : Hard Drop", offsetX, offsetY + 88);
        g.drawString("        (+2 pt/cell)", offsetX, offsetY + 102);
        g.drawString("C/SHIFT : Hold", offsetX, offsetY + 120);
        g.drawString("P : Pause", offsetX, offsetY + 138);
        g.drawString("ENTER : Restart", offsetX, offsetY + 156);
    }
    
    private void drawGameOver(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, getWidth(), getHeight());
        
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        String gameOverText = "GAME OVER";
        FontMetrics fm = g.getFontMetrics();
        int x = 200 + (board.getWidth() * BLOCK_SIZE - fm.stringWidth(gameOverText)) / 2;
        g.drawString(gameOverText, x, board.getHeight() * BLOCK_SIZE / 2);
        
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        String restartText = "Press ENTER to restart";
        fm = g.getFontMetrics();
        x = 200 + (board.getWidth() * BLOCK_SIZE - fm.stringWidth(restartText)) / 2;
        g.drawString(restartText, x, board.getHeight() * BLOCK_SIZE / 2 + 50);
    }
    
    private void drawPaused(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, getWidth(), getHeight());
        
        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        String pausedText = "PAUSED";
        FontMetrics fm = g.getFontMetrics();
        int x = 200 + (board.getWidth() * BLOCK_SIZE - fm.stringWidth(pausedText)) / 2;
        g.drawString(pausedText, x, board.getHeight() * BLOCK_SIZE / 2);
    }
}

