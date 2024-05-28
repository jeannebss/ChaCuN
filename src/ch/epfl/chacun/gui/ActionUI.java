package ch.epfl.chacun.gui;/*
 *	Author:      Jeanne, Guillaume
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
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Classe de l'interface utilisateur des Actions
 *
 * @author Guillaume
 * @author Jeanne
 */

public class ActionUI {

    private ActionUI(){}

    /**
     * @author Jeanne
     * @author Guillaume
     * @param observableListOfAllActions la liste (observable) de la représentation en base32
     *                                   de toutes les actions effectuées depuis le début de la partie.
     *
     * @param stringConsumer un gestionnaire d'événement destiné à être appelée avec la représentation
     *                       en base32 d'une action et qui l'effectue si elle est valide.
     *
     * @return Node de type HBox représentant le texte encodé en base32 des quatres dernières actions qui ont lieu durant
     *          la partie. Les actions du Node sont mises à jour automatiqument à l'aide de la fonction map.
     *          Le Node peut aussi accepter une entrée de texte représentant une action et va l'éxecuter.
     */
    public static Node create(ObservableValue<List<String>> observableListOfAllActions,
                              Consumer<String> stringConsumer){
        HBox hBox = new HBox();
        hBox.setId("actions");
        hBox.getStylesheets().add("actions.css");

        ObservableValue<String> textToDisplay = observableListOfAllActions.map(action -> {
            List<String> newList = action.size() >4 ? action.subList(action.size() - 4, action.size()) : action;
            StringBuilder stringToDisplay = new StringBuilder();
            for (int i = 0; i < newList.size() ; ++i){
                int indexOfTheString = action.size() - newList.size() + i + 1;
                stringToDisplay.append(STR.
                        " \{indexOfTheString}:\{newList.get(i)}\{indexOfTheString == observableListOfAllActions.getValue().size()?"":","}");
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
            change.setText(change.getText().toUpperCase().chars().mapToObj(integer ->
                    String.valueOf((char) integer)).filter(Base32.ALPHABET::contains).collect(Collectors.joining()));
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
