package ch.epfl.chacun.gui;/*
 *	Author:      Jeanne
 *	Date:        24/04/2024
 */

import ch.epfl.chacun.*;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableBooleanValue;
import javafx.beans.value.ObservableValue;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorInput;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.SVGPath;

import java.util.*;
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

        GridPane gridPane= new GridPane();
        gridPane.setId("board-grid");

        ScrollPane scrollPane = new ScrollPane(gridPane);
        scrollPane.setId("board-scroll-pane");
        scrollPane.getStylesheets().add("board.css");


        WritableImage emptyTileImage = new WritableImage(1, 1);
        emptyTileImage
                .getPixelWriter()
                .setColor(0, 0, Color.gray(0.98));

        //cache
        Map<Integer, Image> cache = new HashMap<>();
        for(int i=0; i<95;++i)
            cache.put(i, ImageLoader.normalImageForTile(i));


        for (int y= -reach; y<=reach; ++y){
            for (int x= -reach; x<= reach; ++x){

                Group group = new Group();

                int finalY = y;
                int finalX = x;
                ObservableBooleanValue isHover= group.hoverProperty();
                Pos posOfTheTile = new Pos(finalX,finalY);
                ObservableValue<PlacedTile> observableTile = observableGameState.map(gameState -> gameState.board().tileAt(posOfTheTile));


                ObservableValue<CellData> observableData =
                        Bindings.createObjectBinding(()-> {
                            GameState gs = observableGameState.getValue();
                            Set<Integer> tileIds = observableIds.getValue();
                            Rotation rotation = observableRotation.getValue();
                            PlacedTile tileOnPos = observableTile.getValue();

                            Image image;
                            int rotationDegrees;
                            Color veil;

                            if (tileOnPos != null) {
                                image = cache.get(tileOnPos.id());
                                rotationDegrees = tileOnPos.rotation().degreesCW();
                                veil = Color.TRANSPARENT;

                            }else if (!tileIds.isEmpty() && !tileIds.contains(tileOnPos)) {
                                    image = cache.get(tileOnPos.id());
                                    rotationDegrees=Rotation.NONE.degreesCW();
                                    veil = Color.BLACK;

                            } else if (gs.board().insertionPositions().contains(posOfTheTile)
                                    && gs.nextAction().equals(GameState.Action.PLACE_TILE)) {
                                if (isHover.get()){
                                    image = cache.get(gs.tileToPlace().id());
                                    veil = gs.board().canAddTile(
                                            new PlacedTile(gs.tileToPlace(),gs.currentPlayer(),rotation,posOfTheTile,null))
                                            ? Color.TRANSPARENT : Color.WHITE;
                                } else {
                                    image = emptyTileImage;
                                    veil = ColorMap.fillColor(gs.currentPlayer());
                                }
                                rotationDegrees = rotation.degreesCW();
                            }
                            else {
                                image = emptyTileImage;
                                rotationDegrees = Rotation.NONE.degreesCW();
                                veil = Color.TRANSPARENT;
                            }

                            return new CellData(
                                    image,
                                    rotationDegrees,
                                    veil
                            );
                            }
                        ,observableGameState
                        ,observableTile
                        ,observableRotation
                        ,isHover
                );

                observableTile.addListener((o,oldTile,newTile) -> {

                        //ou observableGameState.getValue().tileToPlace().equals(newTile.tile())
                        for(Occupant potential : newTile.potentialOccupants()){
                            SVGPath tempPath = (SVGPath) new Icon().newFor(observableGameState.getValue().currentPlayer(), potential.kind());
                            if(potential.kind().equals(Occupant.Kind.PAWN))
                                tempPath.setId(STR. "pawn_\{potential.zoneId()}");
                            else
                                tempPath.setId(STR. "hut_\{potential.zoneId()}");
                            tempPath.visibleProperty().bind(observableOccupants.map(occupant ->
                                    occupant.contains(potential)));
                            //TODO check si bonne rotation
                            tempPath.setRotate(360-group.getRotate());
                            //tempPath.setRotate(newTile.rotation().negated().degreesCW());
                            tempPath.setOnMouseClicked(event -> occupantConsumer.accept(potential));
                            tempPath.setOnMouseClicked(event -> occupantConsumer.accept(potential));
                            group.getChildren().add(tempPath);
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
                });
                group.rotateProperty().bind(observableData.map(CellData::rotation));

                ImageView imageView = new ImageView();
                imageView.imageProperty().bind(observableData.map(CellData::dataImage));
                imageView.setFitWidth(ImageLoader.NORMAL_TILE_FIT_SIZE);
                imageView.setFitHeight(ImageLoader.NORMAL_TILE_FIT_SIZE);

                group.getChildren().add(imageView);

                Blend blend = new Blend(BlendMode.SRC_OVER);
                blend.setOpacity(0.5);


                ColorInput foreGroundImage = new ColorInput(finalX,finalY,imageView.getFitWidth(), imageView.getFitHeight(), null);
                foreGroundImage.paintProperty().bind(observableData.map(CellData::veil));

                blend.setTopInput(foreGroundImage);
                group.setEffect(blend);


                    group.setOnMouseClicked(event -> {

                            if (observableGameState.getValue().board().canAddTile(
                                    new PlacedTile(observableGameState.getValue().tileToPlace(),observableGameState.getValue().currentPlayer(),observableRotation.getValue(),posOfTheTile,null))
                                    && event.getButton() == MouseButton.PRIMARY) {
                                posConsumer.accept(posOfTheTile);
                            }
                            if (event.getButton() == MouseButton.SECONDARY) {
                                if (event.isAltDown())
                                    rotationConsume.accept(Rotation.RIGHT);
                                else
                                    rotationConsume.accept(Rotation.LEFT);
                            }
                        }
                );

                gridPane.add(group, y+reach,x+reach);
            }
        }

        return scrollPane;
    }

    //.bind(cellData.map(cs-> cs.image ))

    private record CellData(Image dataImage, int rotation, Color veil) {
    }
}
