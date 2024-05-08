package ch.epfl.chacun;

import java.util.List;

/** Enumeration of the four possible rotations
 *
 * @author Jeanne
 * @author Guillaume
 */
public enum Rotation {

    // The four possible rotations
    //No rotation takes place
    NONE,
    //A rotation to the right
    RIGHT,
    //A half-turn rotation
    HALF_TURN,
    //A rotation to the left
    LEFT;

    // List of all possible rotations
    public static final List<Rotation> ALL = List.of(Rotation.values());

    // Number of possible rotations
    public static final int COUNT = ALL.size();

    /** Add two rotations
     *
     * @param that the rotation to add
     * @return the sum of the two rotations
     */
    public Rotation add(Rotation that) {
        return ALL.get((this.ordinal() + that.ordinal()) % COUNT);
    }

    /** Negate a rotation
     *
     * @return the negated rotation
     */
    public Rotation negated(){
        return ALL.get((COUNT - this.ordinal()) % COUNT);}

    /** Number of quarter clockwise turns
     *
     * @return the number of quarter clockwise turns
     */
    public int quarterTurnsCW(){
        return this.ordinal();
    }

    /** Number of degrees clockwise
     *
     * @return the number of degrees clockwise
     */
    public int degreesCW(){
        return quarterTurnsCW() * 90;
    }
}