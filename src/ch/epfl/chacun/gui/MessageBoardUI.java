package ch.epfl.chacun.gui;/*
 *	Author:      Jeanne
 *	Date:        23/04/2024
 */

import ch.epfl.chacun.MessageBoard;
import javafx.beans.property.ObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;

import java.util.List;
import java.util.Set;

public class MessageBoardUI {

    private MessageBoardUI(){}

    public static Node create(ObservableValue<List<MessageBoard.Message>> observableMessages, ObjectProperty<Set<Integer>> tilesToHighlight){

        //observableMessages.addListener((o,oldMessages,newMessages) -> {newMessages.})


        //TODO par defaut
        return null;
    }
}
