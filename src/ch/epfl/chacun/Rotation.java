package ch.epfl.chacun;/*
 *	Author:      Jeanne
 *	Date:        19/02/2024
 */

import java.util.List;

public enum Rotation {
    NONE, RIGHT, HALF_TURN, LEFT;

    public static final List<Rotation> ALL = List.of(Rotation.values());

    public static final int COUNT = ALL.size();

    public Rotation add(Rotation that) {
        return ALL.get((this.ordinal() + that.ordinal()) % COUNT);
    }

    public Rotation negated(){
        return ALL.get((this.ordinal() + 2) % COUNT);}

    public int quarterTurnsCW(){
        return this.ordinal();
    }

    public int degreesCW(){
        return this.ordinal() * 90;
    }

}
