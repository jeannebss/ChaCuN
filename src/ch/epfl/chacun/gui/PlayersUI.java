package ch.epfl.chacun.gui;

import ch.epfl.chacun.GameState;
import ch.epfl.chacun.Occupant;
import ch.epfl.chacun.PlayerColor;
import ch.epfl.chacun.TextMaker;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import java.util.*;

/**
 * Final class that represents the UI of the players and their available occupants
 *
 * @author Jeanne
 * @author Guillaume
 */

public final class PlayersUI {

    private static final int RADIUS = 5;
    private static final double OPACITY_WHEN_NOT_IN_HAND = 0.1;
    private static final int OPACITY_WHEN_IN_HAND = 1;

    // Private constructor to prevent instantiation
    private PlayersUI(){}

    /** Creates a Node of type VBox representing the players' colors, their names, their points as well
     * as the available occupants. The points and the remaining occupants are automatically updated.
     *
     * @param observableGameState observable value of the game state.
     * @param textMaker text maker.
     * @return Node of type VBox
     */
    public static Node create(ObservableValue<GameState> observableGameState,
                              TextMaker textMaker){

        //vBox is created with its style and id
        VBox vbox = new VBox();
        vbox.getStylesheets().add("/players.css");
        vbox.setId("players");

        // Observable value of the points of the players
        ObservableValue<Map<PlayerColor, Integer>> playersPoints =
                observableGameState.map(gameState -> gameState.messageBoard().points());

        // For each player, a textFlow is created with the player's color, name, points and available occupants
        for (PlayerColor playerColor : observableGameState.getValue().players()){

            // TextFlow is created with its style class
            TextFlow textFlow = new TextFlow();
            textFlow.getStyleClass().add("player");

            // Circle is created with the player's color
            Circle circle = new Circle(RADIUS, ColorMap.fillColor(playerColor));

            // PointsText is created with the player's points
            ObservableValue<String> pointsText = playersPoints.map(map -> {
                        int points = map.getOrDefault(playerColor,0);
                        return STR." \{textMaker.playerName(playerColor)} : \{textMaker.points(points)}\n";
                    });

            // TextForPoints is created and bind to the pointsText
            Text textForPoints = new Text();
            textForPoints.textProperty().bind(pointsText);

            textFlow.getChildren().addAll(circle,textForPoints);

            //Creation of the Hut occupants
            createOccupants(Occupant.Kind.HUT, observableGameState,textFlow,playerColor);

            // Delimiter between the points and the occupants
            Text spaceText = new Text("   ");
            textFlow.getChildren().add(spaceText);

            // Creation of the Pawn occupants
            createOccupants(Occupant.Kind.PAWN, observableGameState,textFlow,playerColor);

            // Observable value of the current player
            ObservableValue<PlayerColor> currentPlayer = observableGameState.map(GameState::currentPlayer);

            // The first player gets the "current" style class
            if (playerColor == currentPlayer.getValue()){
                textFlow.getStyleClass().add("current");
            }

            //Updates the style class of the current player
            currentPlayer.addListener((o, oldPlayer, newPlayer) -> {
                    if (playerColor == newPlayer){
                        textFlow.getStyleClass().add("current");}
                    else if (playerColor == oldPlayer) {
                        textFlow.getStyleClass().remove("current");
                    }
            });

            vbox.getChildren().add(textFlow);
        }
        return vbox;
    }

    /** Method that creates the occupants of a player
     * Iterates over the number of occupants of a kind and creates the corresponding icon
     * The opacity of the icon is set to 0.1 if the player has no more available occupants of this kind
     * The icon is added to the text flow
     *
     * @param kind the kind of the occupant
     * @param observableGameState observable value of the game state
     * @param textFlow the text flow where the occupants are added
     * @param playerColor the color of the player
     */
    private static void createOccupants(Occupant.Kind kind,
                                        ObservableValue<GameState> observableGameState,
                                        TextFlow textFlow,
                                        PlayerColor playerColor){

        for (int i = 0; i < Occupant.occupantsCount(kind); ++i){

            int valueI = i;
            ObservableValue<Double> opacityProperty = observableGameState.map(gameState ->
                            gameState.freeOccupantsCount(playerColor, kind) <= valueI
                                    ? OPACITY_WHEN_NOT_IN_HAND : OPACITY_WHEN_IN_HAND);

            Node icon = Icon.newFor(playerColor, kind);
            icon.opacityProperty().bind(opacityProperty);
            textFlow.getChildren().add(icon);
        }
    }
}