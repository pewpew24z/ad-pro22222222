package se233.project2;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import se233.project2.view.EnemyTestStage;
import se233.project2.controller.GameLoop;

/**
 * TEST APPLICATION - ทดสอบ Enemy แยก
 *
 * วิธีรัน:
 * 1. Copy EnemyTestStage.java, RegularEnemy.java, SecondTierEnemy.java
 * 2. Run class นี้
 * 3. ควรเห็น enemy ขึ้น 3 ตัว (ถ้าไม่มี sprite จะเป็นวงกลมสีแดง)
 */
public class EnemyTest extends Application {

    @Override
    public void start(Stage primaryStage) {
        System.out.println("=== Starting Enemy Test ===");

        // Create test stage
        EnemyTestStage testStage = new EnemyTestStage();

        // Create scene
        Scene scene = new Scene(testStage, 800, 600);

        // Setup window
        primaryStage.setTitle("Enemy Test - Should see 3 enemies");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        // Start game loop
        GameLoop gameLoop = new GameLoop(testStage);
        gameLoop.start();

        System.out.println("✅ Test started - Check for enemies on screen!");
        System.out.println("Expected: 3 enemies (red/dark red circles or sprites)");
    }

    public static void main(String[] args) {
        launch(args);
    }
}