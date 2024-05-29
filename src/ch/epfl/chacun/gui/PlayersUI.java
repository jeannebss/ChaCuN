package ch.epfl.chacun.gui;/*
 *	Author:      Guillaume, Jeanne
 *	Date:        19/04/2024
 */

import ch.epfl.chacun.GameState;
import ch.epfl.chacun.Occupant;
import ch.epfl.chacun.PlayerColor;
import ch.epfl.chacun.TextMaker;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.*;

/** Class de l'interface utilisateur qui représente les joueurs et leurs occupands disponibles
 * @author Jeanne
 * @author Guillaume
 */
public final class PlayersUI {

    private PlayersUI(){}

    /**
     *
     * @param observableGameState version observable de l'état actuel de la partie
     * @param textMaker générateur de text.
     *
     * @return un Node de type VBox qui affiche les La couleur des joueurs, leur nom, leurs points ainsi que les occupants
     *          disponibles. Les points se mettent automatiquement à jour et les occupants restants aussi.
     */
    public static Node create(ObservableValue<GameState> observableGameState, TextMaker textMaker){

        VBox vbox = new VBox();
        vbox.getStylesheets().add("/players.css");
        vbox.setId("players");

        // Valeur observable contenant les points des joueurs
        ObservableValue<Map<PlayerColor, Integer>> playersPoints = observableGameState.map(gameState -> gameState.messageBoard().points());


        for (PlayerColor playerColor : observableGameState.getValue().players()){
                TextFlow textFlow = new TextFlow();
                textFlow.getStyleClass().add("player");

                Circle circle = new Circle(5, ColorMap.fillColor(playerColor));

                ObservableValue<String> pointsText = playersPoints.map((map) -> {
                            int points = map.getOrDefault(playerColor,0);
                            return STR." \{textMaker.playerName(playerColor)} : \{points} \{points == 0 || points == 1 ? "point" : "points"} \n";
                        });

                Text textForPoints = new Text();
                textForPoints.textProperty().bind(pointsText);

                textFlow.getChildren().addAll(circle,textForPoints);

                for (int i = 1; i <= 3; ++i){
                    int valueI = i;
                    ObservableValue<Double> hut =
                            observableGameState.map(gameState -> gameState.freeOccupantsCount(playerColor, Occupant.Kind.HUT)< valueI ? 0.1 : 1);
                    SVGPath hutIcon = (SVGPath) new Icon().newFor(playerColor, Occupant.Kind.HUT);
                    hutIcon.opacityProperty().bind(hut);
                    textFlow.getChildren().add(hutIcon);
                }

                /**
                 ObjectProperty<SVGPath> pawn1Property = new SimpleObjectProperty<>();
                 pawn1Property.set(hut1);
                 pawn1Property.addListener((o,oldHut,newHut) -> hut1.);
                 */
                //TODO peut etre faire une méthode qui permet d'éviter la duplication des deux boules for au dessus et en dessous
                Text spaceText = new Text("   ");
                textFlow.getChildren().add(spaceText);

                for (int i = 1; i <= 5; ++i){
                    int finalI = i;
                    ObservableValue<Double> pawn =
                            observableGameState.map(gameState -> gameState.freeOccupantsCount(playerColor, Occupant.Kind.PAWN)< finalI ? 0.1 : 1);
                    SVGPath pawnIcon = (SVGPath) new Icon().newFor(playerColor, Occupant.Kind.PAWN);
                    pawnIcon.opacityProperty().bind(pawn);
                    textFlow.getChildren().add(pawnIcon);
                }


                ObservableValue<PlayerColor> currentPlayerO = observableGameState.map(GameState::currentPlayer);

            if (playerColor == observableGameState.getValue().currentPlayer()){
                textFlow.getStyleClass().add("current");
            }
                currentPlayerO.addListener((o, oldPlayer, newPlayer) -> {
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
}
