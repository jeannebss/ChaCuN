package ch.epfl.chacun;

import java.util.List;

/** An enumeration of the different colors a player can have.
 *
 * @author Jeanne
 * @author Guillaume
 */
public enum PlayerColor {

    // The different colors a player can have
    //The color red
    RED,
    //The color blue
    BLUE,
    //The color green
    GREEN,
    //The color yellow
    YELLOW,
    //The color purple
    PURPLE;

    // A list of all the colors
    public static final List<PlayerColor> ALL = List.of(values());
}