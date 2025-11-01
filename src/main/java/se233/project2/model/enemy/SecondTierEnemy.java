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

public class SecondTierEnemy extends Pane {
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
    private long shootInterval = 1_200_000_000; // 1.2 seconds (faster than regular)

    private static final double MOVE_SPEED = 2.5; // Slightly faster
    private static final int ENEMY_SIZE = 50; // Slightly bigger

    public SecondTierEnemy(Image enemySprite, Image bulletSprite, double x, double y,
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
            fallbackCircle = new Circle(width / 2, Color.DARKRED);
            this.getChildren().add(fallbackCircle);
        }

        this.setTranslateX(x);
        this.setTranslateY(y);
    }

    public void update(long now) {
        if (!alive) return;

        // Random floating movement (more erratic than regular enemy)
        x += velocityX;
        y += velocityY;

        // Bounce off boundaries with random direction change
        if (x <= minX || x >= maxX - width) {
            velocityX = -velocityX;
            // Add more randomness
            velocityY += (random.nextDouble() - 0.5);
        }

        if (y <= minY || y >= maxY - height) {
            velocityY = -velocityY;
            // Add more randomness
            velocityX += (random.nextDouble() - 0.5);
        }

        // Clamp velocities
        velocityX = Math.max(-MOVE_SPEED, Math.min(MOVE_SPEED, velocityX));
        velocityY = Math.max(-MOVE_SPEED * 0.5, Math.min(MOVE_SPEED * 0.5, velocityY));

        // Update position
        this.setTranslateX(x);
        this.setTranslateY(y);

        // Random shooting (vertical and angled)
        if (now - lastShoot > shootInterval) {
            shootPattern();
            lastShoot = now;
            // Randomize next shoot interval (0.8-2 seconds)
            shootInterval = 800_000_000L + random.nextInt(1_200_000_000);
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

    private void shootPattern() {
        int pattern = random.nextInt(3); // 0, 1, or 2

        switch (pattern) {
            case 0:
                // Shoot straight down
                shootStraightDown();
                break;

            case 1:
                // Shoot at angle (single bullet)
                shootAngled();
                break;

            case 2:
                // Shoot spread (3 bullets: straight + 2 angled)
                shootSpread();
                break;
        }
    }

    private void shootStraightDown() {
        double bulletX = x + width / 2;
        double bulletY = y + height;

        Bullet bullet = new Bullet(
                bulletSprite,
                bulletX,
                bulletY,
                false,
                false
        );

        bullet.setVerticalSpeed(6); // Faster than regular enemy
        bullets.add(bullet);
    }

    private void shootAngled() {
        double bulletX = x + width / 2;
        double bulletY = y + height;

        // Random angle between -45 to +45 degrees
        // Convert to radians: -PI/4 to +PI/4
        double angle = (random.nextDouble() - 0.5) * Math.PI / 2; // -45 to +45 degrees

        Bullet bullet = new Bullet(
                bulletSprite,
                bulletX,
                bulletY,
                false,
                false
        );

        // Calculate velocity components
        double speed = 6;
        double vx = speed * Math.sin(angle);  // horizontal component
        double vy = speed * Math.cos(angle);  // vertical component (always positive = down)

        // Set custom velocities (need to add method to Bullet class)
        bullet.setVerticalSpeed(vy);
        bullet.setHorizontalSpeed(vx);

        bullets.add(bullet);
    }

    private void shootSpread() {
        double bulletX = x + width / 2;
        double bulletY = y + height;

        // Center bullet (straight down)
        Bullet center = new Bullet(bulletSprite, bulletX, bulletY, false, false);
        center.setVerticalSpeed(6);
        bullets.add(center);

        // Left angled bullet (-30 degrees)
        Bullet left = new Bullet(bulletSprite, bulletX, bulletY, false, false);
        double angleLeft = -Math.PI / 6; // -30 degrees
        double speed = 6;
        left.setHorizontalSpeed(speed * Math.sin(angleLeft));
        left.setVerticalSpeed(speed * Math.cos(angleLeft));
        bullets.add(left);

        // Right angled bullet (+30 degrees)
        Bullet right = new Bullet(bulletSprite, bulletX, bulletY, false, false);
        double angleRight = Math.PI / 6; // +30 degrees
        right.setHorizontalSpeed(speed * Math.sin(angleRight));
        right.setVerticalSpeed(speed * Math.cos(angleRight));
        bullets.add(right);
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