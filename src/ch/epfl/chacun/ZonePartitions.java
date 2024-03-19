package ch.epfl.chacun;

import ch.epfl.chacun.TileSide.River;

import java.util.ArrayList;
import java.util.Set;

public record ZonePartitions(ZonePartition<Zone.Forest> forests, ZonePartition<Zone.Meadow> meadows,
                             ZonePartition<Zone.River> rivers, ZonePartition<Zone.Water> riverSystems) {

    public final static ZonePartitions EMPTY = new ZonePartitions(new ZonePartition<>(),
            new ZonePartition<>(), new ZonePartition<>(), new ZonePartition<>());







    public static final class Builder{
        private final ZonePartition.Builder<Zone.Forest> forestsBuilder;
        private final ZonePartition.Builder<Zone.Meadow> meadowsBuilder;
        private final ZonePartition.Builder<Zone.River> riversBuilder;
        private final ZonePartition.Builder<Zone.Water> waterSystemBuilder;

        public Builder(ZonePartitions initial){
            forestsBuilder = new ZonePartition.Builder<>(initial.forests());
            meadowsBuilder = new ZonePartition.Builder<>(initial.meadows());
            riversBuilder = new ZonePartition.Builder<>(initial.rivers());
            waterSystemBuilder = new ZonePartition.Builder<>(initial.riverSystems());

        }

        public void addTile(Tile tile){

            int sides[] = new int[10];
            for(TileSide side : tile.sides()){
                for(Zone zone : side.zones()){
                    sides[zone.localId()]++;
                    if(zone instanceof Zone.River && ((Zone.River) zone).hasLake()) {
                        sides[zone.localId()]++;
                        sides[((Zone.River) zone).lake().localId()]++;
                    }
                }
            }

            for(Zone zone : tile.zones()){
                switch(zone){
                    case Zone.Forest forest ->{
                        forestsBuilder.addSingleton(forest, sides[zone.localId()]);
                    }
                    case Zone.Meadow meadow ->{
                        meadowsBuilder.addSingleton(meadow, sides[zone.localId()]);
                    }
                    case Zone.River river  ->{

                        waterSystemBuilder.addSingleton(river, sides[zone.localId()]);
                        if(!river.hasLake()){
                            riversBuilder.addSingleton(river, sides[zone.localId()]);
                        }
                        else{
                            riversBuilder.addSingleton(river, sides[zone.localId()]-1);
                        }
                    }
                    case Zone.Lake lake ->{
                        waterSystemBuilder.addSingleton(lake, sides[zone.localId()]);
                    }

                }
            }

            for(Zone zone : tile.zones()){
                if(zone instanceof Zone.River river && ((Zone.River) zone).hasLake()){
                    waterSystemBuilder.union(river, river.lake());
                }
            }
        }

        public void connectSides(TileSide s1, TileSide s2){
            switch (s1) {
                case TileSide.Meadow(Zone.Meadow m1)
                        when s2 instanceof TileSide.Meadow(Zone.Meadow m2) ->{
                    meadowsBuilder.union(m1,m2);

                }
                case TileSide.Forest(Zone.Forest m1)
                        when s2 instanceof TileSide.Forest(Zone.Forest m3) ->{
                    forestsBuilder.union(m1, m3);
                }
                case TileSide.River(Zone.Meadow m1, Zone.River r1, Zone.Meadow m4)
                    when s2 instanceof TileSide.River(Zone.Meadow meadow1, Zone.River river, Zone.Meadow meadow2) ->{
                    riversBuilder.union(r1, river);
                    meadowsBuilder.union(m1, meadow2);
                    meadowsBuilder.union(m4, meadow1);
                    waterSystemBuilder.union(r1, river);

                }

                default -> throw new IllegalArgumentException();

            }

        }

        public void addInitialOccupant(PlayerColor player, Occupant.Kind occupantKind, Zone occupiedZone){
            switch(occupiedZone) {
                case Zone.Forest forest
                        when occupantKind.equals(Occupant.Kind.PAWN)->{
                    forestsBuilder.addInitialOccupant(forest, player);

                }
                case Zone.Meadow meadow
                        when occupantKind.equals(Occupant.Kind.PAWN)->{
                    meadowsBuilder.addInitialOccupant(meadow, player);

                }
                case Zone.River river
                        when occupantKind.equals(Occupant.Kind.PAWN)->{
                    riversBuilder.addInitialOccupant(river, player);

                }
                case Zone.Water water
                        when occupantKind.equals(Occupant.Kind.HUT)->{
                    waterSystemBuilder.addInitialOccupant(water, player);

                }

                default -> throw new IllegalArgumentException();





            }
        }



            public void removePawn(PlayerColor player, Zone occupiedZone){
                switch (occupiedZone){
                    case Zone.Forest forest ->{
                        forestsBuilder.removeOccupant(forest, player);

                    }
                    case Zone.Meadow meadow -> {
                        meadowsBuilder.removeOccupant(meadow, player);

                    }
                    case Zone.River river -> {
                        riversBuilder.removeOccupant(river, player);

                    }
                    default -> throw new IllegalArgumentException();
                    
                }
            }

        public void clearGatherers(Area<Zone.Forest> forest){
            forestsBuilder.removeAllOccupantsOf(forest);

        }

        public void clearFishers(Area<Zone.River> river){
            riversBuilder.removeAllOccupantsOf(river);

        }
        public ZonePartitions build(){
            return new ZonePartitions(forestsBuilder.build(),meadowsBuilder.build(),riversBuilder.build(),waterSystemBuilder.build());
        }



    }


}
