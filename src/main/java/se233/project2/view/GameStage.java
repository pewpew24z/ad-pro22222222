package se233.project2.view;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import se233.project2.controller.Updatable;
import se233.project2.model.GameCharacter;
import se233.project2.model.Keys;
import se233.project2.model.Platform;
import se233.project2.model.item.Bullet;
import se233.project2.model.boss.WallBoss;
import se233.project2.model.effect.Explosion;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GameStage extends Pane implements Updatable {
    public static final int WIDTH = 1280;
    public static final int HEIGHT = 720;
    public static final int GROUND_Y = 668;

    private ImageView backgroundImageView;
    private GameCharacter player;
    private Keys keys;
    private Score scoreLabel;
    private Text livesLabel;
    private Text stageLabel;

    private List<Bullet> playerBullets;
    private List<Platform> platforms;
    private WallBoss wallBoss;
    private List<Explosion> explosions;

    // Sprites
    private Image playerBulletSprite;
    private Image bossBulletSprite;
    private Image explosionSprite;
    private Image wallBossNormalSprite;
    private Image wallBossDeadSprite;

    private long lastShoot = 0;
    private final long SHOOT_DELAY = 200_000_000; // 200ms

    private int playerLives = 3;
    private int currentStage = 1;
    private boolean gameOver = false;
    private boolean stageCleared = false;
    private boolean bossDeathTriggered = false;
    private int stageClearDelay = 0;
    private final int STAGE_CLEAR_WAIT = 180; // 3 seconds at 60fps

    public GameStage() {
        this.setPrefWidth(WIDTH);
        this.setPrefHeight(HEIGHT);

        // Load all sprites
        playerBulletSprite = loadImage("item/bullet-player.png");
        bossBulletSprite = loadImage("boss/boss1/bullet-wall.png");
        explosionSprite = loadImage("effect/Boom.png");
        //wallBossNormalSprite = loadImage("boss/boss1/bullet-wall.png");
        wallBossDeadSprite = loadImage("effect/Boom_removebg.png");

        // Initialize collections
        keys = new Keys();
        playerBullets = new ArrayList<>();
        platforms = new ArrayList<>();
        explosions = new ArrayList<>();

        // Load stage 1
        loadStage(1);

        // Key listeners
        this.setOnKeyPressed(event -> keys.update(event.getCode(), true));
        this.setOnKeyReleased(event -> keys.update(event.getCode(), false));
        this.setFocusTraversable(true);
    }

    private void loadStage(int stage) {
        // Clear previous stage
        this.getChildren().clear();
        playerBullets.clear();
        platforms.clear();
        explosions.clear();
        wallBoss = null;
        bossDeathTriggered = false;
        stageCleared = false;
        stageClearDelay = 0;

        currentStage = stage;

        // Load background
        String bgPath = "stage/Stage" + stage + ".png";
        Image backgroundImage = loadImage(bgPath);
        if (backgroundImage != null) {
            backgroundImageView = new ImageView(backgroundImage);
            backgroundImageView.setFitWidth(WIDTH);
            backgroundImageView.setFitHeight(HEIGHT);
            backgroundImageView.setPreserveRatio(false);
            this.getChildren().add(backgroundImageView);
        } else {
            Rectangle bg = new Rectangle(WIDTH, HEIGHT, Color.SKYBLUE);
            this.getChildren().add(bg);
        }

        // Create platforms
        createPlatformsForStage(stage);

        // Create or reset player
        if (player == null) {
            player = new GameCharacter(100, 100);
            scoreLabel = new Score(20, 20);
        } else {
            this.getChildren().remove(player);
            player = new GameCharacter(100, 100);
        }

        // Create boss
        createBossForStage(stage);

        // UI Labels
        livesLabel = new Text("Lives: " + playerLives);
        livesLabel.setFont(Font.font("Arial", 24));
        livesLabel.setFill(Color.WHITE);
        livesLabel.setTranslateX(WIDTH - 150);
        livesLabel.setTranslateY(40);

        stageLabel = new Text("STAGE " + currentStage);
        stageLabel.setFont(Font.font("Arial", 32));
        stageLabel.setFill(Color.YELLOW);
        stageLabel.setTranslateX(WIDTH / 2 - 80);
        stageLabel.setTranslateY(50);

        // Add all to pane
        this.getChildren().addAll(player, scoreLabel, livesLabel, stageLabel);
        if (wallBoss != null) {
            this.getChildren().add(wallBoss);
        }
    }

    private void createPlatformsForStage(int stage) {
        if (stage == 1) {
            platforms.add(new Platform(0, 260, 352, 96));
            platforms.add(new Platform(364, 408, 176, 60));
            platforms.add(new Platform(0, 488, 360, 96));
            platforms.add(new Platform(544, 516, 168, 96));
            platforms.add(new Platform(712, 552, 568, 116));
            platforms.add(new Platform(360, 556, 184, 104));

            // กันตก
            platforms.add(new Platform(-100, 670, WIDTH + 200, 100));

        } else if (stage == 2) {
            // Stage 2 platforms (ปรับตามรูป Stage2.png)
            platforms.add(new Platform(0, 300, 400, 80));
            platforms.add(new Platform(500, 400, 300, 80));
            platforms.add(new Platform(0, 600, 1280, 120));
        }
        // เพิ่ม stage 3 ต่อ...
    }

    private void createBossForStage(int stage) {
        if (stage == 1) {
            // Wall Boss (Stage 1)
            wallBoss = new WallBoss(
                    1050,  // x
                    200,   // y
                    180,   // width
                    400,   // height
                    30,    // maxHealth
                    wallBossNormalSprite,
                    wallBossDeadSprite,
                    bossBulletSprite
            );
        } else if (stage == 2) {
            // Boss 2 (Java Boss - ใช้รูปที่มีอยู่)
            Image javaBossNormal = loadImage("boss/boss2/java-boss.png");
            Image javaBossDead = loadImage("effect/Boom_removebg.png");

            wallBoss = new WallBoss(
                    1000,
                    250,
                    200,
                    300,
                    50,  // HP สูงกว่า
                    javaBossNormal,
                    javaBossDead,
                    bossBulletSprite
            );
        }
        // เพิ่ม boss 3 ต่อ...
    }

    public void update(long now) {
        if (gameOver) {
            showGameOver();
            return;
        }

        // Check if stage cleared and waiting
        if (stageCleared) {
            stageClearDelay--;
            if (stageClearDelay <= 0) {
                // Go to next stage
                if (currentStage < 3) {
                    loadStage(currentStage + 1);
                } else {
                    // Game completed!
                    showGameCompleted();
                }
            }
            return;
        }

        // Update player
        player.update(keys, platforms);

        // Player shooting
        if (player.isShooting() && now - lastShoot > SHOOT_DELAY) {
            shootPlayerBullet();
            lastShoot = now;
        }

        // Update player bullets
        Iterator<Bullet> bulletIt = playerBullets.iterator();
        while (bulletIt.hasNext()) {
            Bullet b = bulletIt.next();
            b.update();

            // Check collision with boss
            if (wallBoss != null && wallBoss.isAlive()) {
                if (wallBoss.checkBulletCollision(b)) {
                    scoreLabel.addScore(1);
                    createExplosion(b.getX(), b.getY());
                    bulletIt.remove();
                    this.getChildren().remove(b);
                    continue;
                }
            }

            // Remove inactive bullets
            if (!b.isActive()) {
                bulletIt.remove();
                this.getChildren().remove(b);
            }
        }

        // Update boss
        if (wallBoss != null && wallBoss.isAlive()) {
            wallBoss.update(now);

            // Update boss bullets
            for (Bullet bossBullet : wallBoss.getBossBullets()) {
                if (!this.getChildren().contains(bossBullet)) {
                    this.getChildren().add(bossBullet);
                }

                // Check ground collision
                if (bossBullet.checkGroundCollision(GROUND_Y)) {
                    createExplosion(bossBullet.getX(), bossBullet.getY());
                    bossBullet.deactivate();
                    this.getChildren().remove(bossBullet);
                    wallBoss.removeBullet(bossBullet);
                    continue;
                }

                // Check player hit
                if (checkPlayerHit(bossBullet)) {
                    playerHit();
                    createExplosion(bossBullet.getX(), bossBullet.getY());
                    bossBullet.deactivate();
                    this.getChildren().remove(bossBullet);
                    wallBoss.removeBullet(bossBullet);
                }
            }
        }

        // Check boss defeated
        if (wallBoss != null && !wallBoss.isAlive() && !bossDeathTriggered) {
            bossDeathTriggered = true;
            createBossDeathExplosions();
            onBossDefeated();
        }

        // Update explosions
        Iterator<Explosion> expIt = explosions.iterator();
        while (expIt.hasNext()) {
            Explosion exp = expIt.next();
            exp.update();
            if (exp.isFinished()) {
                expIt.remove();
                this.getChildren().remove(exp);
            }
        }
    }

    private void shootPlayerBullet() {
        double bulletX = player.getCenterX() + (player.isFacingRight() ? 30 : -30);
        double bulletY = player.getCenterY();

        Bullet bullet = new Bullet(
                playerBulletSprite,
                bulletX,
                bulletY,
                player.isFacingRight(),
                true
        );

        playerBullets.add(bullet);
        this.getChildren().add(bullet);
    }

    private void createExplosion(double x, double y) {
        Explosion exp = new Explosion(explosionSprite, x, y);
        explosions.add(exp);
        this.getChildren().add(exp);
    }

    private void createBossDeathExplosions() {
        if (wallBoss == null) return;

        double bossX = wallBoss.getBossX();
        double bossY = wallBoss.getBossY();
        double bossW = wallBoss.getBossWidth();
        double bossH = wallBoss.getBossHeight();

        // Create 10 random explosions
        for (int i = 0; i < 10; i++) {
            double randomX = bossX + Math.random() * bossW;
            double randomY = bossY + Math.random() * bossH;
            createExplosion(randomX, randomY);
        }
    }

    private boolean checkPlayerHit(Bullet bossBullet) {
        double bulletX = bossBullet.getCenterX();
        double bulletY = bossBullet.getCenterY();

        int playerX = player.getX();
        int playerY = player.getY();
        int playerWidth = 47;
        int playerHeight = 36;

        return bulletX >= playerX && bulletX <= playerX + playerWidth &&
                bulletY >= playerY && bulletY <= playerY + playerHeight;
    }

    private void playerHit() {
        playerLives--;
        livesLabel.setText("Lives: " + playerLives);
        System.out.println("Player hit! Lives remaining: " + playerLives);

        if (playerLives <= 0) {
            gameOver = true;
        } else {
            // Respawn
            this.getChildren().remove(player);
            player = new GameCharacter(100, 100);
            this.getChildren().add(1, player);
        }
    }

    private void onBossDefeated() {
        scoreLabel.addScore(100);
        stageCleared = true;
        stageClearDelay = STAGE_CLEAR_WAIT;
        System.out.println("Boss Defeated! Stage " + currentStage + " Clear!");
    }

    private void showGameOver() {
        this.getChildren().clear();

        Rectangle bg = new Rectangle(WIDTH, HEIGHT, Color.BLACK);
        this.getChildren().add(bg);

        Text endText = new Text("GAME OVER!");
        endText.setFont(Font.font("Arial", 48));
        endText.setFill(Color.RED);
        endText.setTranslateX(WIDTH / 2 - 150);
        endText.setTranslateY(HEIGHT / 2);

        Text scoreText = new Text("Final Score: " + scoreLabel.getScore());
        scoreText.setFont(Font.font("Arial", 32));
        scoreText.setFill(Color.WHITE);
        scoreText.setTranslateX(WIDTH / 2 - 120);
        scoreText.setTranslateY(HEIGHT / 2 + 60);

        this.getChildren().addAll(endText, scoreText);
    }

    private void showGameCompleted() {
        this.getChildren().clear();

        Rectangle bg = new Rectangle(WIDTH, HEIGHT, Color.DARKBLUE);
        this.getChildren().add(bg);

        Text endText = new Text("GAME COMPLETED!");
        endText.setFont(Font.font("Arial", 48));
        endText.setFill(Color.GOLD);
        endText.setTranslateX(WIDTH / 2 - 200);
        endText.setTranslateY(HEIGHT / 2);

        Text scoreText = new Text("Final Score: " + scoreLabel.getScore());
        scoreText.setFont(Font.font("Arial", 32));
        scoreText.setFill(Color.WHITE);
        scoreText.setTranslateX(WIDTH / 2 - 120);
        scoreText.setTranslateY(HEIGHT / 2 + 60);

        this.getChildren().addAll(endText, scoreText);
    }

    private Image loadImage(String filename) {
        try {
            String path = "/se233/project2/assets/" + filename;
            var stream = getClass().getResourceAsStream(path);
            if (stream != null) {
                return new Image(stream);
            }
        } catch (Exception e) {
            System.err.println("Error loading " + filename + ": " + e.getMessage());
        }
        return null;
    }

    // Getters
    public Keys getKeys() { return keys; }
    public GameCharacter getPlayer() { return player; }
    public Score getScore() { return scoreLabel; }
    public List<Platform> getPlatforms() { return platforms; }
    public WallBoss getWallBoss() { return wallBoss; }
}
