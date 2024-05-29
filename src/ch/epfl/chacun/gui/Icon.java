package ch.epfl.chacun.gui;

import ch.epfl.chacun.Occupant;
import ch.epfl.chacun.PlayerColor;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

/** Classe des éléments JavaFX des différents occupants des joueurs.
 * @author Jeanne
 * @author Guillaume
 */

public final class Icon {

    /**
     *
     * @param color la couleur du joueur possédant l'occupant.
     * @param kind le type de l'occupant du joueur.
     * @return SVG représentant l'image du pion du joueur avec sa couleur.
     */
    public static Node newFor(PlayerColor color, Occupant.Kind kind){

        SVGPath svg = new SVGPath();
        if(kind == Occupant.Kind.PAWN){
            svg.setContent("M -10 10 H -4 L 0 2 L 6 10 H 12 L 5 0 L 12 -2 L 12 -4 L 6 -6 L 6 -10 L 0 -10 L -2 -4 L -6 -2 L -8 -10 L -12 -10 L -8 6 Z");
        } else if (kind == Occupant.Kind.HUT) {
            svg.setContent("M -8 10 H 8 V 2 H 12 L 0 -10 L -12 2 H -8 Z");
        }
        svg.setFill(ColorMap.fillColor(color));
        svg.setStroke(ColorMap.strokeColor(color));

        return svg;
    }
}
