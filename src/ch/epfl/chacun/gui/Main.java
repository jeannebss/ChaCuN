package ch.epfl.chacun.gui;

import ch.epfl.chacun.*;
import javafx.application.Application;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.*;
import java.util.function.Consumer;
import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Main extends Application {


    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {

        primaryStage.setTitle("ChaCuN");
        primaryStage.setWidth(1440);
        primaryStage.setHeight(1080);

        Parameters parameters = getParameters();
        List<String> players = parameters.getUnnamed();
        if (players.size() > 5 || players.size() < 2) {
            throw new IllegalArgumentException();
        }


        Map<PlayerColor, String> playersMap = new HashMap<>();
        List<PlayerColor> playerColors = PlayerColor.ALL.subList(0, players.size());
        for(String player : players) {
            playersMap.put(PlayerColor.ALL.get(players.indexOf(player)), player);
        }

        Map<String, String> seedMap = parameters.getNamed();
        RandomGenerator randomFactory;

        if (!seedMap.isEmpty()) {
            long seed = Long.parseUnsignedLong(seedMap.get("seed"));
            randomFactory = RandomGeneratorFactory.getDefault().create(seed);
        }else {
            randomFactory = RandomGeneratorFactory.getDefault().create();
        }

        List<Tile> shuffledTiles = new ArrayList<>(Tiles.TILES);
        Collections.shuffle(shuffledTiles, randomFactory);
        Map<Tile.Kind, List<Tile>> groups = shuffledTiles.stream().collect(Collectors.groupingBy(Tile::kind));

        List<Tile> normalTiles = groups.get(Tile.Kind.NORMAL);
        List<Tile> menhirTiles = groups.get(Tile.Kind.MENHIR);
        List<Tile> startTiles = groups.get(Tile.Kind.START);

        TileDecks decks = new TileDecks(startTiles, normalTiles, menhirTiles);
        TextMakerFr textMaker = new TextMakerFr(playersMap);
        GameState gameState = GameState.initial(playerColors, decks, textMaker);

        // les ObservableValues
        SimpleObjectProperty<GameState> observableGameState = new SimpleObjectProperty<>(gameState.withStartingTilePlaced());

        SimpleObjectProperty<Set<Occupant>> observableOccupants = new SimpleObjectProperty<>(Set.of());

        SimpleObjectProperty<Rotation> observableRotation = new SimpleObjectProperty<>(Rotation.NONE);

        //SimpleObjectProperty<Set<Integer>> observableIds = new SimpleObjectProperty<>(Set.of());

        SimpleObjectProperty<List<MessageBoard.Message>> observableMessages = new SimpleObjectProperty<>(List.of());
        observableMessages.bind(observableGameState.map(gameStates -> gameStates.messageBoard().messages()));

        observableGameState.addListener((o,old,newOne)-> {
            if (newOne.nextAction()== GameState.Action.RETAKE_PAWN){
                List<MessageBoard.Message> temp = observableMessages.getValue();
                temp.add(new MessageBoard.Message(
                        textMaker.clickToUnoccupy(),
                        0,
                        Set.of(Objects.requireNonNull(newOne.currentPlayer())),
                        Set.of(old.tileToPlace().id())
                ));
                observableMessages.setValue(temp);
            }
        });

        ObjectProperty<Set<Integer>> tilesToHighlight = new SimpleObjectProperty<>(Set.of());

        SimpleObjectProperty<List<String>> observableListOfAllActions = new SimpleObjectProperty<>(List.of());


        // Les consumers

        Consumer<Rotation> rotationConsumer = r -> observableRotation.setValue(observableRotation.getValue().add(r));

        Consumer<Pos> posConsumer =  pos -> {
            GameState tempGameState = observableGameState.getValue();
            observableGameState.setValue(tempGameState.withPlacedTile(new PlacedTile(tempGameState.tileToPlace(),
                    tempGameState.currentPlayer(),
                    observableRotation.getValue(),
                    pos)));

            if(observableGameState.getValue().nextAction() == GameState.Action.OCCUPY_TILE){
                Set<Occupant> newVisibleOccupants = observableGameState.getValue().board().occupants();
                newVisibleOccupants.addAll(observableGameState.getValue().lastTilePotentialOccupants());
                observableOccupants.setValue(newVisibleOccupants);
            }
        };
        Consumer<Occupant> occupantConsumer = occupant -> {
            if(observableGameState.getValue().nextAction() == GameState.Action.OCCUPY_TILE)
                observableGameState.setValue(observableGameState.getValue().withNewOccupant(occupant));
            else if (observableGameState.getValue().nextAction()== GameState.Action.RETAKE_PAWN)
                observableGameState.setValue(observableGameState.getValue().withOccupantRemoved(occupant));
            observableOccupants.setValue(observableGameState.getValue().board().occupants());
        };

        Consumer<String> stringConsumer = string -> {
            ActionEncoder.StateAction stateAction = ActionEncoder.decodeAndApply(observableGameState.getValue(), string);
            if (stateAction!=null){
                observableGameState.setValue(stateAction.gameState());
                List<String > temp = new ArrayList<>(observableListOfAllActions.getValue());
                temp.add(stateAction.base32());
                observableListOfAllActions.setValue(temp);
            }
        };




        BorderPane firstBorderPane = new BorderPane();

        Node board = BoardUI.create(12,observableGameState,observableRotation,observableOccupants,tilesToHighlight,rotationConsumer,posConsumer,occupantConsumer);
        firstBorderPane.setCenter(board);

        BorderPane secondBorderPane = new BorderPane();
        firstBorderPane.setRight(secondBorderPane);

        Node playersUi = PlayersUI.create(observableGameState, textMaker);
        secondBorderPane.setTop(playersUi);


        Node messageBoard = MessageBoardUI.create(observableMessages,tilesToHighlight);
        secondBorderPane.setCenter(messageBoard);

        VBox vBox = new VBox();
        secondBorderPane.setBottom(vBox);

        Node actions = ActionsUI.create(observableListOfAllActions, stringConsumer);

        SimpleObjectProperty<Tile> tileToPlace = new SimpleObjectProperty<>();
        tileToPlace.bind(observableGameState.map(GameState::tileToPlace));

        SimpleObjectProperty<Integer> remainingTilesNORMAL = new SimpleObjectProperty<>();
        remainingTilesNORMAL.bind(observableGameState.map(gs-> gs.tileDecks().deckSize(Tile.Kind.NORMAL)));

        SimpleObjectProperty<Integer> remainingTilesMENHIR = new SimpleObjectProperty<>(menhirTiles.size());
        remainingTilesMENHIR.bind(observableGameState.map(gs-> gs.tileDecks().deckSize(Tile.Kind.MENHIR)));

        SimpleObjectProperty<String> textToDisplay = new SimpleObjectProperty<>("");
        //textToDisplay.bind(observableGameState.map(gs-> gs.))


        Node deck = DecksUI.create(tileToPlace,remainingTilesNORMAL,remainingTilesMENHIR,textToDisplay,occupantConsumer);
        vBox.getChildren().addAll(actions,deck);

        Scene scene = new Scene(firstBorderPane);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}

