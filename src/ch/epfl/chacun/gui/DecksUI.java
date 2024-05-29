package ch.epfl.chacun.gui;/*
 *	Author:      Jeanne, Guillaume
 *	Date:        24/04/2024
 */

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

    /**
     * @param tileToPlace la valeur observable de la prochaine tuile à placer
     * @param remainingTilesNORMAL la valeur observable du nombre de tuiles Normales restant dans le deck
     * @param remainingTilesMENHIR la valeur observable du nombre de tuiles Menhir restant dans le deck
     * @param textToDisplay la valeur observable du texte à afficher dans la case de la prochaine tuile
     *                      à placer lorsqu'on a le choix entre placer un pion ou non.
     * @param eventHandler gestionnaire d'événement destiné à être appelé lorsque le joueur courant signale
     *                     qu'il ne désire pas poser ou reprendre un occupant
     *
     * @return un Node de type VBox avec une zone pour chaque tas de tuiles superposé par le nombre de tuile
     *          restant dans le tas et une autre pour la tuile à placer ou le message à afficher. Toutes ces
     *          valeurs se mettent automatiquement à jour grâce à des Bindings et des map.
     *
     */

    public static Node create(ObservableValue<Tile> tileToPlace,
                              ObservableValue<Integer> remainingTilesNORMAL,
                              ObservableValue<Integer> remainingTilesMENHIR,
                              ObservableValue<String> textToDisplay,
                              Consumer<Occupant> eventHandler){

        VBox vbox = new VBox();
        vbox.getStylesheets().add("decks.css");

        StackPane stackPaneTileToPlace = new StackPane();
        stackPaneTileToPlace.setId("next-tile");

        ImageView imageView = createAndFit(LARGE_TILE_FIT_SIZE);
        ObservableValue<Image> currentImage = tileToPlace.map(tile -> ImageLoader.largeImageForTile(tile.id()));
        imageView.imageProperty().bind(currentImage);

        Text text = new Text();
        text.textProperty().bind(textToDisplay);
        text.setWrappingWidth(0.8 * LARGE_TILE_FIT_SIZE);
        text.setOnMouseClicked(event -> eventHandler.accept(null));

        stackPaneTileToPlace.getChildren().addAll(imageView,text);

        HBox hbox = new HBox();
        hbox.setId("decks");

        StackPane stackPaneNORMALTiles = createStackPane("NORMAL", remainingTilesNORMAL);
        StackPane stackPaneMENHIRTiles = createStackPane("MENHIR", remainingTilesMENHIR);
        hbox.getChildren().addAll(stackPaneNORMALTiles, stackPaneMENHIRTiles);

        vbox.getChildren().addAll(hbox, stackPaneTileToPlace);
        return vbox;
    }

    private static StackPane createStackPane(String id, ObservableValue<Integer> remainingTiles){
        StackPane stackPane = new StackPane();
        ImageView imageView = createAndFit(NORMAL_TILE_FIT_SIZE);
        imageView.setId(id);
        Text text = new Text();
        text.textProperty().bind(remainingTiles.map(Object::toString));
        stackPane.getChildren().addAll(imageView,text);
        return stackPane;
    }
}
