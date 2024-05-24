package ch.epfl.chacun;

/** A record representing the partitions of the zones of a tile
 * Contains the partitions of the forests, meadows, rivers and water systems
 * The partitions are represented by ZonePartition records
 * The record is immutable
 *
 * @author Jeanne
 * @author Guillaume
 * @param forests the partition of the forests
 * @param meadows the partition of the meadows
 * @param rivers the partition of the rivers
 * @param riverSystems the partition of the river systems
 */
public record ZonePartitions(ZonePartition<Zone.Forest> forests, ZonePartition<Zone.Meadow> meadows,
                             ZonePartition<Zone.River> rivers, ZonePartition<Zone.Water> riverSystems) {

    // An empty zone partitions record
    public final static ZonePartitions EMPTY = new ZonePartitions(new ZonePartition<>(),
            new ZonePartition<>(), new ZonePartition<>(), new ZonePartition<>());

    // A builder for the ZonePartitions record
    public static final class Builder{

        private final ZonePartition.Builder<Zone.Forest> forestsBuilder;
        private final ZonePartition.Builder<Zone.Meadow> meadowsBuilder;
        private final ZonePartition.Builder<Zone.River> riversBuilder;
        private final ZonePartition.Builder<Zone.Water> waterSystemBuilder;

        /**
         * Constructs a builder with the given initial zone partitions
         *
         * @param initial the initial zone partitions
         */
        public Builder(ZonePartitions initial){
            forestsBuilder = new ZonePartition.Builder<>(initial.forests());
            meadowsBuilder = new ZonePartition.Builder<>(initial.meadows());
            riversBuilder = new ZonePartition.Builder<>(initial.rivers());
            waterSystemBuilder = new ZonePartition.Builder<>(initial.riverSystems());
        }

        /** Adds the areas of the zone of the given tile to the partitions
         *
         * @param tile the tile to add
         */
        public void addTile(Tile tile){

            int[] connections = new int[10];
            for(TileSide side : tile.sides()){
                for(Zone zone : side.zones()){
                    connections[zone.localId()]++;
                    if(zone instanceof Zone.River river && river.hasLake()) {
                        connections[river.localId()]++;
                        connections[river.lake().localId()]++;
                    }
                }
            }

            // essayer un stream()

            for(Zone zone : tile.zones()){
                switch(zone){
                    case Zone.Forest forest ->{
                        forestsBuilder.addSingleton(forest, connections[zone.localId()]);
                    }
                    case Zone.Meadow meadow ->{
                        meadowsBuilder.addSingleton(meadow, connections[zone.localId()]);
                    }
                    case Zone.River river  ->{
                        waterSystemBuilder.addSingleton(river, connections[zone.localId()]);

                        if(!river.hasLake()){
                            riversBuilder.addSingleton(river, connections[zone.localId()]);
                        } else{
                            riversBuilder.addSingleton(river, --connections[zone.localId()]);
                            //System.out.println(connections[zone.localId()]);
                        }
                    }
                    case Zone.Lake lake ->
                        waterSystemBuilder.addSingleton(lake, connections[zone.localId()]);
                }
            }

            for(Zone zone : tile.zones()){
                if(zone instanceof Zone.River river && river.hasLake()){
                    waterSystemBuilder.union(river, river.lake());
                }
            }
        }

        /** Connects the given sides of the tile
         *
         * @param s1 the first side to connect
         * @param s2 the second side to connect
         * @throws IllegalArgumentException if the sides are not connectable
         */
        public void connectSides(TileSide s1, TileSide s2){
            switch (s1) {
                case TileSide.Meadow(Zone.Meadow m1)
                        when s2 instanceof TileSide.Meadow(Zone.Meadow m2) -> meadowsBuilder.union(m1,m2);

                case TileSide.Forest(Zone.Forest m1)
                        when s2 instanceof TileSide.Forest(Zone.Forest m3) -> forestsBuilder.union(m1, m3);

                case TileSide.River(Zone.Meadow m1, Zone.River r1, Zone.Meadow m4)
                    when s2 instanceof TileSide.River(Zone.Meadow meadow1,
                                                      Zone.River river, Zone.Meadow meadow2) ->{
                    riversBuilder.union(r1, river);
                    meadowsBuilder.union(m1, meadow2);
                    meadowsBuilder.union(m4, meadow1);
                    waterSystemBuilder.union(r1, river);
                }

                default -> throw new IllegalArgumentException();
            }
        }

        /** Adds the initial occupant to the given zone
         * The occupant's color is given by the player
         *
         * @param player the player adding the occupant
         * @param occupantKind the kind of the occupant
         * @param occupiedZone the zone to add the occupant to
         * @throws IllegalArgumentException if the zone is not valid
         */
        public void addInitialOccupant(PlayerColor player, Occupant.Kind occupantKind, Zone occupiedZone){
            switch(occupiedZone) {
                case Zone.Forest forest
                        when occupantKind.equals(Occupant.Kind.PAWN)->
                        forestsBuilder.addInitialOccupant(forest, player);

                case Zone.Meadow meadow
                        when occupantKind.equals(Occupant.Kind.PAWN)->
                        meadowsBuilder.addInitialOccupant(meadow, player);

                case Zone.River river
                        when occupantKind.equals(Occupant.Kind.PAWN)->
                        riversBuilder.addInitialOccupant(river, player);

                case Zone.Water water
                        when occupantKind.equals(Occupant.Kind.HUT) ->
                        waterSystemBuilder.addInitialOccupant(water, player);

                default -> throw new IllegalArgumentException();
            }

        }

        /** Removes the pawn of the given player from the given zone
         *
         * @param player the player removing the pawn
         * @param occupiedZone the zone to remove the pawn from
         * @throws IllegalArgumentException if the zone is not valid
         */
        public void removePawn(PlayerColor player, Zone occupiedZone){
            switch (occupiedZone){
                case Zone.Forest forest -> forestsBuilder.removeOccupant(forest, player);
                case Zone.Meadow meadow -> meadowsBuilder.removeOccupant(meadow, player);
                case Zone.River river ->  riversBuilder.removeOccupant(river, player);
                default -> throw new IllegalArgumentException();
            }
        }

        /** Removes the occupants of the given forest
         *
         * @param forest the forest to remove the occupants from
         */
        public void clearGatherers(Area<Zone.Forest> forest){
            forestsBuilder.removeAllOccupantsOf(forest);
        }

        /** Removes the occupants of the given river
         *
         * @param river the river to remove the occupants from
         */
        public void clearFishers(Area<Zone.River> river){
            riversBuilder.removeAllOccupantsOf(river);
        }

        /** Builds the ZonePartitions record
         *
         * @return the ZonePartitions record
         */
        public ZonePartitions build(){
            return new ZonePartitions(forestsBuilder.build(),meadowsBuilder.build(),
                    riversBuilder.build(),waterSystemBuilder.build());
        }
    }
}