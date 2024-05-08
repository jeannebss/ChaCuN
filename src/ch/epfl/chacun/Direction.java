package ch.epfl.chacun;

import java.util.List;

/** The four cardinal directions.
 *
 * @author Jeanne
 * @author Guillaume
 */
public enum Direction {

    // The four cardinal directions.
    //The direction of the north
    N,
    //The direction of the east
    E,
    //The direction of the south
    S,
    //The direction of the west
    W;

    // The list of all the directions.
    public static final List<Direction> ALL = List.of(Direction.values());

    // The number of directions.
    public static final int COUNT = ALL.size();

    /** The new direction obtained by rotating by the given rotation.
     *
     * @param rotation the rotation to apply
     * @return the new direction obtained
     */
    public Direction rotated(Rotation rotation) {
        return ALL.get((this.ordinal() + rotation.ordinal()) % COUNT);
    }

    /** Obtain the opposite direction of the current one.
     *
     * @return the opposite direction
     */
    public Direction opposite() {
        return rotated(Rotation.HALF_TURN);}
}