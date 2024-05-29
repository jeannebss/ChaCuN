package ch.epfl.chacun.gui;

import ch.epfl.chacun.*;
import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.*;
import java.util.function.Consumer;
import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;
import java.util.stream.Collectors;

import static ch.epfl.chacun.GameState.Action.RETAKE_PAWN;

public final class Main extends Application {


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
        for (String player : players) {
            playersMap.put(PlayerColor.ALL.get(players.indexOf(player)), player);
        }

        Map<String, String> seedMap = parameters.getNamed();
        RandomGenerator randomFactory;

        if (!seedMap.isEmpty()) {
            long seed = Long.parseUnsignedLong(seedMap.get("seed"));
            randomFactory = RandomGeneratorFactory.getDefault().create(seed);
        } else {
            randomFactory = RandomGeneratorFactory.getDefault().create();
        }

        //TileDecks tileDecks = new TileDecks(
//                List.of(Tiles.TILES.get(56)),
//                List.of(Tiles.TILES.get(3), Tiles.TILES.get(4), Tiles.TILES.get(5), Tiles.TILES.get(6), Tiles.TILES.get(7), Tiles.TILES.get(11), Tiles.TILES.get(1)),
//                List.of(Tiles.TILES.get(93)));

//        //LogBoat limit
        /*TileDecks decks = new TileDecks( //todo : cancel token de merde
                List.of(Tiles.TILES.get(56)),
                List.of( Tiles.TILES.get(14), Tiles.TILES.get(1), Tiles.TILES.get(60)),
                List.of(Tiles.TILES.get(93)));*/

//        //Chaman Deck
        /*TileDecks decks = new TileDecks(
                List.of(Tiles.TILES.get(56)),
                List.of(Tiles.TILES.get(36), Tiles.TILES.get(35), Tiles.TILES.get(27), Tiles.TILES.get(39), Tiles.TILES.get(37)),
                List.of(Tiles.TILES.get(88)));*/

//////        //Hunting trap full animaux
        /*TileDecks decks = new TileDecks(
                List.of(Tiles.TILES.get(56)),
                List.of(Tiles.TILES.get(61), Tiles.TILES.get(62), Tiles.TILES.get(15), Tiles.TILES.get(35), Tiles.TILES.get(16), Tiles.TILES.get(36),  Tiles.TILES.get(37), Tiles.TILES.get(76), Tiles.TILES.get(64), Tiles.TILES.get(68), Tiles.TILES.get(1)),
                List.of(Tiles.TILES.get(94)));*/

//        //Hunting trap no animal

                /*TileDecks decks = new TileDecks(  //todo check pb animaux cancel (pas de point good)
                    List.of(Tiles.TILES.get(56)),
                    List.of(Tiles.TILES.get(4), Tiles.TILES.get(3), Tiles.TILES.get(15), Tiles.TILES.get(46), Tiles.TILES.get(29), Tiles.TILES.get(12), Tiles.TILES.get(18), Tiles.TILES.get(1), Tiles.TILES.get(37)),
                    List.of(Tiles.TILES.get(94)));*/

//        //Hunting trap tiger
        /*TileDecks decks = new TileDecks(
                List.of(Tiles.TILES.get(56)),
                List.of(Tiles.TILES.get(61), Tiles.TILES.get(62), Tiles.TILES.get(18), Tiles.TILES.get(35), Tiles.TILES.get(16), Tiles.TILES.get(36),  Tiles.TILES.get(37), Tiles.TILES.get(31), Tiles.TILES.get(64), Tiles.TILES.get(68), Tiles.TILES.get(1)),
                List.of(Tiles.TILES.get(94)));*/

//        //Pit trap full animaux
        /*TileDecks decks = new TileDecks(
                List.of(Tiles.TILES.get(56)),
                List.of(Tiles.TILES.get(61), Tiles.TILES.get(62), Tiles.TILES.get(15), Tiles.TILES.get(35), Tiles.TILES.get(16), Tiles.TILES.get(36),  Tiles.TILES.get(37), Tiles.TILES.get(76), Tiles.TILES.get(64), Tiles.TILES.get(68), Tiles.TILES.get(1)),
                List.of(Tiles.TILES.get(92)));

//        //Pit trap tiger et PitFire
        TileDecks decks = new TileDecks(
                List.of(Tiles.TILES.get(56)),
                List.of(Tiles.TILES.get(61), Tiles.TILES.get(62), Tiles.TILES.get(18), Tiles.TILES.get(35), Tiles.TILES.get(16), Tiles.TILES.get(36),  Tiles.TILES.get(37), Tiles.TILES.get(31), Tiles.TILES.get(64), Tiles.TILES.get(68), Tiles.TILES.get(15), Tiles.TILES.get(26)),
                List.of(Tiles.TILES.get(92), Tiles.TILES.get(85)));

//        //Logboat Deck Normale
//        TileDecks tileDecks = new TileDecks(
//                List.of(Tiles.TILES.get(56)),
//                List.of(Tiles.TILES.get(3), Tiles.TILES.get(4), Tiles.TILES.get(5), Tiles.TILES.get(6), Tiles.TILES.get(7), Tiles.TILES.get(11), Tiles.TILES.get(1)),
//                List.of(Tiles.TILES.get(91)));


        */
        List<Tile> shuffledTiles = new ArrayList<>(Tiles.TILES);

        Collections.shuffle(shuffledTiles, randomFactory);
        Map<Tile.Kind, List<Tile>> groups = shuffledTiles.stream().collect(Collectors.groupingBy(Tile::kind));

        List<Tile>  normalTiles = groups.get(Tile.Kind.NORMAL);
        List<Tile> menhirTiles = groups.get(Tile.Kind.MENHIR);
        List<Tile> startTiles = groups.get(Tile.Kind.START);

        TileDecks decks = new TileDecks(startTiles, normalTiles, menhirTiles);
        TextMakerFr textMaker = new TextMakerFr(playersMap);
        GameState gameState = GameState.initial(playerColors, decks, textMaker);

        // les ObservableValues
        SimpleObjectProperty<GameState> observableGameState = new SimpleObjectProperty<>(gameState);

        ObservableValue<Set<Occupant>> observableOccupants = observableGameState.map(gs -> {
            Set<Occupant> occ = gs.board().occupants();
            if (gs.nextAction() == GameState.Action.OCCUPY_TILE) {
                occ.addAll(gs.lastTilePotentialOccupants());
            }
            return occ;
        });

        SimpleObjectProperty<Rotation> observableRotation = new SimpleObjectProperty<>(Rotation.NONE);

        ObservableValue<List<MessageBoard.Message>> observableMessages = observableGameState.map(gs -> gs.messageBoard().messages());

        ObservableValue<String> textToDisplay = observableGameState.map(gs -> {
            if (gs.nextAction() == RETAKE_PAWN) {
                return textMaker.clickToUnoccupy();
            } else if (gs.nextAction() == GameState.Action.OCCUPY_TILE) {
                return textMaker.clickToOccupy();
            }
            return "";
        });

        SimpleObjectProperty<Set<Integer>> tilesToHighlight = new SimpleObjectProperty<>(Set.of());
        SimpleObjectProperty<List<String>> observableListOfAllActions = new SimpleObjectProperty<>(List.of());

        // Les consumers

        Consumer<Rotation> rotationConsumer = r -> observableRotation.setValue(observableRotation.getValue().add(r));

        Consumer<Pos> posConsumer = pos -> {
            GameState tempGameState = observableGameState.getValue();
            ActionEncoder.StateAction stateAction = ActionEncoder.withPlacedTile(tempGameState, new PlacedTile(tempGameState.tileToPlace(),
                    tempGameState.currentPlayer(),
                    observableRotation.getValue(),
                    pos));
            setGameAndAction(observableGameState, observableListOfAllActions, stateAction);
            observableRotation.set(Rotation.NONE);
        };

        Consumer<Occupant> occupantConsumer = occupant -> {
            GameState tempGameSate = observableGameState.getValue();
            ActionEncoder.StateAction stateAction = null;
            switch (tempGameSate.nextAction()) {
                case OCCUPY_TILE -> {
                    if (occupant ==null || observableGameState.getValue().lastTilePotentialOccupants().contains(occupant))
                        stateAction = ActionEncoder.withNewOccupant(tempGameSate, occupant);
                }
                case RETAKE_PAWN -> {
                    if (occupant==null || (occupant.kind()== Occupant.Kind.PAWN && observableGameState.getValue().board().tileWithId(Zone.tileId(occupant.zoneId())).placer() == observableGameState.getValue().currentPlayer()))
                        stateAction = ActionEncoder.withOccupantRemoved(tempGameSate, occupant);
                }
            }
            if (stateAction!=null) {
                setGameAndAction(observableGameState, observableListOfAllActions, stateAction);
            }
        };

        Consumer<String> stringConsumer = string -> {
            ActionEncoder.StateAction stateAction = ActionEncoder.decodeAndApply(observableGameState.getValue(), string);
            if (stateAction != null) {
                setGameAndAction(observableGameState, observableListOfAllActions, stateAction);
            }
        };

        BorderPane firstBorderPane = new BorderPane();

        Node board = BoardUI.create(12,
                observableGameState,
                observableRotation,
                observableOccupants,
                tilesToHighlight,
                rotationConsumer,
                posConsumer,
                occupantConsumer);
        firstBorderPane.setCenter(board);


//TODO ca permet de poser la première tuile sans poser de pb
        observableGameState.setValue(observableGameState.getValue().withStartingTilePlaced());

        BorderPane secondBorderPane = new BorderPane();
        firstBorderPane.setRight(secondBorderPane);

        Node playersUi = PlayersUI.create(observableGameState, textMaker);
        secondBorderPane.setTop(playersUi);


        Node messageBoard = MessageBoardUI.create(observableMessages, tilesToHighlight);

        secondBorderPane.setCenter(messageBoard);

        VBox vBox = new VBox();
        secondBorderPane.setBottom(vBox);

        Node actions = ActionUI.create(observableListOfAllActions, stringConsumer);

        SimpleObjectProperty<Tile> tileToPlace = new SimpleObjectProperty<>();
        tileToPlace.bind(observableGameState.map(GameState::tileToPlace));

        SimpleObjectProperty<Integer> remainingTilesNORMAL = new SimpleObjectProperty<>();
        remainingTilesNORMAL.bind(observableGameState.map(gs -> gs.tileDecks().deckSize(Tile.Kind.NORMAL)));

        SimpleObjectProperty<Integer> remainingTilesMENHIR = new SimpleObjectProperty<>(decks.menhirTiles().size());
        remainingTilesMENHIR.bind(observableGameState.map(gs -> gs.tileDecks().deckSize(Tile.Kind.MENHIR)));


        Node deck = DecksUI.create(tileToPlace, remainingTilesNORMAL, remainingTilesMENHIR, textToDisplay, occupantConsumer);
        vBox.getChildren().addAll(actions, deck);

        Scene scene = new Scene(firstBorderPane);
        primaryStage.setScene(scene);

        //TODO a ne pas mettre pour le rendu
        primaryStage.setFullScreen(true);
        primaryStage.show();
    }

    private static void setGameAndAction(SimpleObjectProperty<GameState> observableGameState,
                                         SimpleObjectProperty<List<String>> observableListOfAllActions,
                                         ActionEncoder.StateAction stateAction) {
        observableGameState.setValue(stateAction.gameState());
        List<String> temp = new ArrayList<>(observableListOfAllActions.getValue());
        temp.add(stateAction.base32());
        observableListOfAllActions.setValue(List.copyOf(temp));
    }
}
