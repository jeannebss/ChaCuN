package ch.epfl.chacun.gui;

import ch.epfl.chacun.Occupant;
import ch.epfl.chacun.PlayerColor;
import javafx.scene.Node;
import javafx.scene.shape.SVGPath;

/**
 * Final class that creates the icon of the player's occupant
 *
 * @author Jeanne
 * @author Guillaume
 */
public final class Icon {

    // Private constructor to prevent instantiation
    private Icon(){}

    /** Creates a new SVG icon representing the player's occupant with its color.
     * Uses the corresponding SVG path for the occupant's kind.
     * Uses the corresponding color for the player's color with the ColorMap class.
     *
     * @param color the player's color.
     * @param kind the occupant's kind.
     * @return SVGPath representing the player's occupant.
     */
    public static Node newFor(PlayerColor color, Occupant.Kind kind){

        // Create a new SVGPath
        SVGPath svg = new SVGPath();

        // Set the content of the SVGPath according to the kind of the occupant
        if (kind == Occupant.Kind.PAWN){
            svg.setContent("M -10 10 H -4 L 0 2 L 6 10 H 12 L 5 0 L 12 -2 L 12 -4 L 6 -6 L 6 -10 L 0 -10 L -2 -4 L -6 -2 L -8 -10 L -12 -10 L -8 6 Z");
        } else {
            svg.setContent("M -8 10 H 8 V 2 H 12 L 0 -10 L -12 2 H -8 Z");
        }

        // Set the fill and stroke of the SVGPath according to the color of the player
        svg.setFill(ColorMap.fillColor(color));
        svg.setStroke(ColorMap.strokeColor(color));

        return svg;
    }
}