package ch.epfl.chacun.gui;

import ch.epfl.chacun.Occupant;
import ch.epfl.chacun.Tile;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import java.util.function.Consumer;
import static ch.epfl.chacun.gui.ImageLoader.*;

/** Final class that creates the decks UI
 *
 * @author Jeanne
 * @author Guillaume
 */
public final class DecksUI {

    // Private constructor to prevent instantiation
    private DecksUI(){}

    // Constant for the wrapping value
    private static final double WRAPPING_VALUE= 0.8;

    /** Creates the Node that represents the decks UI
     * It is a VBox with two HBox, one for the two decks of tiles and the other for the tile to place
     *
     * @param tileToPlace the observable value of the tile to place
     * @param remainingTilesNORMAL the observable value of the number of normal tiles remaining in the deck
     * @param remainingTilesMENHIR the observable value of the number of menhir tiles remaining in the deck
     * @param textToDisplay the observable value of the text to display, when the player does not want to
     * place or pick up an occupant
     * @param eventHandler the event handler to handle the event when the player clicks on the text to display
     * @return the Node corresponding to the decks UI
     */

    public static Node create(ObservableValue<Tile> tileToPlace,
                              ObservableValue<Integer> remainingTilesNORMAL,
                              ObservableValue<Integer> remainingTilesMENHIR,
                              ObservableValue<String> textToDisplay,
                              Consumer<Occupant> eventHandler){
        //create the VBox
        VBox vbox = new VBox();
        vbox.getStylesheets().add("decks.css");

        //create the stack pane for the tile to place
        StackPane stackPaneTileToPlace = new StackPane();
        stackPaneTileToPlace.setId("next-tile");

        //create the image view and bind it to the observable value of the tile to place
        ImageView imageView = createAndFit(LARGE_TILE_FIT_SIZE);
        ObservableValue<Image> currentImage = tileToPlace.map(tile -> ImageLoader.largeImageForTile(tile.id()));
        imageView.imageProperty().bind(currentImage);

        //create the text and bind it to the observable value of the text to display
        Text text = new Text();
        text.textProperty().bind(textToDisplay);
        text.setWrappingWidth(WRAPPING_VALUE * LARGE_TILE_FIT_SIZE);
        text.setOnMouseClicked(event -> eventHandler.accept(null));

        stackPaneTileToPlace.getChildren().addAll(imageView,text);

        //create the HBox for the two decks of tiles
        HBox hbox = new HBox();
        hbox.setId("decks");

        //create the two stack panes for the two decks of tiles
        StackPane stackPaneNORMALTiles = createStackPane("NORMAL", remainingTilesNORMAL);
        StackPane stackPaneMENHIRTiles = createStackPane("MENHIR", remainingTilesMENHIR);
        hbox.getChildren().addAll(stackPaneNORMALTiles, stackPaneMENHIRTiles);

        vbox.getChildren().addAll(hbox, stackPaneTileToPlace);
        return vbox;
    }

    /** Creates a stack pane with an image view and a text
     * Binds the text to the observable value of the number of tiles remaining in the deck
     *
     * @param id the id of the stack pane
     * @param remainingTiles the observable value of the number of tiles remaining in the deck
     * @return the stack pane
     */
    private static StackPane createStackPane(String id,
                                             ObservableValue<Integer> remainingTiles){

        StackPane stackPane = new StackPane();

        ImageView imageView = createAndFit(NORMAL_TILE_FIT_SIZE);
        imageView.setId(id);

        Text text = new Text();
        text.textProperty().bind(remainingTiles.map(Object::toString));

        stackPane.getChildren().addAll(imageView,text);
        return stackPane;
    }
}