package se233.project2.model.effect;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Explosion extends Pane {
    private ImageView sprite;
    private Circle fallbackCircle;
    private int duration = 30; // 30 frames (~0.5 วินาที)
    private int currentFrame = 0;
    private boolean finished = false;

    public Explosion(Image explosionImage, double x, double y) {
        if (explosionImage != null) {
            sprite = new ImageView(explosionImage);
            sprite.setFitWidth(40);
            sprite.setFitHeight(40);
            sprite.setPreserveRatio(true);
            this.getChildren().add(sprite);
        } else {
            // Fallback: วงกลมสีแดง-ส้ม
            fallbackCircle = new Circle(20, Color.ORANGE);
            this.getChildren().add(fallbackCircle);
        }

        this.setTranslateX(x - 20); // center the explosion
        this.setTranslateY(y - 20);
    }

    public void update() {
        currentFrame++;

        // Fade out effect
        double opacity = 1.0 - ((double) currentFrame / duration);
        this.setOpacity(opacity);

        if (currentFrame >= duration) {
            finished = true;
        }
    }

    public boolean isFinished() {
        return finished;
    }
}
