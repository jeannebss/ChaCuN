package ch.epfl.chacun.gui;

import ch.epfl.chacun.PlayerColor;
import javafx.scene.paint.Color;

/** Final class that associates a color to a player
 *
 * @author Jeanne
 * @author Guillaume
 */

public final class ColorMap {

    /**
     * Associates a color to a player in order to fill its occupant's icon.
     * @param color the color of a player
     * @return the corresponding color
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
     * Associates a color with a player in order to outline its occupant's icon.
     * @param color the player's color
     * @return the corresponding color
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