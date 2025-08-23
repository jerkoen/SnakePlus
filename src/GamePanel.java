import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import java.util.Random;

import javax.swing.Timer;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

public class GamePanel extends JPanel implements ActionListener {
    static final int screenWidth = 600;
    static final int screenHeight = 600;
    static final int unitSize = 25;
    static final int gameUnits = (screenWidth * screenHeight)/unitSize;
    static final int delay = 75;

    //player snake variables
    final int x[] = new int[gameUnits]; //holds all x coordinates of snake
    final int y[] = new int[gameUnits]; //holds all y coordinates of snake
    int bodyParts = 3; //starting size of snake
    int applesEaten = 0; //to display score
    char direction = 'R'; //snake begins by going right
    Image playerSnakeHead;

    //enemy snake variables
    final int enemyX[] = new int[gameUnits];
    final int enemyY[] = new int[gameUnits];
    int enemyBodyParts = 3;
    char enemyDirection = 'L';
    boolean enemyAlive = true;
    Image enemySnakeHead;

    int appleX;
    int appleY;

    boolean running = false;
    Timer timer;
    Random random;
    Image snakeBackground;

    GamePanel(){
        random = new Random();
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.black);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        playerSnakeHead = new ImageIcon(getClass().getResource("/images/playerSnakeHead.png")).getImage();
        enemySnakeHead = new ImageIcon(getClass().getResource("/images/enemySnakeHead.png")).getImage();
        snakeBackground = new ImageIcon(getClass().getResource("/images/snakeBackground.png")).getImage();
        startGame();
    }

    public void startGame(){
        if(timer != null){
            timer.stop();
        }

        newApple();
        running = true;
        timer = new Timer(delay, this);
        timer.start();

        repaint();
    }

    public void restartGame(){
        for(int i=0; i<gameUnits; i++){
            x[i] = 0;
            y[i] = 0;
        }

        bodyParts = 3;
        applesEaten = 0;
        direction = 'R';
        respawnEnemy();
        startGame();
    }

    public void paintComponent(Graphics g){
        super.paintComponent(g);
        if(snakeBackground != null){
            g.drawImage(snakeBackground, 0, 0, getWidth(), getHeight(), this);
        }
        draw(g);
    }

    public void draw(Graphics g){
        if(running){
            g.setColor(Color.red);
            g.fillRect(appleX, appleY, unitSize, unitSize);

            for(int i=0; i<bodyParts; i++){
                if(i == 0){//head of the snake
                    g.drawImage(playerSnakeHead, x[0], y[0], unitSize, unitSize, this);
                }else{
                    g.setColor(new Color(181,230,29));
                    g.fillRect(x[i], y[i], unitSize, unitSize);
                }
            }

            if (enemyAlive) {
                for (int i = 0; i < enemyBodyParts; i++) {
                    if (i == 0) {
                        g.drawImage(enemySnakeHead, enemyX[0], enemyY[0], unitSize, unitSize, this);// head
                    } else {
                        g.setColor(new Color(244, 187, 41)); // body
                        g.fillRect(enemyX[i], enemyY[i], unitSize, unitSize);
                    }
                }
            }

            g.setColor(Color.yellow);
            g.setFont(new Font("Comic Sans", Font.BOLD, 40));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("Score: "+applesEaten, (screenWidth - metrics.stringWidth("Score: "+applesEaten))/2, 
                                                 g.getFont().getSize());

        }else{
            gameOver(g);
        }
    }

    public void newApple(){
        boolean underSnake;

        //makes sure apple doesn't spawn under any snake
        do{
            underSnake = false;
            appleX = random.nextInt((int)(screenWidth/unitSize)) * unitSize;
            appleY = random.nextInt((int)(screenHeight/unitSize)) * unitSize;

            for(int i=0; i<bodyParts; i++){
                if(x[i] == appleX && y[i] == appleY && enemyX[i] == appleX && enemyY[i] == appleY){
                    underSnake = true;
                    break;
                }
            }

            if (!underSnake) {
                for (int i = 0; i < enemyBodyParts; i++) {
                    if (enemyX[i] == appleX && enemyY[i] == appleY) {
                        underSnake = true;
                        break;
                    }
                }
            }
        }while(underSnake);
    }

    public void move(){
        for(int i=bodyParts; i>0; i--){
            x[i] = x[i-1];
            y[i] = y[i-1];
        }

        switch(direction){
            case 'U':
                y[0] = y[0] - unitSize;
                break;
            case 'D':
                y[0] = y[0] + unitSize;
                break;
            case 'L':
                x[0] = x[0] - unitSize;
                break;
            case 'R':
                x[0] = x[0] + unitSize;
                break;
        }
    }

    public void moveEnemy(){
        if(!enemyAlive){
            return;
        }

        //moves body
        for(int i = enemyBodyParts; i>0; i--){
            enemyX[i] = enemyX[i-1];
            enemyY[i] = enemyY[i-1];
        }

        //picks best direction (safe + nearest to apple)
        chooseEnemyDirection();

        //moves head in selected direction
        switch (enemyDirection) {
            case 'U':
                enemyY[0] -= unitSize;
                break;
            case 'D':
                enemyY[0] += unitSize;
                break;
            case 'L':
                enemyX[0] -= unitSize;
                break;
            case 'R':
                enemyX[0] += unitSize;
                break;
        }
    }

    public boolean isDirectionSafe(char dir, int headX, int headY){
        int nextX = headX;
        int nextY = headY;

        switch(dir){
            case 'U':
                nextY -= unitSize;
                break;
            case 'D':
                nextY += unitSize;
                break;
            case 'L':
                nextX -= unitSize;
                break;
            case 'R':
                nextX += unitSize;
                break;
        }

        //checks if collides with wall
        if (nextX < 0 || nextX >= screenWidth || nextY < 0 || nextY >= screenHeight) {
            return false;
        }

        //checks if collides with player snake
        for (int i = 0; i < bodyParts; i++) {
            if (x[i] == nextX && y[i] == nextY) {
                return false;
            }
        }

        // checks if collides with self 
        for (int i = 0; i < enemyBodyParts; i++) {
            if (enemyX[i] == nextX && enemyY[i] == nextY) {
                return false;
            }
        }

        return true;
    }

    public void chooseEnemyDirection(){
        int headX = enemyX[0];
        int headY = enemyY[0];

        char[] directions = {'U', 'D', 'L', 'R'};
        int bestDistance = Integer.MAX_VALUE;
        char bestDirection = enemyDirection; 

        for(char dir : directions){
            if(isDirectionSafe(dir, headX, headY)){
                int nextX = headX;
                int nextY = headY;

                switch(dir){
                    case 'U':
                        nextY -= unitSize;
                        break;
                    case 'D':
                        nextY += unitSize;
                        break;
                    case 'L':
                        nextX -= unitSize;
                        break;
                    case 'R':
                        nextX += unitSize;
                        break;
                }

                int distance = Math.abs(appleX - nextX) + Math.abs(appleY - nextY);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    bestDirection = dir;
                } 
            }
        }
        
        if (bestDistance == Integer.MAX_VALUE) {
            enemyAlive = false;
        } else {
            enemyDirection = bestDirection;
        }
    }

    public void checkApple(){
        if(x[0] == appleX && y[0] == appleY){
            bodyParts++;
            applesEaten++;
            newApple();
        }
    }

    public void checkEnemyApple(){
        if(enemyX[0] == appleX && enemyY[0] == appleY){
            enemyBodyParts++;
            newApple();
        }
    }

    public void checkCollisions(){
        for(int i=bodyParts; i>0; i--){
            if((x[0] == x[i]) && (y[0] == y[i])){//means head collided with body
                running = false;
            }
        }

        //checks if head touches any borders
        if(x[0] < 0){
            running = false;
        }
        if(x[0] > screenWidth){
            running = false;
        }
        if(y[0] < 0){
            running = false;
        }
        if(y[0] > screenHeight){
            running = false;
        }
         
        //checks if collided with enemy body
        for(int i=0; i<enemyBodyParts; i++){
            if(x[0] == enemyX[i] && y[0] == enemyY[i]){
                running = false;
            }
        }

        if(!running){
            timer.stop();
        }
    }

    public void checkEnemyCollisions(){
        for(int i=bodyParts; i>0; i--){//checks if self collide
            if((enemyX[0] == enemyX[i]) && (enemyY[0] == enemyY[i])){
               enemyAlive = false;
            }
        }

        //checks if head touches any borders
        if(enemyX[0] < 0){
            enemyAlive = false;
        }
        if(enemyX[0] > screenWidth){
            enemyAlive = false;
        }
        if(enemyY[0] < 0){
            enemyAlive = false;
        }
        if(enemyY[0] > screenHeight){
            enemyAlive = false;
        }

        //checks if collided with player body
        for (int i = 1; i < enemyBodyParts; i++) {
            if (enemyX[0] == enemyX[i] && enemyY[0] == enemyY[i]) {
                enemyAlive = false;
            }
        }
    }

    public void respawnEnemy(){
        enemyBodyParts = 3;
        enemyDirection = 'L';
        enemyAlive = true;
    
        // place enemy snake far from the apple or randomly
        enemyX[0] = screenWidth - 100;
        enemyY[0] = screenHeight - 100;
        //sets succeeding bodyparts behind head horizontally
        for (int i = 1; i < enemyBodyParts; i++) {
            if(i < enemyBodyParts){
                enemyX[i] = enemyX[0] + (i * unitSize);
                enemyY[i] = enemyY[0];
            }else{
                enemyX[i] = - unitSize;
                enemyY[i] = -unitSize;
            }
        }
    }


    public void gameOver(Graphics g){
        g.setColor(Color.yellow);
        g.setFont(new Font("Comic Sans", Font.BOLD, 40));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        g.drawString("Score: "+applesEaten, (screenWidth - metrics1.stringWidth("Score: "+applesEaten))/2, 
                                                 g.getFont().getSize());

        g.setColor(Color.yellow);
        g.setFont(new Font("Comic Sans", Font.BOLD, 75));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        g.drawString("Game Over", (screenWidth - metrics2.stringWidth("GameOver"))/2, screenHeight/2);
    }

    @Override
    public void actionPerformed(ActionEvent e){
        if(running){
            move();
            checkApple();
            checkCollisions();

            if (enemyAlive) {
                moveEnemy();
                checkEnemyApple();
                checkEnemyCollisions();
            } else {
                respawnEnemy(); // respawn if dead
            }
        }
        
        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter{
        @Override
        public void keyPressed(KeyEvent e){
            switch(e.getKeyCode()){
                case KeyEvent.VK_LEFT:
                    if(direction != 'R'){//snake can only make 90 degree turns
                        direction = 'L';
                    }
                    break;
                case KeyEvent.VK_RIGHT:
                    if(direction != 'L'){
                        direction = 'R';
                    }
                    break;
                case KeyEvent.VK_UP:
                    if(direction != 'D'){
                        direction = 'U';
                    }
                    break;
                case KeyEvent.VK_DOWN:
                    if(direction != 'U'){
                        direction = 'D';
                    }
                    break;
                case KeyEvent.VK_SPACE: //press space to restart game
                    if(!running){
                        restartGame();
                    }
            }
        }
    }
}   