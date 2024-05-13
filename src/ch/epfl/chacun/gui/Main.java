package ch.epfl.chacun.gui;

import ch.epfl.chacun.*;
import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.util.*;
import java.util.function.Consumer;
import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;
import java.util.stream.Collectors;

public class Main extends Application {


    public void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {

        primaryStage.setTitle("ChaCuN");
        primaryStage.setWidth(1440);
        primaryStage.setHeight(1080);

        Parameters parameters = getParameters();
        List<String> players = parameters.getUnnamed();
        if (players.size() > 5 || players.size() < 2)
            throw new IllegalArgumentException();


        Map<PlayerColor, String> playersMap = Map.of();
        //TODO c'est pas beau trouver autre chose
        int count = 0;
        List<PlayerColor> playerColors = new ArrayList<>();
        for(String player : players) {
            playersMap.put(PlayerColor.ALL.get(count), player);
            playerColors.add(PlayerColor.ALL.get(count));
        }

        Map<String, String> seedMap = parameters.getNamed();
        RandomGenerator randomFactory;

        if (!seedMap.isEmpty()) {
            long seed = Long.parseUnsignedLong(seedMap.get("seed"));
            if (seed > (2 ^ 64 - 1)) {
                throw new IllegalArgumentException();
            }
            randomFactory = RandomGeneratorFactory.getDefault().create(seed);
        }else {
            randomFactory = RandomGeneratorFactory.getDefault().create();
        }

        List<Tile> shuffledTiles = List.copyOf(Tiles.TILES);
        Collections.shuffle(shuffledTiles, randomFactory);
        Map<Tile.Kind, List<Tile>> groups = shuffledTiles.stream().collect(Collectors.groupingBy(Tile::kind));

        List<Tile> normalTiles = groups.get(Tile.Kind.NORMAL);
        List<Tile> menhirTiles = groups.get(Tile.Kind.MENHIR);
        List<Tile> startTiles = groups.get(Tile.Kind.START);

        TileDecks decks = new TileDecks(startTiles, normalTiles, menhirTiles);
        TextMakerFr textMaker = new TextMakerFr(playersMap);
        GameState gameState = GameState.initial(playerColors, decks, textMaker);
        ObservableValue<GameState> observableGameState = new SimpleObjectProperty<>(gameState);

        ObservableValue<Set<Occupant>> observableOccupants = new SimpleObjectProperty<>(Set.of());

        ObservableValue<Rotation> observableRotation = new SimpleObjectProperty<>(Rotation.NONE);

        ObservableValue<Set<Integer>> observableIds = new SimpleObjectProperty<>(Set.of());


        Consumer<Rotation> rotationConsumer = r -> observableRotation.getValue().add(r);
        Consumer<Pos> posConsumer =  pos -> observableGameState.getValue().board().withNewTile(new PlacedTile(observableGameState.getValue().tileToPlace(),
                observableGameState.getValue().currentPlayer(),
                observableRotation.getValue(),
                pos,
                null));
        Consumer<Occupant> occupantConsumer = occupant -> observableOccupants.getValue().add(occupant);


        Node board = BoardUI.create(12,observableGameState,observableRotation,observableOccupants,observableIds,rotationConsumer,posConsumer,occupantConsumer);

        BorderPane firstBorderPane = new BorderPane();
        firstBorderPane.getChildren().add(board);

        Scene scene = new Scene(firstBorderPane);
        primaryStage.setScene(scene);
        primaryStage.show();

    }
}
