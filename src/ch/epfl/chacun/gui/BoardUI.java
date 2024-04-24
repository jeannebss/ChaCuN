package ch.epfl.chacun.gui;/*
 *	Author:      Jeanne
 *	Date:        24/04/2024
 */

import ch.epfl.chacun.*;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

import java.util.Set;
import java.util.function.Consumer;

public class BoardUI {

    private BoardUI(){}

    public static Node create(int reach, ObservableValue<GameState> observableGameState, ObservableValue<Rotation> observableRotation, ObservableValue<Set<Occupant>> observableOccupants, ObservableValue<Set<Integer>> observableIds, Consumer<Rotation> rotationConsume, Consumer<Pos> posConsumer, Consumer<Occupant> occupantConsumer){

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setId("board-scroll-pane");
        scrollPane.getStylesheets().add("board.css");

        GridPane gridPane= new GridPane();
        gridPane.setId("board-grid");

        WritableImage emptyTileImage = new WritableImage(1, 1);
        emptyTileImage
                .getPixelWriter()
                .setColor(0, 0, Color.gray(0.98));

        for (int y= -reach; y<=reach;++y){
            for (int x=-reach; x<= reach; ++x){
                Group group = new Group();

                ImageView imageView = new ImageView(emptyTileImage);
                group.getChildren().add(imageView);

                int finalY = y;
                int finalX = x;
                ObservableValue<PlacedTile> observableTile = observableGameState.map(gameState -> gameState.board().tileAt(new Pos(finalX, finalY)));
                observableTile.addListener((o,oldTile,newTile) -> {
                    if (newTile!=null){
                        if (newTile.occupant()!=null) {
                            SVGPath path = (SVGPath) new Icon().newFor(newTile.placer(), newTile.occupant().kind());
                            path.setId(STR. "pawn\{newTile.id()}");
                            group.getChildren().add(path);
                        }
                    }
                });
                gridPane.getChildren().add(group);
            }
        }


        return scrollPane;
    }
}
