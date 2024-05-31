package ch.epfl.chacun.gui;

import ch.epfl.chacun.MessageBoard;
import javafx.beans.property.ObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import static ch.epfl.chacun.gui.ImageLoader.*;

/** Final class that creates the message board UI
 *
 * @author Jeanne
 * @author Guillaume
 */
public final class MessageBoardUI {

    private static final int VVALUE = 1;

    // Private constructor to prevent instantiation
    private MessageBoardUI(){}

    /** Creates the message board UI by creating a VBox containing all the messages of the game
     * The box is updated when the list of messages changes.
     * The messages are interactive and highlight the tiles concerned by the message on the Board when
     * hovered over.
     *
     * @param observableMessages observable property containing the list of messages to display,
     * @param tilesToHighlight property containing the set of tile ids to highlight
     * @return Node of type ScrollPane containing the VBox with all the messages
     */
    public static Node create(ObservableValue<List<MessageBoard.Message>> observableMessages,
                              ObjectProperty<Set<Integer>> tilesToHighlight){

        VBox vbox = new VBox();
        ScrollPane messageScrollPane = new ScrollPane(vbox);

        // Set the scrollPane parameters
        messageScrollPane.layout();
        messageScrollPane.setVvalue(VVALUE);
        messageScrollPane.setId("message-board");
        messageScrollPane.getStylesheets().add("message-board.css");

        /** Add a listener to the observable property to update the VBox when the list of messages changes
         * Iterate over the new messages and add them to the VBox
         * Specify the behavior when the mouse enters or exits the text of a message
         */
        observableMessages.addListener((o,oldList,newList) -> {
            for (int i=0; i < newList.size()- oldList.size(); ++i) {

                MessageBoard.Message message = newList.get(oldList.size()+i);

                Text text = new Text(message.text());
                text.setWrappingWidth(LARGE_TILE_FIT_SIZE);
                text.setOnMouseEntered(event -> tilesToHighlight.setValue(message.tileIds()));
                text.setOnMouseExited(event -> tilesToHighlight.setValue(new HashSet<>()));
                vbox.getChildren().add(text);
            }
        });
        return messageScrollPane;
    }
}