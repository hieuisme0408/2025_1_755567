# HƯỚNG DẪN GAME TETRIS

## 1. GIỚI THIỆU DỰ ÁN

**Tetris Game** là một trò chơi xếp hình cổ điển được phát triển bằng Java với giao diện đồ họa Swing.

**Tính năng chính:**
- 7 loại Tetromino chuẩn (I, J, L, O, S, T, Z)
- Di chuyển, xoay, soft drop và hard drop
- Hệ thống tính điểm và level tăng dần
- Chức năng Hold piece (giữ khối)
- Hiển thị Next piece (khối tiếp theo)
- Lưu high score vào file
- Pause/Resume và Restart game
- Hiển thị thời gian chơi

---

## 2. HƯỚNG DẪN CÁCH CHƠI

### 2.1. Mục tiêu

Xếp các khối Tetromino rơi từ trên xuống để tạo thành các hàng ngang hoàn chỉnh. Khi một hàng đầy, nó sẽ bị xóa và bạn được cộng điểm. Game kết thúc khi các khối chồng lên đến đỉnh màn hình.

### 2.2. Điều khiển

| Phím | Chức năng |
|------|-----------|
| `←` | Di chuyển sang trái |
| `→` | Di chuyển sang phải |
| `↑` | Xoay khối |
| `↓` | Soft drop (+1 điểm/ô) |
| `SPACE` | Hard drop (+2 điểm/ô) |
| `C` hoặc `SHIFT` | Hold piece (giữ khối) |
| `P` | Pause/Resume |
| `ENTER` | Restart game (khi game over) |

### 2.3. Hệ thống tính điểm

**Xóa hàng:**
- 1 hàng: 100 điểm
- 2 hàng: 400 điểm (100 × 2²)
- 3 hàng: 900 điểm (100 × 3²)
- 4 hàng: 1600 điểm (100 × 4²)

**Di chuyển:**
- Soft drop: +1 điểm/ô
- Hard drop: +2 điểm/ô

**Level:**
- Tăng 1 level mỗi 1000 điểm
- Tốc độ rơi tăng theo level

### 2.4. Chức năng Hold

- Nhấn `C` hoặc `SHIFT` để lưu khối hiện tại vào ô Hold
- Có thể hoán đổi khối trong ô Hold với khối đang rơi
- Chỉ được sử dụng một lần cho mỗi khối mới
- Khối trong ô Hold sẽ mờ đi khi không thể sử dụng

---

## 3. CÔNG NGHỆ SỬ DỤNG

### 3.1. Ngôn ngữ lập trình
- **Java SE** (JDK 8 trở lên)
- Hỗ trợ Java 8+ features (Lambda, try-with-resources)

### 3.2. Framework và Thư viện
- **Java Swing** (`javax.swing.*`) - GUI Framework
- **Java AWT** (`java.awt.*`) - Graphics và Event Handling
- **Graphics2D** - Vẽ đồ họa 2D với hiệu ứng 3D
- **BufferedReader/BufferedWriter** (`java.io.*`) - File I/O

### 3.3. Design Patterns
- **Singleton Pattern** - HighScoreManager (quản lý điểm cao)
- **MVC-like Pattern** - Tách biệt Model (Board), View (GamePanel), Controller (KeyListener)

### 3.4. Công cụ phát triển
- IDE: IntelliJ IDEA, Eclipse, VS Code (tùy chọn)
- Hệ điều hành: Windows, macOS, Linux
- Version Control: Git (khuyến nghị)

---

## 4. CẤU TRÚC DỰ ÁN

```
TetrisGame/
│
├── TetrisGame.java          # Main class, khởi tạo JFrame
├── GamePanel.java           # Rendering, Event handling, UI
├── Board.java               # Game logic, collision detection
├── Tetromino.java           # Tetromino shapes và colors
├── HighScoreManager.java    # High score management
│
├── run.bat                  # Script chạy game (Windows)
├── run.sh                   # Script chạy game (Linux/macOS)
│
├── highscore.dat            # File lưu điểm cao (tự động tạo)
│
└── README.md       # Hướng dẫn 
```



---

## 5. CÁCH CÀI ĐẶT VÀ CHẠY GAME

### 5.1. Yêu cầu hệ thống

- **JDK (Java Development Kit):** Phiên bản 8 trở lên
- **RAM:** Tối thiểu 512 MB
- **Hệ điều hành:** Windows, macOS, hoặc Linux
- **Màn hình:** Độ phân giải tối thiểu 800×600 pixels

### 5.2. Cài đặt JDK

**Windows:**
1. Tải JDK từ [Oracle](https://www.oracle.com/java/technologies/downloads/) hoặc [OpenJDK](https://adoptium.net/)
2. Chạy file cài đặt và làm theo hướng dẫn
3. Thiết lập biến môi trường `JAVA_HOME` và `PATH`

**macOS:**
```bash
brew install openjdk@17
```

**Linux (Ubuntu/Debian):**
```bash
sudo apt update
sudo apt install default-jdk
```

**Kiểm tra cài đặt:**
```bash
java -version
javac -version
```

### 5.3. Chạy game bằng script (Khuyến nghị - Dễ nhất)

Dự án cung cấp sẵn các script tự động biên dịch và chạy game:

**Windows:**
1. Double-click vào file `run.bat`
2. Hoặc mở Command Prompt tại folder project và gõ:
```cmd
run.bat
```

**Linux/macOS:**
1. Mở Terminal tại folder project
2. Cấp quyền thực thi (chỉ cần làm một lần):
```bash
chmod +x run.sh
```
3. Chạy script:
```bash
./run.sh
```

### 5.4. Biên dịch và chạy thủ công

Nếu không muốn dùng script, bạn có thể biên dịch và chạy thủ công:

**Bước 1: Biên dịch các file .java**

Windows (Command Prompt):
```cmd
javac TetrisGame.java Tetromino.java Board.java GamePanel.java HighScoreManager.java
```

Linux/macOS (Terminal):
```bash
javac TetrisGame.java Tetromino.java Board.java GamePanel.java HighScoreManager.java
```

**Bước 2: Chạy game**

```bash
java TetrisGame
```



**Dự án:** Tetris Game - IT3150  
**Trường:** Đại học Bách Khoa Hà Nội (HUST)

---

