package ch.epfl.chacun.gui;/*
 *	Author:      Jeanne, Guillaume
 *	Date:        23/04/2024
 */

import ch.epfl.chacun.MessageBoard;
import javafx.beans.property.ObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static ch.epfl.chacun.gui.ImageLoader.LARGE_TILE_FIT_SIZE;
import static javafx.application.Platform.runLater;

/** Classe de l'interface utilisateur des Messages du jeu
 * @author Jeanne
 * @author Guillaume
 */
public class MessageBoardUI {

    private MessageBoardUI(){}

    /**
     *
     * @param observableMessages version observable des messages affichés sur le tableau d'affichage
     * @param tilesToHighlight une propriété JavaFX contenant l'ensemble des identités des tuiles à
     *                         mettre en évidence sur le plateau,
     * @return un Node de type VBox qui contient tous les messages du jeu. Le Node se met à jour automatiquement
     *          pour ajouter les messages récents. Ces messages sont interactifs et mettent en évidence les tuiles
     *          concernées par le message sur le Board lorsque l'on passe dessus.
     */
    public static Node create(ObservableValue<List<MessageBoard.Message>> observableMessages,
                              ObjectProperty<Set<Integer>> tilesToHighlight){

        VBox vbox = new VBox();

        ScrollPane messageScrollPane = new ScrollPane(vbox);

        messageScrollPane.layout();
        messageScrollPane.setVvalue(1);
        messageScrollPane.setId("message-board");
        messageScrollPane.getStylesheets().add("message-board.css");


        observableMessages.addListener((o,oldList,newList) -> {
            //TODO a remove
            List<MessageBoard.Message> mutableOldList = new ArrayList<>(oldList);
            List<MessageBoard.Message> mutableNewList = new ArrayList<>(newList);

            mutableNewList.removeAll(mutableOldList);
            for (MessageBoard.Message message : mutableNewList){
                Text text = new Text(message.text());
                text.setWrappingWidth(LARGE_TILE_FIT_SIZE);
                text.setOnMouseEntered(event -> {
                    tilesToHighlight.setValue(message.tileIds());
                });
                text.setOnMouseExited(event -> tilesToHighlight.setValue(new HashSet<>()));
                vbox.getChildren().add(text);
            }
        });

        return messageScrollPane;
    }
}
