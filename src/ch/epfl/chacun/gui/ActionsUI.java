package ch.epfl.chacun.gui;/*
 *	Author:      Jeanne
 *	Date:        08/05/2024
 */


import ch.epfl.chacun.Base32;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class ActionsUI {

    private ActionsUI(){}

    public static Node create(ObservableValue<List<String>> observableListOfAllActions,
                              Consumer<String> stringConsumer){
        HBox hBox = new HBox();
        hBox.setId("actions");
        hBox.getStylesheets().add("actions.css");

        ObservableValue<String> textToDisplay = observableListOfAllActions.map(action -> {
            List<String> newList = action.size()>4 ? action.subList(action.size() - 4, action.size()) : action;
            StringBuilder stringToDisplay = new StringBuilder();
            for (String string : newList){
                int indexOfTheString = observableListOfAllActions.getValue().indexOf(string);
                stringToDisplay.append(STR. " \{indexOfTheString+1}:\{string}\{indexOfTheString==observableListOfAllActions.getValue().size()-1?"":","}");
            }
            return stringToDisplay.toString();
        });
        Text text = new Text();
        text.textProperty().bind(textToDisplay);
        hBox.getChildren().add(text);

        TextField textField = new TextField();
        textField.setId("action-field");
        textField.setTextFormatter(new TextFormatter<>(change -> {
            String newText = change.getText().toUpperCase();
            change.setText(newText);
            change.setText(change.getText().toUpperCase().chars().mapToObj(integer -> String.valueOf((char) integer)).filter(Base32.ALPHABET::contains).collect(Collectors.joining()));
            return change;
        }));

        textField.setOnAction(event -> {
            stringConsumer.accept(textField.getText());
            textField.clear();
        });
        hBox.getChildren().add(textField);

        return hBox;
    }

}
