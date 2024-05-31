package ch.epfl.chacun.gui;

import ch.epfl.chacun.Base32;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Final class that represents the UI of the actions
 *
 * @author Jeanne
 * @author Guillaume
 */

public final class ActionUI {

    //value of the maximum number of encoded action we can see
    private static final int MAX_ACTION_VIEW = 4;

    // Private constructor to prevent instantiation
    private ActionUI(){}

    /** Creates a Node of type HBox representing the base32 encoded text of the last four actions that took
     * place during the game. The actions of the Node are automatically updated using the map function.
     * The Node can also accept a text input representing an action and will execute it.
     *
     * @param observableListOfAllActions the observable list of all the actions that took place during the game
     * @param stringConsumer a consumer used to accept the base32 encoded text of an action and execute it
     * if it is valid.
     * @return the HBox Node representing the actions
     */
    public static Node create(ObservableValue<List<String>> observableListOfAllActions,
                              Consumer<String> stringConsumer){

        //hBox creation
        HBox hBox = new HBox();
        hBox.setId("actions");
        hBox.getStylesheets().add("actions.css");

        /** textToDisplay is a string that represents the last four actions that took place during the game.
         * It is updated using the map function and the observableListOfAllActions.
         * The string is created by taking the last four actions of the observableListOfAllActions and
         * joining them with a comma.
         */
        ObservableValue<String> textToDisplay = observableListOfAllActions.map(action -> {
            int actionSize = action.size();
            List<String> newList = action.subList(Math.max(actionSize - MAX_ACTION_VIEW, 0), actionSize);


            return IntStream.range(0, newList.size())
                    .mapToObj(i -> STR."\{actionSize - newList.size() + i + 1}:\{newList.get(i)}")
                    .collect(Collectors.joining(", "));
        });

        //text creation and binding
        Text text = new Text();
        text.textProperty().bind(textToDisplay);
        hBox.getChildren().add(text);

        //textField creation
        TextField textField = new TextField();
        textField.setId("action-field");

        /** Formatter that converts the text to uppercase and filters it to keep only the characters in the base32
         alphabet */
        textField.setTextFormatter(new TextFormatter<>(change -> {
            change.setText(change.getText().toUpperCase().chars()
                    .mapToObj(integer -> String.valueOf((char) integer))
                    .filter(Base32.ALPHABET::contains)
                    .collect(Collectors.joining()));
            return change;
        }));

        //Action to execute when the user presses enter
        textField.setOnAction(event -> {
            stringConsumer.accept(textField.getText());
            textField.clear();
        });
        hBox.getChildren().add(textField);

        return hBox;
    }
}