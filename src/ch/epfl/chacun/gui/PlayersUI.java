package ch.epfl.chacun.gui;/*
 *	Author:      Guillaume, Jeanne
 *	Date:        19/04/2024
 */

import ch.epfl.chacun.GameState;
import ch.epfl.chacun.Occupant;
import ch.epfl.chacun.PlayerColor;
import ch.epfl.chacun.TextMaker;
import javafx.beans.Observable;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.*;

public class PlayersUI {

    private PlayersUI(){}

    public static Node create(ObservableValue<GameState> observableGameState, TextMaker textMaker){

        VBox vbox = new VBox();
        vbox.getStylesheets().add("/players.css");
        vbox.setId("players");

        // Valeur observable contenant les points des joueurs
        ObservableValue<Map<PlayerColor, Integer>> playersPoints = observableGameState.map(gameState -> gameState.messageBoard().points());

        //List<PlayerColor> playersInGame = new ArrayList<>();

        ObservableValue<PlayerColor> currentPlayerO = observableGameState.map(GameState::currentPlayer);
        currentPlayerO.addListener((o, oldPlayer, newPlayer) -> {
            System.out.println(oldPlayer + "get changed by" +newPlayer);
        });


        for (PlayerColor playerColor : PlayerColor.ALL){
            if (textMaker.playerName(playerColor) != null){
                //playersInGame.add(playerColor);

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

                //hut1,hut2,hut3,pawn1,pawn2,pawn3,pawn4,pawn5
                //ObservableValue<Occupant> occupant = observableGamestate.map(gameState -> {} );
                currentPlayerO.addListener((o, oldPlayer, newPlayer) -> {
                        if (playerColor == newPlayer){
                            textFlow.getStyleClass().add("current");}
                        else if (playerColor == oldPlayer) {
                            textFlow.getStyleClass().remove("current");
                        }

                });

                vbox.getChildren().add(textFlow);



            }
        }
        return vbox;
    }
}
