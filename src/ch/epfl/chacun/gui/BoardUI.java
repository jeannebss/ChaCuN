package ch.epfl.chacun.gui;/*
 *	Author:      Jeanne
 *	Date:        24/04/2024
 */

import ch.epfl.chacun.*;
import javafx.beans.Observable;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public class BoardUI {

    private BoardUI(){}

    public static Node create(int reach,
                              ObservableValue<GameState> observableGameState,
                              ObservableValue<Rotation> observableRotation,
                              ObservableValue<Set<Occupant>> observableOccupants,
                              ObservableValue<Set<Integer>> observableIds,
                              Consumer<Rotation> rotationConsume,
                              Consumer<Pos> posConsumer,
                              Consumer<Occupant> occupantConsumer){

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setId("board-scroll-pane");
        scrollPane.getStylesheets().add("board.css");

        GridPane gridPane= new GridPane();
        gridPane.setId("board-grid");


        WritableImage emptyTileImage = new WritableImage(1, 1);
        emptyTileImage
                .getPixelWriter()
                .setColor(0, 0, Color.gray(0.98));


        //TODO c'est vraiment pas bien mais j'ai pas trouvé autre chose.
        // TODO je pense qu'il faut soit faire un map avec un observable soit le mettre en listener pour
        // TODO pas que ca doive chercher toutes les images d'un coup et que ca perde beaucoup de temps.
        Map<Integer, Image> cache = Map.of();
        for(int i : observableIds.getValue())
            cache.put(i, ImageLoader.normalImageForTile(i));


        for (int y= -reach; y<=reach; ++y){
            for (int x=-reach; x<= reach; ++x){
                Group group = new Group();

                ImageView imageView = new ImageView(emptyTileImage);
                group.getChildren().add(imageView);

                int finalY = y;
                int finalX = x;
                ObservableValue<PlacedTile> observableTile = observableGameState.map(gameState -> gameState.board().tileAt(new Pos(finalX, finalY)));
                observableTile.addListener((o,oldTile,newTile) -> {
                    if (newTile != null){
                        if(observableGameState.getValue().tileToPlace().equals(newTile)){
                            for(Occupant potential : newTile.potentialOccupants()){
                                SVGPath tempPath = (SVGPath) new Icon().newFor(observableGameState.getValue().currentPlayer(), potential.kind());
                                if(potential.kind().equals(Occupant.Kind.PAWN))
                                    tempPath.setId(STR. "pawn\{newTile.id()}");
                                else
                                    tempPath.setId(STR. "hut\{newTile.id()}");
                                tempPath.visibleProperty().bind(observableGameState.map(tile ->
                                        tile.equals(observableGameState.getValue().tileToPlace())));
                                group.getChildren().add(tempPath);
                                tempPath.setOnMouseClicked(event -> rotationConsume.accept(Rotation.NONE));// TODO faut mettre l'occuapnt mais j'arrive pas
                            }
                        }
                        else if (observableOccupants.getValue().add(newTile.occupant())) {
                            SVGPath path = (SVGPath) new Icon().newFor(newTile.placer(), newTile.occupant().kind());
                            if(newTile.occupant().kind().equals(Occupant.Kind.PAWN))
                                path.setId(STR. "pawn\{newTile.id()}");
                            else
                                path.setId(STR. "hut\{newTile.id()}");
                            group.getChildren().add(path);
                        }

                    }
                });

                observableTile.addListener((o,oldTile,newTile) -> {
                    if(newTile != null){
                        for(Animal animal : observableGameState.getValue().board().cancelledAnimals()) {
                            ImageView cancelled = new ImageView(STR."marker\{animal.id()}");
                            cancelled.getStyleClass().add("marker");
                            group.getChildren().add(cancelled);
                        }
                    }
                });

                gridPane.getChildren().add(group);



            }
        }




        return scrollPane;
    }
}
