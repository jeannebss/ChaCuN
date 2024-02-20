package ch.epfl.chacun;/*
 *	Author:      Jeanne
 *	Date:        19/02/2024
 */

public final class Preconditions {
    private Preconditions() {}

    public static void checkArgument(boolean shouldBeTrue) {
        if (!shouldBeTrue) {
            throw new IllegalArgumentException();
        }
    }
}