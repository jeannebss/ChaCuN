package ch.epfl.chacun;

/** Utility class for checking preconditions
 *
 * @author Jeanne
 * @author Guillaume
 */
public final class Preconditions {

    // Prevents the instantiation of this class
    private Preconditions() {}

    /** Throws an IllegalArgumentException if the given boolean is false
     *
     * @param shouldBeTrue the boolean to check
     * @throws IllegalArgumentException if the given boolean is false
     */
    public static void checkArgument(boolean shouldBeTrue) {
        if (!shouldBeTrue) {
            throw new IllegalArgumentException();
        }
    }
}