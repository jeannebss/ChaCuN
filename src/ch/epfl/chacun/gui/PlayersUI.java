package ch.epfl.chacun.gui;/*
 *	Author:      Guillaume, Jeanne
 *	Date:        19/04/2024
 */

import ch.epfl.chacun.GameState;
import ch.epfl.chacun.Occupant;
import ch.epfl.chacun.PlayerColor;
import ch.epfl.chacun.TextMaker;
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

    public static Node create(ObservableValue<GameState> observableGamestate, TextMaker textMaker){

        VBox vbox = new VBox();
        vbox.getStylesheets().add("/players.css");
        vbox.setId("players");

        List<TextFlow> allTextFlows = new ArrayList<>();

        // Valeur observable contenant les points des joueurs
        ObservableValue<Map<PlayerColor, Integer>> pointsO = observableGamestate.map(gameState -> gameState.messageBoard().points());

        List<PlayerColor> playersInGame= new ArrayList<>();

        for (PlayerColor playerColor : PlayerColor.ALL){
            if (textMaker.playerName(playerColor)!=null){
                playersInGame.add(playerColor);

                TextFlow textFlow = new TextFlow();
                textFlow.getStyleClass().add("player");

                Circle circle = new Circle(5,ColorMap.fillColor(playerColor));

                ObservableValue<String> pointsTextO =
                        pointsO.map((map) -> {
                            int points = map.getOrDefault(playerColor,0);
                            return STR." \{textMaker.playerName(playerColor)} : \{points} \{points==0 ? "point" : "points"} \n";
                        });

                Text pointsText = new Text();
                pointsText.textProperty().bind(pointsTextO);

                List<SVGPath> hutPaths = new ArrayList<>();
                for (int i=1;i<=3;++i){
                    int finalI = i;
                    ObservableValue<Double> hut =
                            observableGamestate.map(gameState -> gameState.freeOccupantsCount(playerColor, Occupant.Kind.HUT)< finalI ? 0.1 : 1);
                    SVGPath hutIcon = (SVGPath) new Icon().newFor(playerColor, Occupant.Kind.HUT);
                    hutIcon.opacityProperty().bind(hut);
                    hutPaths.add(hutIcon);
                }

                /**
                ObjectProperty<SVGPath> pawn1Property = new SimpleObjectProperty<>();
                pawn1Property.set(hut1);
                pawn1Property.addListener((o,oldHut,newHut) -> hut1.);
                 */

                Text spaceText = new Text("   ");
                allTextFlows.add(textFlow);

                List<SVGPath> pawnPaths = new ArrayList<>();
                for (int i=1;i<=5;++i){
                    int finalI = i;
                    ObservableValue<Double> pawn =
                            observableGamestate.map(gameState -> gameState.freeOccupantsCount(playerColor, Occupant.Kind.PAWN)< finalI ? 0.1 : 1);
                    SVGPath pawnIcon = (SVGPath) new Icon().newFor(playerColor, Occupant.Kind.PAWN);
                    pawnIcon.opacityProperty().bind(pawn);
                    pawnPaths.add(pawnIcon);
                }

                textFlow.getChildren().addAll(circle,pointsText);
                textFlow.getChildren().addAll(hutPaths);
                textFlow.getChildren().add(spaceText);
                textFlow.getChildren().addAll(pawnPaths);

                //hut1,hut2,hut3,pawn1,pawn2,pawn3,pawn4,pawn5
                //ObservableValue<Occupant> occupant = observableGamestate.map(gameState -> {} );

            }
        }

        vbox.getChildren().addAll(allTextFlows);

        //TODO pas très beau, voir si on peut pas directement le lier à l'instance de TextFlow
        ObservableValue<PlayerColor> currentPlayerO = observableGamestate.map(GameState::currentPlayer);
        currentPlayerO.addListener((o, oldPlayer, newPlayer) -> {
            for (int i = 0; i < playersInGame.size(); ++i) {
                if (playersInGame.get(i)== oldPlayer) allTextFlows.get(i).getStyleClass().remove("current");
                else if (playersInGame.get(i) == newPlayer) allTextFlows.get(i).getStyleClass().add("current");
            }
        });
        return vbox;
    }
}
