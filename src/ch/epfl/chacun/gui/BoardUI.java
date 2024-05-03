package ch.epfl.chacun.gui;/*
 *	Author:      Jeanne
 *	Date:        24/04/2024
 */

import ch.epfl.chacun.*;
import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorInput;
import javafx.scene.effect.ImageInput;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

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
        Map<Integer, Image> cache = new HashMap<>();
        for(int i=0; i<95;++i)
            cache.put(i, ImageLoader.normalImageForTile(i));


        for (int y= -reach; y<=reach; ++y){
            for (int x= -reach; x<= reach; ++x){

                Group group = new Group();

                ImageView imageView = new ImageView(emptyTileImage);
                group.getChildren().add(imageView);

                int finalY = y;
                int finalX = x;
                ObservableValue<PlacedTile> observableTile = observableGameState.map(gameState -> gameState.board().tileAt(new Pos(finalX, finalY)));

                ObservableValue<CellData> observableData =
                        Bindings.createObjectBinding(()-> {
                            if(group.isHover()
                                    && observableGameState.getValue().board().insertionPositions().contains(new Pos(finalX, finalY))
                                    && observableGameState.getValue().nextAction().equals(GameState.Action.PLACE_TILE)){
                                return new CellData(
                                    new ImageView(
                                        ImageLoader.largeImageForTile(observableGameState.getValue().tileToPlace().id())),
                                        observableRotation.getValue(),
                                        ColorMap.fillColor(observableGameState.getValue().currentPlayer()));
                            }
                            else if(!group.isHover()
                                    && observableGameState.getValue().board().insertionPositions().contains(new Pos(finalX, finalY))
                                    && observableGameState.getValue().nextAction().equals(GameState.Action.PLACE_TILE)){
                                return new CellData(
                                            imageView,
                                            observableRotation.getValue(),
                                            ColorMap.fillColor(observableGameState.getValue().currentPlayer())
                                );
                            }
                            else if(observableTile != null){
                                return new CellData(
                                        new ImageView(
                                            ImageLoader.largeImageForTile(observableTile.getValue().id())),
                                            observableRotation.getValue(),
                                            ColorMap.fillColor(observableGameState.getValue().currentPlayer())
                                );
                            }
                            else
                                return new CellData(
                                        new ImageView(
                                                ImageLoader.largeImageForTile(observableGameState.getValue().board().tileAt(new Pos(finalX,finalY)).id())),
                                        observableRotation.getValue(),
                                        ColorMap.fillColor(observableGameState.getValue().currentPlayer()));
                        }
                        ,observableGameState
                        ,observableTile
                        ,observableRotation
                );

                observableTile.addListener((o,oldTile,newTile) -> {
                    if (newTile != null){

                        imageView.setImage(cache.get(newTile.id()));

                        //ou observableGameState.getValue().tileToPlace().equals(newTile.tile())
                        for(Occupant potential : newTile.potentialOccupants()){
                            SVGPath tempPath = (SVGPath) new Icon().newFor(observableGameState.getValue().currentPlayer(), potential.kind());
                            if(potential.kind().equals(Occupant.Kind.PAWN))
                                tempPath.setId(STR. "pawn_\{potential.zoneId()}");
                            else
                                tempPath.setId(STR. "hut_\{potential.zoneId()}");
                            tempPath.visibleProperty().bind(observableOccupants.map(occupant ->
                                    occupant.contains(potential)));
                            group.getChildren().add(tempPath);
                            //TODO check si bonne rotation
                            tempPath.setRotate(-group.getRotate());
                            //tempPath.setRotate(newTile.rotation().negated().degreesCW());
                            tempPath.setOnMouseClicked(event -> occupantConsumer.accept(potential));
                        }

                        for (Zone.Meadow meadowZone : newTile.meadowZones())
                            for (Animal animal : meadowZone.animals()){
                                ImageView cancelled = new ImageView("marker.png");
                                cancelled.setId(STR. "marker_\{animal.id()}");
                                cancelled.getStyleClass().add("marker");
                                cancelled.visibleProperty().bind(observableGameState.map(gameState ->
                                        gameState.board().cancelledAnimals().contains(animal)));
                                group.getChildren().add(cancelled);
                            }

                        if (!observableIds.getValue().isEmpty()){

                            Blend blend = new Blend(BlendMode.SRC_OVER);
                            ColorInput foreGroundImage = new ColorInput(finalX,finalY,imageView.getFitWidth(), imageView.getFitHeight(), Color.BLACK.deriveColor(0,1,1,0.5));

                            if (observableIds.getValue().contains(newTile.id())){
                                imageView.setOnMouseClicked(event -> {
                                    if (event.isAltDown()) {
                                        rotationConsume.accept(Rotation.RIGHT);
                                        //group.setRotate(observableRotation.getValue().degreesCW());
                                    } else {
                                        rotationConsume.accept(Rotation.LEFT);
                                        //group.setRotate(Rotation.LEFT.degreesCW());
                                        }});
                                imageView.setOnMouseEntered( event -> {
                                    if (!observableGameState.getValue().board().canAddTile(newTile)) {
                                        foreGroundImage.setPaint(Color.WHITE.deriveColor(0,1,1,0.5));
                                    }
                                });
                                imageView.setOnMouseExited(event -> foreGroundImage.setPaint(ColorMap.fillColor(newTile.placer()).deriveColor(0,1,1,0.5)));
                            } else  {
                                foreGroundImage.setPaint(Color.BLACK.deriveColor(0,1,1,0.5));
                            }
                            blend.setTopInput(foreGroundImage);
                            group.setEffect(blend);
                        }
                    }
                });

                gridPane.getChildren().add(group);
                group.setRotate(observableRotation.getValue().degreesCW());
            }
        }

        return scrollPane;
    }

    private record CellData(ImageView backGroundImage, Rotation caseRotation, Color veil) {



    }
}
