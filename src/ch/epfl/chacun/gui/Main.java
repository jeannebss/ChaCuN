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

import static ch.epfl.chacun.GameState.Action.OCCUPY_TILE;
import static ch.epfl.chacun.GameState.Action.RETAKE_PAWN;

/**
 * The main class of the ChaCuN application.
 */
public final class Main extends Application {

    /**
     * The main method of the ChaCuN application.
     *
     * @param args the arguments of the application
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * The start method of the ChaCuN application.
     *
     * @param primaryStage the primary stage of the application
     * @throws Exception if an exception occurs
     */
    @Override
    public void start(Stage primaryStage) throws Exception {

        // Set the title and the size of the primary stage
        primaryStage.setTitle("ChaCuN");
        primaryStage.setWidth(1440);
        primaryStage.setHeight(1080);

        // Get the parameters of the application and check their validity
        Parameters parameters = getParameters();
        List<String> players = parameters.getUnnamed();
        Preconditions.checkArgument(players.size() >= 2 && players.size() <= 5);

        // Create the map of players
        Map<PlayerColor, String> playersMap = new HashMap<>();
        List<PlayerColor> playerColors = PlayerColor.ALL.subList(0, players.size());
        for (String player : players) {
            playersMap.put(PlayerColor.ALL.get(players.indexOf(player)), player);
        }

        // Create the random generator with the seed if it exists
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

        // Create the shuffled tiles and split them into three groups (start, normal, menhir)
        List<Tile> shuffledTiles = new ArrayList<>(Tiles.TILES);
        Collections.shuffle(shuffledTiles, randomFactory);
        Map<Tile.Kind, List<Tile>> groups = shuffledTiles.stream().collect(Collectors.groupingBy(Tile::kind));

        List<Tile>  normalTiles = groups.get(Tile.Kind.NORMAL);
        List<Tile> menhirTiles = groups.get(Tile.Kind.MENHIR);
        List<Tile> startTiles = groups.get(Tile.Kind.START);

        // Create the game state with an initial deck of tiles, a text maker, and the map of players
        TileDecks decks = new TileDecks(startTiles, normalTiles, menhirTiles);
        TextMakerFr textMaker = new TextMakerFr(playersMap);
        GameState gameState = GameState.initial(playerColors, decks, textMaker);

        // Make the game state observable
        SimpleObjectProperty<GameState> observableGameState = new SimpleObjectProperty<>(gameState);

        // An observable value of the occupants made from the observable game state
        ObservableValue<Set<Occupant>> observableOccupants = observableGameState.map(gs -> {
            Set<Occupant> occupants = gs.board().occupants();
            if (gs.nextAction() == GameState.Action.OCCUPY_TILE) {
                occupants.addAll(gs.lastTilePotentialOccupants());
            }
            return occupants;
        });

        // An observable value of the rotation initialized to NONE
        SimpleObjectProperty<Rotation> observableRotation = new SimpleObjectProperty<>(Rotation.NONE);

        // An observable value of the messages made from the observable game state
        ObservableValue<List<MessageBoard.Message>> observableMessages = observableGameState
                .map(gs -> gs.messageBoard().messages());

        // An observable value of the text to display made from the observable game state
        ObservableValue<String> textToDisplay = observableGameState.map(gs -> {
            if (gs.nextAction() == RETAKE_PAWN) {
                return textMaker.clickToUnoccupy();
            } else if (gs.nextAction() == GameState.Action.OCCUPY_TILE) {
                return textMaker.clickToOccupy();
            }
            return "";
        });

        // The tiles to highlight and the observable list of all actions are initialized
        SimpleObjectProperty<Set<Integer>> tilesToHighlight = new SimpleObjectProperty<>(Set.of());
        SimpleObjectProperty<List<String>> observableListOfAllActions = new SimpleObjectProperty<>(List.of());

        //The consumers are created

        // The consumer of the rotation that updates the observable rotation
        Consumer<Rotation> rotationConsumer = r -> observableRotation
                .setValue(observableRotation.getValue().add(r));

        /** The consumer of the position that updates the observable game state, when the tile is placed, and
         *  the observable list of all actions.
         */
        Consumer<Pos> posConsumer = pos -> {
            GameState tempGameState = observableGameState.getValue();
            ActionEncoder.StateAction stateAction = ActionEncoder.withPlacedTile(
                    tempGameState,
                    new PlacedTile(tempGameState.tileToPlace(),
                            tempGameState.currentPlayer(),
                            observableRotation.getValue(),
                            pos));
            setGameAndAction(observableGameState, observableListOfAllActions, stateAction);
            observableRotation.set(Rotation.NONE);
        };

        /** The consumer of the occupant that updates the observable game state whether the occupant is placed
         * or removed, and the observable list of all actions if the action is valid.
         */
        Consumer<Occupant> occupantConsumer = occupant -> {
            GameState tempGameSate = observableGameState.getValue();
            ActionEncoder.StateAction stateAction = null;
            switch (tempGameSate.nextAction()) {
                case OCCUPY_TILE -> {
                    if (occupant == null || tempGameSate.lastTilePotentialOccupants().contains(occupant))
                        stateAction = ActionEncoder.withNewOccupant(tempGameSate, occupant);
                }
                case RETAKE_PAWN -> {
                    if (occupant == null || (occupant.kind()== Occupant.Kind.PAWN
                            && tempGameSate.board().tileWithId(Zone.tileId(occupant.zoneId()))
                            .placer() == observableGameState.getValue().currentPlayer()))
                        stateAction = ActionEncoder.withOccupantRemoved(tempGameSate, occupant);
                }
            }
            if (stateAction!=null) {
                setGameAndAction(observableGameState, observableListOfAllActions, stateAction);
            }
        };

        /** The consumer of the string that decodes and applies the action to the observable game state
         * if the action is not null.
         */
        Consumer<String> stringConsumer = string -> {
            ActionEncoder.StateAction stateAction = ActionEncoder
                    .decodeAndApply(observableGameState.getValue(), string);
            if (stateAction != null) {
                setGameAndAction(observableGameState, observableListOfAllActions, stateAction);
            }
        };

        // The first border pane is created
        BorderPane firstBorderPane = new BorderPane();

        // The board is created and all the observable values and consumers are passed to it
        Node board = BoardUI.create(12,
                observableGameState,
                observableRotation,
                observableOccupants,
                tilesToHighlight,
                rotationConsumer,
                posConsumer,
                occupantConsumer);
        firstBorderPane.setCenter(board);

        // The observable game state is updated with the starting tile placed to start the game
        observableGameState.setValue(observableGameState.getValue().withStartingTilePlaced());

        // The second border pane is created
        BorderPane secondBorderPane = new BorderPane();
        firstBorderPane.setRight(secondBorderPane);

        // The players UI is created and the observable game state and the text maker are passed to it
        Node playersUi = PlayersUI.create(observableGameState, textMaker);
        secondBorderPane.setTop(playersUi);

        // The message board is created and the observable messages and the tiles to highlight are passed to it
        Node messageBoard = MessageBoardUI.create(observableMessages, tilesToHighlight);

        // The message board is set to the center of the second border pane
        secondBorderPane.setCenter(messageBoard);

        // A vbox is created
        VBox vBox = new VBox();
        secondBorderPane.setBottom(vBox);

        // The Action UI is created and the observable list of all actions and the string consumer are passed to it
        Node actions = ActionUI.create(observableListOfAllActions, stringConsumer);

        // An observable value of the tile to place is initialized and bound to the observable game state
        SimpleObjectProperty<Tile> tileToPlace = new SimpleObjectProperty<>();
        tileToPlace.bind(observableGameState.map(GameState::tileToPlace));

        //TODO méthode privée pour instancier ?

        // An observable value of the remaining tiles is initialized and bound to the observable game state
        SimpleObjectProperty<Integer> remainingTilesNORMAL = new SimpleObjectProperty<>();
        remainingTilesNORMAL.bind(observableGameState.map(gs -> gs.tileDecks().deckSize(Tile.Kind.NORMAL)));

        // An observable value of the remaining menhir tiles is initialized and bound to the observable game state
        SimpleObjectProperty<Integer> remainingTilesMENHIR = new SimpleObjectProperty<>(decks.menhirTiles().size());
        remainingTilesMENHIR.bind(observableGameState.map(gs -> gs.tileDecks().deckSize(Tile.Kind.MENHIR)));

        // The deck UI is created and the tile to place, the remaining tiles, the text to display, and the occupant consumer are passed to it
        Node deck = DecksUI.create(tileToPlace, remainingTilesNORMAL, remainingTilesMENHIR, textToDisplay, occupantConsumer);
        vBox.getChildren().addAll(actions, deck);

        // The scene is created and set to the primary stage
        Scene scene = new Scene(firstBorderPane);
        primaryStage.setScene(scene);

        //TODO a ne pas mettre pour le rendu
        primaryStage.setFullScreen(true);
        primaryStage.show();
    }

    /** Set the observable game state and the observable list of all actions.
     *
     * @param observableGameState the observable game state
     * @param observableListOfAllActions the observable list of all actions
     * @param stateAction the state action
     */
    private static void setGameAndAction(SimpleObjectProperty<GameState> observableGameState,
                                         SimpleObjectProperty<List<String>> observableListOfAllActions,
                                         ActionEncoder.StateAction stateAction) {
        observableGameState.setValue(stateAction.gameState());
        List<String> temp = new ArrayList<>(observableListOfAllActions.getValue());
        temp.add(stateAction.base32());
        observableListOfAllActions.setValue(List.copyOf(temp));
    }
}