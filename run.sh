#!/bin/bash

echo "Compiling Tetris Game..."
javac TetrisGame.java Tetromino.java Board.java GamePanel.java HighScoreManager.java

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    echo "Starting game..."
    echo ""
    java TetrisGame
else
    echo "Compilation failed! Please check for errors."
    exit 1
fi

