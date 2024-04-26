package ch.epfl.chacun.gui;/*
 *	Author:      Jeanne
 *	Date:        24/04/2024
 */

import ch.epfl.chacun.Occupant;
import ch.epfl.chacun.Tile;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.function.Consumer;

import static ch.epfl.chacun.gui.ImageLoader.LARGE_TILE_FIT_SIZE;
import static ch.epfl.chacun.gui.ImageLoader.LARGE_TILE_PIXEL_SIZE;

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

        ImageView imageView = new ImageView(ImageLoader.largeImageForTile(tileToPlace.getValue().id()));
        imageView.setFitHeight(LARGE_TILE_PIXEL_SIZE);
        imageView.setFitWidth(LARGE_TILE_PIXEL_SIZE);

        Text text = new Text(textToDisplay.getValue());
        text.setWrappingWidth( 0.8 * LARGE_TILE_PIXEL_SIZE);

        text.visibleProperty().bind(textToDisplay.map(textToDisplayValue -> !textToDisplay.getValue().isEmpty()));
        stackPaneTileToPlace.visibleProperty().bind(tileToPlace.map(tileToPlaceValue -> textToDisplay.getValue().isEmpty()));

        text.setOnMouseClicked(event -> {
            eventHandler.accept(null);
            System.out.println("zizi");
        });

        stackPaneTileToPlace.getChildren().addAll(imageView,text);



        HBox hbox = new HBox();
        hbox.setId("decks");

        StackPane stackPaneNORMALTiles = new StackPane();
        ImageView imageViewNORMALTiles = new ImageView("/256/NORMAL.jpg");
        imageViewNORMALTiles.setId("NORMAL");

        Text textNORMALTilesLeft = new Text(remainingTilesNORMAL.getValue().toString());
        stackPaneNORMALTiles.getChildren().addAll(imageViewNORMALTiles,textNORMALTilesLeft);


        StackPane stackPaneMENHIRTiles = new StackPane();
        ImageView imageViewMENHIRTiles = new ImageView("/256/MENHIR.jpg");
        imageViewMENHIRTiles.setId("MENHIR");

        Text textMENHIRTilesLeft = new Text(remainingTilesMENHIR.getValue().toString());
        stackPaneMENHIRTiles.getChildren().addAll(imageViewMENHIRTiles,textMENHIRTilesLeft);

        hbox.getChildren().addAll(stackPaneNORMALTiles, stackPaneMENHIRTiles);

        vbox.getChildren().addAll(hbox, stackPaneTileToPlace);
        return vbox;
    }
}
