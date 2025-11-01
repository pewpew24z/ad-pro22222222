package se233.project2.model.item;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Bullet extends Pane {
    private ImageView imageView;
    private Circle fallbackCircle;
    private double x, y;
    private double speedX;
    private double speedY = 0;
    private boolean active = true;
    private boolean isPlayerBullet;
    private boolean useGravity = false; // Boss bullets ใช้ gravity

    private static final double SPEED = 10;
    private static final double GRAVITY = 0.5; // แรงโน้มถ่วง
    private static final int BULLET_SIZE = 24; // เดิม 10, เพิ่มเป็น 24 (ใหญ่ขึ้น 2.4 เท่า)

    /**
     * Constructor
     */
    public Bullet(Image sprite, double x, double y, boolean movingRight, boolean isPlayerBullet) {
        this.x = x;
        this.y = y;
        this.isPlayerBullet = isPlayerBullet;
        this.speedX = movingRight ? SPEED : -SPEED;
        this.useGravity = !isPlayerBullet; // Boss bullets ใช้ gravity

        // ลองใช้ sprite ก่อน
        if (sprite != null) {
            try {
                imageView = new ImageView(sprite);
                imageView.setFitWidth(BULLET_SIZE);
                imageView.setFitHeight(BULLET_SIZE);
                imageView.setPreserveRatio(true);
                imageView.setSmooth(false); // ปิด smoothing สำหรับ pixel art
                this.getChildren().add(imageView);
            } catch (Exception e) {
                System.err.println("Failed to create bullet sprite: " + e.getMessage());
                createFallbackCircle();
            }
        } else {
            createFallbackCircle();
        }

        this.setTranslateX(x);
        this.setTranslateY(y);
    }

    private void createFallbackCircle() {
        fallbackCircle = new Circle(BULLET_SIZE / 2);
        fallbackCircle.setFill(isPlayerBullet ? Color.YELLOW : Color.ORANGE);
        this.getChildren().clear();
        this.getChildren().add(fallbackCircle);
    }

    /**
     * Update bullet position
     */
    public void update() {
        x += speedX;

        // ถ้าเป็นกระสุน boss → ใช้ gravity (โพรเจกไทล์)
        if (useGravity) {
            speedY += GRAVITY;
            y += speedY;
        } else {
            y += speedY; // กระสุน player ยิงตรง
        }

        this.setTranslateX(x);
        this.setTranslateY(y);

        // ถ้ากระสุนออกนอกจอ → inactive
        if (x < -50 || x > 1330 || y < -50 || y > 770) {
            active = false;
        }
    }

    /**
     * เช็คว่ากระสุนชนพื้นหรือไม่
     */
    public boolean checkGroundCollision(int groundY) {
        return y >= groundY;
    }

    // Setters
    public void setVerticalSpeed(double speedY) {
        this.speedY = speedY;
    }

    public void setHorizontalSpeed(double speedX) {
        this.speedX = speedX;
    }

    public void deactivate() {
        this.active = false;
    }

    // Getters
    public boolean isActive() {
        return active;
    }

    public boolean isPlayerBullet() {
        return isPlayerBullet;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getCenterX() {
        return x + BULLET_SIZE / 2;
    }

    public double getCenterY() {
        return y + BULLET_SIZE / 2;
    }

    public int getSize() {
        return BULLET_SIZE;
    }

}