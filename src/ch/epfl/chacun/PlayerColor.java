package ch.epfl.chacun;

import java.util.List;

/** An enumeration of the different colors a player can have.
 *
 * @author Jeanne
 * @author Guillaume
 */
public enum PlayerColor {

    // The different colors a player can have
    RED,
    BLUE,
    GREEN,
    YELLOW,
    PURPLE;

    // A list of all the colors
    public static final List<PlayerColor> ALL = List.of(PlayerColor.values());
}