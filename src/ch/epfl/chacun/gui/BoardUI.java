package ch.epfl.chacun.gui;/*
 *	Author:      Jeanne, Guillaume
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
import javafx.scene.shape.SVGPath;

import java.util.*;
import java.util.function.Consumer;

import static java.lang.StringTemplate.STR;

/**Classe de l'interface utilisateur du plateau de jeux.
 * @author Jeanne
 * @author Guillaume
 */

public class BoardUI {

    private BoardUI(){}

    /**
     * @author Jeanne
     * @author Guillaume
     * @param reach la taille du tableau en partant du centre vers les extrémités
     * @param observableGameState l'état actuel du jeu en valeur observable.
     * @param observableRotation la rotation a appliquer à la tuile à poser.
     * @param observableOccupants l'ensemble observable des occupants placés sur le plateau
     * @param observableIds l'ensemble observablen des identifiants des tuiles placées sur le plateau
     * @param rotationConsume gestionnaire prenant une valeur de type Rotation appelé lorsque le joueur
     *                        désire appliquer une rotation à la tuile à placer.
     * @param posConsumer gestionnaire prenant une valeur de type Pos appelé lorsque le joueur désire placer
     *                    la tuile à placer
     * @param occupantConsumer gestionnaire prenant une valeur de type Occupant appelé lorsque le joueur actuel
     *                         place un occupant sur la tuile posée.
     *
     * @return un Node de type scrollPane qui est le plateau de jeu. Il est découpé en cases sur lesquelles sont
     *          placées les tuiles et les occupants ou non.
     */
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

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setId("board-scroll-pane");
        scrollPane.getStylesheets().add("board.css");
        scrollPane.setContent(gridPane);


        WritableImage emptyTileImage = new WritableImage(1, 1);
        emptyTileImage
                .getPixelWriter()
                .setColor(0, 0, Color.gray(0.98));

        for (int y= -reach; y<=reach; ++y){
            for (int x= -reach; x<= reach; ++x){

                Group group = new Group();

                ObservableBooleanValue isHover = group.hoverProperty();
                Pos posOfTheTile = new Pos(x, y);
                ObservableValue<PlacedTile> observableTile = observableGameState
                        .map(gameState -> gameState.board().tileAt(posOfTheTile));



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
                                image = CellData.cache.computeIfAbsent(tileOnPos.id(), ImageLoader::normalImageForTile);
                                rotationDegrees = tileOnPos.rotation().degreesCW();
                                veil = !tileIds.isEmpty() && !tileIds.contains(tileOnPos.id()) ? Color.BLACK : Color.TRANSPARENT;
                            } else if (gs.board().insertionPositions().contains(posOfTheTile)
                                    && gs.nextAction().equals(GameState.Action.PLACE_TILE)) {
                                if (isHover.get()){
                                    image = CellData.cache.computeIfAbsent(gs.tileToPlace().id(), ImageLoader::normalImageForTile);


                                    veil = gs.board().canAddTile(
                                            new PlacedTile(gs.tileToPlace(),gs.currentPlayer(),rotation,posOfTheTile,null))
                                            ? Color.TRANSPARENT : Color.WHITE;
                                } else {
                                    image = emptyTileImage;
                                    veil = ColorMap.fillColor(Objects.requireNonNull(gs.currentPlayer()));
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
                        , observableIds
                        ,observableTile
                        ,observableRotation
                        ,isHover
                );

                observableTile.addListener((o,oldTile,newTile) -> {
                    if (oldTile==null) {
                        for (Occupant potential : newTile.potentialOccupants()) {
                            SVGPath tempPath = (SVGPath) new Icon().newFor(newTile.placer(), potential.kind());

                            tempPath.setId(potential.kind().equals(Occupant.Kind.PAWN) ?
                                    (STR."pawn_\{potential.zoneId()}") :
                                    (STR."hut_\{potential.zoneId()}"));

                            tempPath.visibleProperty().bind(observableOccupants.map(occupant -> occupant.contains(potential)));
                            tempPath.setRotate(newTile.rotation().negated().degreesCW());
                            tempPath.setOnMouseClicked(event -> {
                                if (event.isStillSincePress()) {
                                    occupantConsumer.accept(potential);
                                }
                            });
                            group.getChildren().add(tempPath);
                        }

                        for (Zone.Meadow meadowZone : newTile.meadowZones())
                            for (Animal animal : meadowZone.animals()) {
                                ImageView cancelled = new ImageView("marker.png");
                                cancelled.setFitHeight(ImageLoader.MARKER_FIT_SIZE);
                                cancelled.setFitWidth(ImageLoader.MARKER_FIT_SIZE);
                                cancelled.setId(STR."marker_\{animal.id()}");
                                cancelled.getStyleClass().add("marker");
                                cancelled.visibleProperty().bind(observableGameState.map(gameState ->
                                        gameState.board().cancelledAnimals().contains(animal)));
                                group.getChildren().add(cancelled);
                            }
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


                ColorInput foreGroundImage = new ColorInput(0, 0,ImageLoader.NORMAL_TILE_FIT_SIZE, ImageLoader.NORMAL_TILE_FIT_SIZE, null);

                foreGroundImage.paintProperty().bind(observableData.map(CellData::veil));

                blend.setTopInput(foreGroundImage);
                group.setEffect(blend);


                    group.setOnMouseClicked(event -> {

                            if (observableGameState.getValue().nextAction()== GameState.Action.PLACE_TILE
                                && observableGameState.getValue().board().canAddTile(
                                    new PlacedTile(observableGameState.getValue().tileToPlace(),
                                            observableGameState.getValue().currentPlayer(),
                                            observableRotation.getValue(),
                                            posOfTheTile,
                                            null))
                                    && event.getButton() == MouseButton.PRIMARY
                                    && event.isStillSincePress()) {
                                posConsumer.accept(posOfTheTile);
                            }
                            if (event.getButton() == MouseButton.SECONDARY
                                && event.isStillSincePress()) {
                                if (event.isAltDown())
                                    rotationConsume.accept(Rotation.RIGHT);
                                else
                                    rotationConsume.accept(Rotation.LEFT);
                            }
                        }
                );


                gridPane.add(group, x+reach,y+reach);


            }
        }
        scrollPane.setHvalue(0.5);
        scrollPane.setVvalue(0.5);
        return scrollPane;
    }



    private record CellData(Image dataImage, int rotation, Color veil) {
        public static Map<Integer, Image> cache = new HashMap<>();
    }
}