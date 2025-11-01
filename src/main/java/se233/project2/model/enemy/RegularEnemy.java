package se233.project2.model.enemy;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import se233.project2.model.item.Bullet;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RegularEnemy extends Pane {
    private ImageView sprite;
    private Circle fallbackCircle;
    private Image bulletSprite;

    private double x, y;
    private double width, height;
    private int health;
    private int maxHealth;
    private boolean alive = true;

    // Movement
    private double velocityX;
    private double velocityY;
    private double minX, maxX, minY, maxY;
    private Random random;

    // Shooting
    private List<Bullet> bullets;
    private long lastShoot = 0;
    private long shootInterval = 1_500_000_000; // 1.5 seconds

    private static final double MOVE_SPEED = 2.0;
    private static final int ENEMY_SIZE = 40;

    public RegularEnemy(Image enemySprite, Image bulletSprite, double x, double y,
                        double minX, double maxX, double minY, double maxY, int maxHealth) {
        this.x = x;
        this.y = y;
        this.width = ENEMY_SIZE;
        this.height = ENEMY_SIZE;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.bulletSprite = bulletSprite;
        this.bullets = new ArrayList<>();
        this.random = new Random();

        // Movement bounds
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;

        // Random initial velocity
        this.velocityX = (random.nextBoolean() ? 1 : -1) * MOVE_SPEED;
        this.velocityY = (random.nextBoolean() ? 1 : -1) * (MOVE_SPEED * 0.5);

        // Setup sprite
        if (enemySprite != null) {
            sprite = new ImageView(enemySprite);
            sprite.setFitWidth(width);
            sprite.setFitHeight(height);
            sprite.setPreserveRatio(true);
            sprite.setSmooth(false);
            this.getChildren().add(sprite);
        } else {
            fallbackCircle = new Circle(width / 2, Color.RED);
            this.getChildren().add(fallbackCircle);
        }

        this.setTranslateX(x);
        this.setTranslateY(y);
    }

    public void update(long now) {
        if (!alive) return;

        // Random floating movement
        x += velocityX;
        y += velocityY;

        // Bounce off boundaries with random direction change
        if (x <= minX || x >= maxX - width) {
            velocityX = -velocityX;
            // Add some randomness
            velocityY += (random.nextDouble() - 0.5) * 0.5;
        }

        if (y <= minY || y >= maxY - height) {
            velocityY = -velocityY;
            // Add some randomness
            velocityX += (random.nextDouble() - 0.5) * 0.5;
        }

        // Clamp velocities
        velocityX = Math.max(-MOVE_SPEED, Math.min(MOVE_SPEED, velocityX));
        velocityY = Math.max(-MOVE_SPEED * 0.5, Math.min(MOVE_SPEED * 0.5, velocityY));

        // Update position
        this.setTranslateX(x);
        this.setTranslateY(y);

        // Random shooting (vertical down)
        if (now - lastShoot > shootInterval) {
            shoot();
            lastShoot = now;
            // Randomize next shoot interval (1-2.5 seconds)
            shootInterval = 1_000_000_000L + random.nextInt(1_500_000_000);
        }

        // Update bullets
        List<Bullet> toRemove = new ArrayList<>();
        for (Bullet bullet : bullets) {
            bullet.update();
            if (!bullet.isActive()) {
                toRemove.add(bullet);
            }
        }
        bullets.removeAll(toRemove);
    }

    private void shoot() {
        // Shoot straight down (no angle)
        double bulletX = x + width / 2;
        double bulletY = y + height;

        Bullet bullet = new Bullet(
                bulletSprite,
                bulletX,
                bulletY,
                false,  // not moving right (moving down)
                false   // enemy bullet
        );

        // Set downward velocity
        bullet.setVerticalSpeed(5); // Move down at speed 5

        bullets.add(bullet);
    }

    public void takeDamage(int damage) {
        if (!alive) return;

        health -= damage;
        if (health <= 0) {
            health = 0;
            alive = false;
            this.setVisible(false);
        }
    }

    public boolean checkBulletCollision(Bullet bullet) {
        if (!alive || !bullet.isPlayerBullet()) return false;

        double bx = bullet.getCenterX();
        double by = bullet.getCenterY();

        boolean hit = bx >= x && bx <= x + width &&
                by >= y && by <= y + height;

        if (hit) {
            takeDamage(1);
            bullet.deactivate();
            return true;
        }
        return false;
    }

    public boolean checkPlayerCollision(double playerX, double playerY, double playerWidth, double playerHeight) {
        if (!alive) return false;

        return x < playerX + playerWidth &&
                x + width > playerX &&
                y < playerY + playerHeight &&
                y + height > playerY;
    }

    // Getters
    public boolean isAlive() { return alive; }
    public List<Bullet> getBullets() { return bullets; }
    public void removeBullet(Bullet bullet) { bullets.remove(bullet); }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getEnemyWidth() { return width; }
    public double getEnemyHeight() { return height; }
    public int getHealth() { return health; }
}