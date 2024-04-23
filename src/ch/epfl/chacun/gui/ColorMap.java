package ch.epfl.chacun.gui;

import ch.epfl.chacun.PlayerColor;
import javafx.scene.paint.Color;

public class ColorMap {

    public static Color fillColor(PlayerColor color){
        return switch(color) {
            case PlayerColor.RED  -> Color.RED;
            case PlayerColor.BLUE -> Color.BLUE;
            case PlayerColor.GREEN -> Color.LIME;
            case PlayerColor.YELLOW -> Color.YELLOW;
            case PlayerColor.PURPLE -> Color.PURPLE;
        };
    }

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
