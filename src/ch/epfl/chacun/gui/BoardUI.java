package ch.epfl.chacun.gui;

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
import java.util.*;
import java.util.function.Consumer;
import static ch.epfl.chacun.GameState.Action.PLACE_TILE;
import static ch.epfl.chacun.gui.ImageLoader.*;

/**
 * Finale class of the user interface of the game board.
 * It creates the board of the game, with the tiles and the occupants.
 * @author Jeanne
 * @author Guillaume
 */

public final class BoardUI {

    //intensity of the color gray for empty cells
    private static final double GRAY_INTENTITY = 0.98;
    //center value for board height
    private static final double TO_CENTER_H = 0.5;
    // center value for board width
    private static final double TO_CENTER_V = 0.5;
    // opacity of the blend
    private final static double BLEND_OPACITY = 0.5;

    // Private constructor to prevent instantiation
    private BoardUI(){}



    /**
     * Creates the board of the game.
     * Iterates over the board and creates a group for each cell.
     *
     * @param reach the distance from the center of the board to the edge.
     * @param observableGameState the observable value of the current game state.
     * @param observableRotation the observable value of the current rotation.
     * @param observableOccupants the observable value of the current occupants.
     * @param observableIds the observable value of the current ids.
     * @param rotationConsume consumer taking a value of type Rotation called when the player wants to rotate
     * @param posConsumer consumer taking a value of type Pos called when the player wants to place a tile.
     * @param occupantConsumer consumer taking a value of type Occupant called when the player wants to place an occupant.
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

        Preconditions.checkArgument(reach>0);

        // Creation of the gridPane and the scrollPane
        GridPane gridPane= new GridPane();
        gridPane.setId("board-grid");

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setId("board-scroll-pane");
        scrollPane.getStylesheets().add("board.css");
        scrollPane.setContent(gridPane);

        // Creation of the empty tile image
        WritableImage emptyTileImage = new WritableImage(1, 1);
        emptyTileImage
                .getPixelWriter()
                .setColor(0, 0, Color.gray(GRAY_INTENTITY));

        // Iteration over the board
        for (int y = -reach; y <= reach; ++y){
            for (int x = -reach; x <= reach; ++x){

                // Creation of the group
                Group group = new Group();

                Pos posOfTheTile = new Pos(x, y);

                // Creation of the observable values
                ObservableBooleanValue isHover = group.hoverProperty();
                ObservableValue<PlacedTile> observableTile = observableGameState
                        .map(gameState -> gameState.board().tileAt(posOfTheTile));
                ObservableValue<CellData> observableData =
                        Bindings.createObjectBinding(()-> {

                            //get the values of the observable values
                            GameState gs = observableGameState.getValue();
                            Set<Integer> tileIds = observableIds.getValue();
                            Rotation rotation = observableRotation.getValue();
                            PlacedTile tileOnPos = observableTile.getValue();

                            Image image;
                            int rotationDegrees;
                            Color veil;

                            //case when the tile is on the position
                            if (tileOnPos != null) {
                                image = CellData
                                        .cache
                                        .computeIfAbsent(tileOnPos.id(), ImageLoader::normalImageForTile);
                                rotationDegrees = tileOnPos.rotation().degreesCW();
                                veil = !tileIds.isEmpty() && !tileIds.contains(tileOnPos.id()) ?
                                        Color.BLACK : Color.TRANSPARENT;
                            }
                            //case when the tile is in the hand of the player
                            else if (gs.board().insertionPositions().contains(posOfTheTile)
                                    && gs.nextAction().equals(PLACE_TILE)) {
                                if (isHover.get()){
                                    image = CellData
                                            .cache
                                            .computeIfAbsent(gs.tileToPlace().id(), ImageLoader::normalImageForTile);
                                    veil = gs.board().canAddTile(new PlacedTile(gs.tileToPlace(),
                                            gs.currentPlayer(),rotation,posOfTheTile))
                                    ? Color.TRANSPARENT : Color.WHITE;
                                } else {
                                    image = emptyTileImage;
                                    veil = ColorMap.fillColor(Objects.requireNonNull(gs.currentPlayer()));
                                }
                                rotationDegrees = rotation.degreesCW();
                            }
                            // default case
                            else {
                                image = emptyTileImage;
                                rotationDegrees = Rotation.NONE.degreesCW();
                                veil = Color.TRANSPARENT;
                            }

                            return new CellData(image,
                                                rotationDegrees,
                                                veil
                            );
                        }
                        ,observableGameState
                        ,observableIds
                        ,observableTile
                        ,observableRotation
                        ,isHover
                );

                // Listener to update the group when the tile changes
                observableTile.addListener((o,oldTile,newTile) -> {
                    if (oldTile == null) {

                        /** Creation of the potential occupants of the new tile
                         * Set the id and bind the visible property to the observable occupants
                         * Set the rotation of the potential occupants by negating the rotation of the tile
                         * Call the consumer when the player clicks on the potential occupant
                         * */
                        for (Occupant potential : newTile.potentialOccupants()) {
                            Node tempPath = Icon.newFor(newTile.placer(), potential.kind());

                            tempPath.setId(potential.kind().equals(Occupant.Kind.PAWN) ?
                                    (STR."pawn_\{potential.zoneId()}") :
                                    (STR."hut_\{potential.zoneId()}"));

                            tempPath.visibleProperty().bind(observableOccupants
                                    .map(occupant -> occupant.contains(potential)));

                            tempPath.setRotate(newTile.rotation().negated().degreesCW());

                            tempPath.setOnMouseClicked(event -> {
                                if (event.isStillSincePress()) {
                                    occupantConsumer.accept(potential);
                                }
                            });
                            group.getChildren().add(tempPath);
                        }

                        /** Creation of the markers of the new tile
                         * Set the id, and bind the visible property to the cancelled animals on the board
                         * */
                        for (Zone.Meadow meadowZone : newTile.meadowZones())

                            for (Animal animal : meadowZone.animals()) {
                                ImageView cancelled = createAndFit(MARKER_FIT_SIZE);
                                cancelled.setId(STR."marker_\{animal.id()}");
                                cancelled.getStyleClass().add("marker");
                                cancelled.visibleProperty().bind(observableGameState
                                        .map(gameState -> gameState.board().cancelledAnimals().contains(animal)));
                                group.getChildren().add(cancelled);
                            }
                    }
                });
                // Bind the rotation of the group to the rotation of the CellData
                group.rotateProperty().bind(observableData.map(CellData::rotation));

                //Create the image view, bind its property to the CellData and add it to the group
                ImageView imageView = createAndFit(NORMAL_TILE_FIT_SIZE);
                imageView.imageProperty().bind(observableData.map(CellData::dataImage));
                group.getChildren().add(imageView);

                //Create the blend and set the opacity
                Blend blend = new Blend(BlendMode.SRC_OVER);
                blend.setOpacity(BLEND_OPACITY);

                //Create the color input, set its size and bind its property to the veil of the CellData
                ColorInput foreGroundImage = new ColorInput(
                        0, 0, NORMAL_TILE_FIT_SIZE, NORMAL_TILE_FIT_SIZE, null);
                foreGroundImage.paintProperty().bind(observableData.map(CellData::veil));

                /** creates an observable value of the blend for the group depending on the veil of the cell
                 * it only returns the blend if the group has something in it.
                 * it reduces the calculations of the computer in order to make the board more fluid.
                 *
                 */
                ObservableValue<Blend> blendObs = observableData.map(cellData -> {
                    if (cellData.veil != Color.TRANSPARENT)
                        return blend;
                    else return null;
                });

                blend.setTopInput(foreGroundImage);
                group.effectProperty().bind(blendObs);

                /** When the player clicks on the group, call the posConsumer if the tile can be placed
                 * If the player right clicks, call the rotationConsumer with the right rotation
                 * else call the rotationConsumer with the left rotation
                 */
                group.setOnMouseClicked(event -> {
                    if (event.isStillSincePress()) {
                        GameState currentGameState = observableGameState.getValue();
                        boolean canPlace = (currentGameState.nextAction() == GameState.Action.PLACE_TILE
                                && currentGameState.board().canAddTile(
                                new PlacedTile(currentGameState.tileToPlace(),
                                        currentGameState.currentPlayer(),
                                        observableRotation.getValue(),
                                        posOfTheTile)));
                        //Case when the player uses the left click
                        //TODO faire boolean
                        if (canPlace && event.getButton() == MouseButton.PRIMARY) {
                            posConsumer.accept(posOfTheTile);
                        }
                        //Case when the right click is used
                        else if (event.getButton() == MouseButton.SECONDARY) {
                            rotationConsume.accept ( event.isAltDown() ? Rotation.RIGHT : Rotation.LEFT);
                        }
                    }
                }
            );
            gridPane.add(group, x+reach,y+reach);
            }
        }
        //Set the scrollPane to the center
        scrollPane.setHvalue(TO_CENTER_H);
        scrollPane.setVvalue(TO_CENTER_V);
        return scrollPane;
    }

    /**
     * Private record to store the data of a cell.
     * Contains a cache to store the images of the cells.
     * @param dataImage the image of the cell
     * @param rotation the rotation of the cell
     * @param veil the veil of the cell
     */
    private record CellData(Image dataImage, int rotation, Color veil) {

        //Cache to store the images of the cells, with the id of the tile as key
        public static Map<Integer, Image> cache = new HashMap<>();
    }
}