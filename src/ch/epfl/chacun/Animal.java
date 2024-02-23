package ch.epfl.chacun;/*

 *	Author:      Jeanne
 *	Date:        22/02/2024
 */

public record Animal(int id, Kind kind) {

    public enum Kind{
        MAMMOTH, AUROCHS, DEER, TIGER;
    }

    public int tileId() {
        return id / 100;
    }
}
