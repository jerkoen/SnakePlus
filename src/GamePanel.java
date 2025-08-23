import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import java.util.Random;

import javax.swing.Timer;
import javax.swing.JPanel;

public class GamePanel extends JPanel implements ActionListener{
    
    static final int screenWidth = 600;
    static final int screenHeight = 600;
    static final int unitSize = 25;
    static final int gameUnits = (screenWidth * screenHeight) / unitSize;
    static final int delay = 75;

    //player snake variables
    final int x[] = new int[gameUnits]; //holds all x-coordinates of snake
    final int y[] = new int[gameUnits]; //holds all y-coordinates of snake
    int bodyParts = 3; //starting size of snake
    int applesEaten = 0;
    char direction = 'R'; //starting direction

    int appleX;
    int appleY;

    boolean running = false;
    Timer timer;
    Random random;

    GamePanel(){
        random = new Random();
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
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
        //reset player snake variables
        for(int i=0; i < gameUnits; i++){
            x[i] = 0;
            y[i] = 0;
        }
        bodyParts = 3;
        applesEaten = 0;
        direction = 'R';
        startGame();
        
    }

    public void paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g){
        if(running){
            //draw apple
            g.setColor(Color.RED);
            g.fillRect(appleX, appleY, unitSize, unitSize);

            //draw player snake
            for(int i=0; i < bodyParts; i++){
                if(i == 0){
                    g.setColor(Color.green);
                    g.fillRect(x[i], y[i], unitSize, unitSize);
                }else{
                    g.setColor(new Color(45, 180, 0));
                    g.fillRect(x[i], y[i], unitSize, unitSize);
                }
            }
            
            //draw current score
            g.setColor(Color.yellow);
            g.setFont(new Font("Comic Sans", Font.BOLD, 40));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("Score: " + applesEaten, (screenWidth - metrics.stringWidth("Score: " + applesEaten)) / 2, 
                                       g.getFont().getSize());
        }else{
            gameOver(g);
        }
    }

    public void move(){
        for(int i=bodyParts; i > 0; i--){ //shifts each body part by one
            x[i] = x[i - 1];
            y[i] = y[i - 1];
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

    public void newApple(){
        appleX = random.nextInt((int)(screenWidth / unitSize)) * unitSize;
        appleY = random.nextInt((int)(screenHeight / unitSize)) * unitSize;
    }

    public void checkApple(){
        if(x[0] == appleX && y[0] == appleY){
            applesEaten++;
            bodyParts++;
            newApple();
        }
    }

    //for player snake
    public void checkCollisions(){
        //checks if head collides with body
        for(int i=bodyParts; i > 0; i--){
            if(x[0] == x[i] && y[0] == y[i]){
                running = false;
            }
        }
        //checks if head collides with any border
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

        if(!running){
            timer.stop();
        }
    }

    public void gameOver(Graphics g){
        g.setColor(Color.yellow);
        g.setFont(new Font("Ink Free", Font.BOLD, 75));
        FontMetrics metrics = getFontMetrics(g.getFont());
        g.drawString("Game Over", (screenWidth - metrics.stringWidth("Game Over")) / 2, 
                                       screenHeight / 2);

        g.setColor(Color.yellow);
        g.setFont(new Font("Comic Sans", Font.BOLD, 40));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        g.drawString("Score: " + applesEaten, (screenWidth - metrics2.stringWidth("Score: " + applesEaten)) / 2, 
                                       g.getFont().getSize());
    }

    @Override
    public void actionPerformed(ActionEvent e){
        if(running){
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter{
        @Override
        public void keyPressed(KeyEvent e){
            switch(e.getKeyCode()){
                case KeyEvent.VK_LEFT:
                    if(direction != 'R'){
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
                case KeyEvent.VK_SPACE:
                    if(!running){
                        restartGame();
                    }    
                    break;
            }
        }
    }
}
