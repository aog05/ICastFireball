package edu.neumont.csc150.controller;

import edu.neumont.csc150.model.enums.SceneType;
import edu.neumont.csc150.service.*;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public final class InitController {
    private static GameController gameController;
    private static RenderController renderController;

    private enum InjectableTypes {
        USER_INPUT,
        CONFIG,
        COLOR,
        COLLISION,
        SCENE,
        SOUND
    }

    private static Scene scene;

    private static Injectable[] injectables;

    private InitController() {
        throw new IllegalStateException("Utility class");
    }

    public static void init(Stage stage) {
        stage.setTitle("Input Window (Focus on Me!)");
        // Near-invisible overlay covering the whole screen (and therefore the terminal).
        // Alpha must be slightly above 0, otherwise the OS passes mouse events through it.
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: rgba(0, 0, 0, 0.01);");
        scene = new Scene(root, bounds.getWidth(), bounds.getHeight());
        scene.setFill(Color.TRANSPARENT);
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setAlwaysOnTop(true);
        stage.setX(bounds.getMinX());
        stage.setY(bounds.getMinY());
        stage.setScene(scene);
        stage.show();

        injectables = new Injectable[]{
                new UserInput(scene),
                new ConfigService(),
                new ColorService(),
                new CollisionService(),
                new SceneService(),
                new SoundService()
        };

        for (Injectable injectable : injectables)
            injectable.startService();

        gameController = new GameController(
                injectables[InjectableTypes.USER_INPUT.ordinal()],
                injectables[InjectableTypes.CONFIG.ordinal()],
                injectables[InjectableTypes.COLLISION.ordinal()],
                injectables[InjectableTypes.SCENE.ordinal()],
                injectables[InjectableTypes.SOUND.ordinal()]
        );

        renderController = new RenderController(
                injectables[InjectableTypes.CONFIG.ordinal()],
                injectables[InjectableTypes.COLOR.ordinal()],
                injectables[InjectableTypes.COLLISION.ordinal()],
                injectables[InjectableTypes.SCENE.ordinal()],
                injectables[InjectableTypes.USER_INPUT.ordinal()],
                injectables[InjectableTypes.SOUND.ordinal()]
        );

        Map.injectCollisionService(injectables[InjectableTypes.COLLISION.ordinal()]);
        Map.injectColorService(injectables[InjectableTypes.COLOR.ordinal()]);
        Map.injectConfigService(injectables[InjectableTypes.CONFIG.ordinal()]);
        Map.injectSceneService(injectables[InjectableTypes.SCENE.ordinal()]);
        Map.injectSoundService(injectables[InjectableTypes.SOUND.ordinal()]);

        ((SceneService) injectables[InjectableTypes.SCENE.ordinal()]).changeScene(SceneType.TITLE);
        gameController.start();
        gameController.initializeLoop();
        renderController.startRendering();
    }

    public static void exit() {
        for (Injectable injectable : injectables)
            injectable.stopService();

        renderController.stopRendering();
        System.exit(0);
    }
}
