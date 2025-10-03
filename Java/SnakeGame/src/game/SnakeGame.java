package game;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class SnakeGame extends JPanel implements ActionListener, KeyListener {
	private class Tile {
		int x;
		int y;
		
		Tile(int x, int y) {
			this.x = x;
			this.y = y;
		}
	}
	
	int boardWidth;
	int boardHeight;
	int tileSize = 25;
	
	// Snake
	Tile snakeHead;
	ArrayList<Tile> snakeBody;
	
	// Food
	Tile food;
	Random random;
	
	// Game Logic
	Timer gameLoop;
	int velocityX;
	int velocityY;
	boolean gameOver = false;
	
	public SnakeGame(int boardWidth, int boardHeight) {
		this.boardWidth = boardWidth;
		this.boardHeight = boardHeight;
		setPreferredSize(new Dimension(this.boardWidth, this.boardHeight));
		setBackground(Color.black);
		addKeyListener(this);
		setFocusable(true);
		
		snakeHead = new Tile(5, 5);
		snakeBody = new ArrayList<Tile>();
		
		food = new Tile(10, 10);
		random = new Random();
		placeFood();
		
		velocityX = 0;
		velocityY = 0;
		
		gameLoop = new Timer(100, this);
		gameLoop.start();
	}
	
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		draw(g);
	}
	
	public void draw(Graphics g) {
		// Grid
		for(int i = 0; i < boardWidth / tileSize; i++) {
			g.drawLine(i*tileSize, 0, i*tileSize, boardHeight);
			g.drawLine(0, i*tileSize, boardWidth, i*tileSize);
		}
		
		// Food
		g.setColor(Color.red);
		g.fill3DRect(food.x * tileSize, food.y * tileSize, tileSize, tileSize, true);
		
		// Snake Head
		g.setColor(Color.green);
		g.fill3DRect(snakeHead.x * tileSize, snakeHead.y * tileSize, tileSize, tileSize, true);
		
		// Snake Body
		for(int i = 0; i < snakeBody.size(); i++) {
			Tile snakePart = snakeBody.get(i);
			g.fill3DRect(snakePart.x * tileSize, snakePart.y * tileSize, tileSize, tileSize, true);
		}
		
		// Score
		g.setFont(new Font("Arial", Font.PLAIN, 16));
		if(gameOver) {
			g.setColor(Color.red);
			g.drawString("Game Over: " + String.valueOf(snakeBody.size()), tileSize - 16, tileSize);
		} else {
			g.drawString("Score: " + String.valueOf(snakeBody.size()), tileSize - 16, tileSize);
		}
	}
	
	public void placeFood() {
		food.x = random.nextInt(boardWidth / tileSize); // 600 / 25 = 24
		food.y = random.nextInt(boardHeight / tileSize);
	}
	
	public boolean collision(Tile tile1, Tile tile2) {
		return tile1.x == tile2.x && tile1.y == tile2.y;
	}
	
	public void move() {
		// Saving head old position
		int prevX = snakeHead.x;
		int prevY = snakeHead.y;
		
		// Head movement
		snakeHead.x += velocityX;
		snakeHead.y += velocityY;
		
		// Body Movement from Rear to Front
		for (int i = snakeBody.size() - 1; i > 0; i--) {
			snakeBody.get(i).x = snakeBody.get(i - 1).x;
			snakeBody.get(i).y = snakeBody.get(i - 1).y;
		}
		
		// First Part following the head
		if (snakeBody.size() > 0) {
			snakeBody.get(0).x = prevX;
			snakeBody.get(0).y = prevY;
        }
		
		// Is Eating the food
		if (collision(snakeHead, food)) {
			// Adding new tile
			Tile lastPart = snakeBody.size() > 0 ? snakeBody.get(snakeBody.size() - 1) : new Tile(prevX, prevY);
			snakeBody.add(new Tile(lastPart.x, lastPart.y));
			placeFood();
		}
		
		// Game Over Conditions
		for(int i = 0; i < snakeBody.size(); i++) {
			Tile snakePart = snakeBody.get(i);
			
			// collide with the snake head
			if(collision(snakeHead, snakePart)) {
				gameOver = true;
			}
		}
		
		if (snakeHead.x * tileSize < 0 || snakeHead.x * tileSize > boardWidth || 
			snakeHead.y * tileSize < 0 || snakeHead.y * tileSize > boardHeight) {
			gameOver = true;
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub
		move();
		repaint();
		if(gameOver) {
			gameLoop.stop();
		}
	}
	
	@Override
	public void keyPressed(KeyEvent e) {
		// TODO Auto-generated method stub
		if(e.getKeyCode() == KeyEvent.VK_UP && velocityY != 1) {
			velocityX = 0;
			velocityY = -1;
		}
		else if (e.getKeyCode() == KeyEvent.VK_DOWN && velocityY != -1) {
			velocityX = 0;
			velocityY = 1;
		}
		else if (e.getKeyCode() == KeyEvent.VK_LEFT && velocityX != 1) {
			velocityX = -1;
			velocityY = 0;
		}
		else if(e.getKeyCode() == KeyEvent.VK_RIGHT && velocityX != -1) {
			velocityX = 1;
			velocityY = 0;
		}
	}

	@Override
	public void keyTyped(KeyEvent e) {
		// TODO Auto-generated method stub
		
	}
	
	@Override
	public void keyReleased(KeyEvent e) {
		// TODO Auto-generated method stub
		
	}
}
