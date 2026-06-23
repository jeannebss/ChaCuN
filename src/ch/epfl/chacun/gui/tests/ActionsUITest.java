package ch.epfl.chacun.gui.tests;

import ch.epfl.chacun.gui.ActionUI;
import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ActionsUITest extends Application {
    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage primaryStage) {
        var actions = List.of("A5", "D", "AU", "C");

        var actionsO = new SimpleObjectProperty<>(actions);

        Consumer<String> actionHandler = action -> {
            List<String> newActions = new ArrayList<>(actionsO.getValue());
            newActions.add(action);
            actionsO.set(List.copyOf(newActions));
        };

        var actionsNode = ActionUI.create(actionsO, actionHandler);

        var rootNode = new BorderPane(actionsNode);
        primaryStage.setScene(new Scene(rootNode));

        primaryStage.setTitle("ChaCuN test");
        primaryStage.show();
    }
}
