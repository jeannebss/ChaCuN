package ch.epfl.chacun.gui;/*
 *	Author:      Jeanne, Guillaume
 *	Date:        24/04/2024
 */

import ch.epfl.chacun.Occupant;
import ch.epfl.chacun.Tile;
import javafx.beans.property.SimpleObjectProperty;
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

public class DecksUI {

    private DecksUI(){}

    public static Node create(ObservableValue<Tile> tileToPlace,
                              ObservableValue<Integer> remainingTilesNORMAL,
                              ObservableValue<Integer> remainingTilesMENHIR,
                              ObservableValue<String> textToDisplay,
                              Consumer<Occupant> eventHandler){

        VBox vbox = new VBox();
        vbox.getStylesheets().add("decks.css");

        StackPane stackPaneTileToPlace = new StackPane();
        stackPaneTileToPlace.setId("next-tile");

        ImageView imageView = new ImageView();
        ObservableValue<Image> currentImage = tileToPlace.map(tile -> ImageLoader.largeImageForTile(tile.id()));
        imageView.imageProperty().bind(currentImage);
        imageView.setFitHeight(LARGE_TILE_FIT_SIZE);
        imageView.setFitWidth(LARGE_TILE_FIT_SIZE);


        Text text = new Text();
        text.textProperty().bind(textToDisplay);
        text.visibleProperty().bind(textToDisplay.map(textToDisplayValue -> !textToDisplayValue.isEmpty()));
        text.setWrappingWidth( 0.8 * LARGE_TILE_FIT_SIZE);
        text.setOnMouseClicked(event -> eventHandler.accept(null));

        imageView.visibleProperty().bind(textToDisplay.map(String::isEmpty));

        stackPaneTileToPlace.getChildren().addAll(imageView,text);


        HBox hbox = new HBox();
        hbox.setId("decks");

        StackPane stackPaneNORMALTiles = new StackPane();
        ImageView imageViewNORMALTiles = new ImageView("/256/NORMAL.jpg");
        imageViewNORMALTiles.setId("NORMAL");
        imageViewNORMALTiles.setFitWidth(NORMAL_TILE_FIT_SIZE);
        imageViewNORMALTiles.setFitHeight(NORMAL_TILE_FIT_SIZE);

        Text textNORMALTilesLeft = new Text();
        textNORMALTilesLeft.textProperty().bind(remainingTilesNORMAL.map(Object::toString));
        stackPaneNORMALTiles.getChildren().addAll(imageViewNORMALTiles,textNORMALTilesLeft);


        StackPane stackPaneMENHIRTiles = new StackPane();
        ImageView imageViewMENHIRTiles = new ImageView("/256/MENHIR.jpg");
        imageViewMENHIRTiles.setId("MENHIR");
        imageViewMENHIRTiles.setFitWidth(NORMAL_TILE_FIT_SIZE);
        imageViewMENHIRTiles.setFitHeight(NORMAL_TILE_FIT_SIZE);

        Text textMENHIRTilesLeft = new Text();
        textMENHIRTilesLeft.textProperty().bind(remainingTilesMENHIR.map(Object::toString));
        stackPaneMENHIRTiles.getChildren().addAll(imageViewMENHIRTiles,textMENHIRTilesLeft);

        hbox.getChildren().addAll(stackPaneNORMALTiles, stackPaneMENHIRTiles);

        vbox.getChildren().addAll(hbox, stackPaneTileToPlace);
        return vbox;
    }
}
