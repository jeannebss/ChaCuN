package ch.epfl.chacun;


import java.util.List;

/** Sealed interface for the sides of the tiles
 *
 * The sides of the tiles are divided into 4 types: forest, meadow, lake and river
 * Each type of side has its own record class
 * @author Jeanne
 * @author Guillaume
 */

public sealed interface TileSide {

    List<Zone> zones();

    boolean isSameKindAs(TileSide that);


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

    record Meadow(Zone.Meadow meadow) implements TileSide {

        public List<Zone> zones(){
            return List.of(meadow);
        }

        public boolean isSameKindAs(TileSide that){
            return that instanceof Meadow;
        }
    }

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