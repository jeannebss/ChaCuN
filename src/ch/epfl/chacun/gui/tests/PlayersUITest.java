package ch.epfl.chacun.gui.tests;/*
 *	Author:      Jeanne
 *	Date:        23/04/2024
 */


import ch.epfl.chacun.*;
import ch.epfl.chacun.gui.PlayersUI;
import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;


import java.util.Map;
import java.util.stream.Collectors;
import ch.epfl.chacun.Tiles;

public final class PlayersUITest extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        var playerNames = Map.of(PlayerColor.RED, "Rose",
                PlayerColor.BLUE, "Bernard",
                PlayerColor.GREEN, "Lucie",
                PlayerColor.YELLOW, "Raymond");

        var playerColors = playerNames.keySet().stream()
                .sorted()
                .toList();

        var tilesByKind = Tiles.TILES.stream()
                .collect(Collectors.groupingBy(Tile::kind));
        var tileDecks =
                new TileDecks(tilesByKind.get(Tile.Kind.START),
                        tilesByKind.get(Tile.Kind.NORMAL),
                        tilesByKind.get(Tile.Kind.MENHIR));

        var textMaker = new TextMakerFr(playerNames);

        var gameState =
                GameState.initial(playerColors,
                        tileDecks,
                        textMaker);

        var gameStateO = new SimpleObjectProperty<>(gameState);

        var playersNode = PlayersUI.create(gameStateO, textMaker);



        gameStateO.set(gameStateO.get().withStartingTilePlaced());
        gameStateO.set(gameStateO.get().withPlacedTile(new PlacedTile(Tiles.TILES.get(54), gameStateO.get().currentPlayer(),
                Rotation.NONE, new Pos(1, 0))));
        gameStateO.set(gameStateO.get().withNewOccupant(new Occupant(Occupant.Kind.PAWN, 54_0)));

        gameStateO.set(gameStateO.get().withPlacedTile(new PlacedTile(Tiles.TILES.getFirst(), gameStateO.get().currentPlayer(),
                Rotation.RIGHT, new Pos(-1, 0))));
        gameStateO.set(gameStateO.get().withNewOccupant(new Occupant(Occupant.Kind.PAWN, 1)));

        var rootNode = new BorderPane(playersNode);
        primaryStage.setScene(new Scene(rootNode));

        primaryStage.setTitle("ChaCuN test");
        primaryStage.show();
    }
}