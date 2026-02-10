@echo off
echo Compiling Tetris Game...
javac TetrisGame.java Tetromino.java Board.java GamePanel.java HighScoreManager.java

if %ERRORLEVEL% EQU 0 (
    echo Compilation successful!
    echo Starting game...
    echo.
    java TetrisGame
) else (
    echo Compilation failed! Please check for errors.
    pause
)

