package ch.epfl.chacun;


import java.util.List;

/** Sealed interface for the sides of the tiles
 *
 * The sides of the tiles are divided into 4 types: forest, meadow, lake and river
 * Each type of side has its own record class
 *
 * @author Jeanne
 * @author Guillaume
 */

public sealed interface TileSide {

    // Returns the zones that touch the edge represented by this side
    List<Zone> zones();

    // Returns true if the given side is of the same kind as this side
    boolean isSameKindAs(TileSide that);


    // The 4 types of sides

    /** Record representing a forest side of a tile
     *
     * @param forest the forest
     */
    record Forest(Zone.Forest forest) implements TileSide {
        @Override
        public List<Zone> zones() {
            return List.of(forest);
        }

        @Override
        public boolean isSameKindAs(TileSide that) {
            return that instanceof Forest;
        }
    }

    /** Record representing a meadow side of a tile
     *
     * @param meadow the meadow
     */
    record Meadow(Zone.Meadow meadow) implements TileSide {

        @Override
        public List<Zone> zones(){
            return List.of(meadow);
        }

        @Override
        public boolean isSameKindAs(TileSide that){
            return that instanceof Meadow;
        }
    }

    /** Record representing a river side of a tile
     * A river side is composed of a meadow zone on each side of the river
     *
     * @param meadow1 the meadow on the left side of the river
     * @param river the river
     * @param meadow2 the meadow on the right side of the river
     */
    record River(Zone.Meadow meadow1, Zone.River river, Zone.Meadow meadow2) implements TileSide {
        @Override
        public List<Zone> zones() {
            return List.of(meadow1, river, meadow2);
        }

        @Override
        public boolean isSameKindAs(TileSide that){
            return that instanceof River;
        }
    }
}