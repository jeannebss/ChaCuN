package ch.epfl.chacun.gui;/*
 *	Author:      Guillaume, Jeanne
 *	Date:        19/04/2024
 */

import ch.epfl.chacun.GameState;
import ch.epfl.chacun.PlayerColor;
import ch.epfl.chacun.TextMaker;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class PlayersUI {

    private PlayersUI(){}

    public static Node create(ObservableValue<GameState> observableGamestate, TextMaker textMaker){

        Set<PlayerColor> playersInGame= new HashSet<>();
        for (PlayerColor playerColor : PlayerColor.ALL){
            if (textMaker.playerName(playerColor)!=null){
            playersInGame.add(playerColor);
            }
        }

        /**Alternative qui d'après Jakub est moins bien
        Set<PlayerColor> playersInGame =PlayerColor.ALL.stream()
                .filter(playerColor -> textMaker.playerName(playerColor)!=null)
                .collect(Collectors.toSet());
         */


        ObservableValue<PlayerColor> currentPlayerO = observableGamestate.map(GameState::currentPlayer);

        currentPlayerO.addListener((o, oldPlayer, newPlayer) ->
                System.out.println(newPlayer));

        /**
        // Valeur observable contenant les points des joueurs
        ObservableValue<Map<PlayerColor, Integer>> pointsO = observableGamestate.map(...));

        for (PlayerColor p: PlayerColor.ALL) {
            // Valeur observable contenant le texte des points
            // du joueur de couleur `p` (p.ex. "Dalia : 5 points")
            ObservableValue<String> pointsTextO =
                    pointsO.map(…);

            // Nœud JavaFX affichant le nom et les points du joueur
            // de couleur `p` (mis à jour automatiquement !)
            Text pointsText = new Text();
            pointsText.textProperty().bind(pointsTextO);

            */
        return null;
    }
}
