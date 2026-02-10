import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class HighScoreManager {
    private static final String HIGH_SCORE_FILE = "highscore.dat";
    private static HighScoreManager instance;
    
    private int highScore;
    private String playerName;
    private int highLevel;
    private String highTime;
    private String achievedDate;
    
    private HighScoreManager() {
        loadHighScore();
    }
    
    public static HighScoreManager getInstance() {
        if (instance == null) {
            instance = new HighScoreManager();
        }
        return instance;
    }

    private void loadHighScore() {
        File file = new File(HIGH_SCORE_FILE);
        if (!file.exists()) {
            highScore = 0;
            playerName = "---";
            highLevel = 0;
            highTime = "00:00";
            achievedDate = "---";
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            highScore = Integer.parseInt(reader.readLine());
            playerName = reader.readLine();
            highLevel = Integer.parseInt(reader.readLine());
            highTime = reader.readLine();
            achievedDate = reader.readLine();
        } catch (IOException | NumberFormatException e) {
            highScore = 0;
            playerName = "---";
            highLevel = 0;
            highTime = "00:00";
            achievedDate = "---";
        }
    }
    private void saveHighScore() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HIGH_SCORE_FILE))) {
            writer.write(String.valueOf(highScore));
            writer.newLine();
            writer.write(playerName);
            writer.newLine();
            writer.write(String.valueOf(highLevel));
            writer.newLine();
            writer.write(highTime);
            writer.newLine();
            writer.write(achievedDate);
        } catch (IOException e) {
            System.err.println("Error saving high score: " + e.getMessage());
        }
    }
    public boolean checkAndUpdateHighScore(int score, String name, int level, String time) {
        if (score > highScore) {
            highScore = score;
            playerName = name;
            highLevel = level;
            highTime = time;

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            achievedDate = sdf.format(new Date());
            
            saveHighScore();
            return true;
        }
        return false;
    }

    public void resetHighScore() {
        highScore = 0;
        playerName = "---";
        highLevel = 0;
        highTime = "00:00";
        achievedDate = "---";
        saveHighScore();
    }
    
    // Getters
    public int getHighScore() {
        return highScore;
    }
    
    public String getPlayerName() {
        return playerName;
    }
    
    public int getHighLevel() {
        return highLevel;
    }
    
    public String getHighTime() {
        return highTime;
    }
    
    public String getAchievedDate() {
        return achievedDate;
    }
    
    public String getFormattedHighScore() {
        if (highScore == 0) {
            return "No record yet";
        }
        return String.format("%s - %d pts (Lv%d) - %s", 
            playerName, highScore, highLevel, achievedDate);
    }
}

