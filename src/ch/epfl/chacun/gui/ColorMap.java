package ch.epfl.chacun.gui;


import ch.epfl.chacun.PlayerColor;
import javafx.scene.paint.Color;

/** Classe de la couleur des joueurs et de leurs pions
 * @author Jeanne
 * @author Guillaume
 */

public final class ColorMap {

    /**
     *
     * @param color la couleur d'un Joueur
     * @return la couleur associée au joueur
     */
    public static Color fillColor(PlayerColor color){
        return switch(color) {
            case PlayerColor.RED  -> Color.RED;
            case PlayerColor.BLUE -> Color.BLUE;
            case PlayerColor.GREEN -> Color.LIME;
            case PlayerColor.YELLOW -> Color.YELLOW;
            case PlayerColor.PURPLE -> Color.PURPLE;
        };
    }

    /**
     *
     * @param color la couleur d'un joueur
     * @return la couleur associée au joueur qui va entourer les zones de couleur principales de la
     *          méthode ci-dessus.
     */
    public static Color strokeColor(PlayerColor color){
        return switch(color){
            case PlayerColor.RED  ->
                    Color.WHITE;
            case PlayerColor.BLUE ->
                    Color.WHITE;
            case PlayerColor.GREEN ->
                    Color.LIME.deriveColor(0, 1, 0.6, 1);
            case PlayerColor.YELLOW ->
                    Color.YELLOW.deriveColor(0, 1, 0.6, 1);
            case PlayerColor.PURPLE ->
                    Color.WHITE;
        };
    }
}
