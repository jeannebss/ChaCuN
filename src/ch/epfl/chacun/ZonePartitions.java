package ch.epfl.chacun;

import ch.epfl.chacun.TileSide.River;

import java.util.ArrayList;
import java.util.Set;

public record ZonePartitions(ZonePartition<Zone.Forest> forests, ZonePartition<Zone.Meadow> meadows,
                             ZonePartition<Zone.River> rivers, ZonePartition<Zone.Water> riverSystems) {

    public final static ZonePartitions EMPTY = new ZonePartitions(new ZonePartition<>(),
            new ZonePartition<>(), new ZonePartition<>(), new ZonePartition<>());







    public static final class Builder{
        private ZonePartition.Builder<Zone.Forest> forestsBuilder;
        private ZonePartition.Builder<Zone.Meadow> meadowsBuilder;
        private ZonePartition.Builder<Zone.River> riversBuilder;
        private ZonePartition.Builder<Zone.Water> waterSystemBuilder;

        public Builder(ZonePartitions initial){
            forestsBuilder = new ZonePartition.Builder<>(initial.forests());
            meadowsBuilder = new ZonePartition.Builder<>(initial.meadows());
            riversBuilder = new ZonePartition.Builder<>(initial.rivers());
            waterSystemBuilder = new ZonePartition.Builder<>(initial.riverSystems());

        }

        public void addTile(Tile tile){

            int sides[] = new int[tile.zones().size()];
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
                if(zone instanceof Zone.Forest){
                    forestsBuilder.addSingleton(((Zone.Forest)zone), sides[zone.localId()]);
                }
                if(zone instanceof Zone.Meadow){
                    meadowsBuilder.addSingleton(((Zone.Meadow)zone), sides[zone.localId()]);
                }
                if(zone instanceof Zone.River){
                    riversBuilder.addSingleton(((Zone.River)zone), sides[zone.localId()]);
                }
                if(zone instanceof Zone.Water){
                    if(((Zone.River)zone).hasLake()){
                        waterSystemBuilder.union(((Zone.River) zone), ((Zone.River) zone).lake());
                    }
                    else
                        waterSystemBuilder.addSingleton(((Zone.Water)zone), sides[zone.localId()]);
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
//faire les méthodes que les connectent
                }
                case TileSide.River(Zone.Meadow m1, Zone.River r1, Zone.Meadow m4)
                    when s2 instanceof TileSide.River(Zone.Meadow meadow1, Zone.River river, Zone.Meadow meadow2) ->{
                    riversBuilder.union(r1, river);
                    meadowsBuilder.union(m1, meadow2);
                    meadowsBuilder.union(m4, meadow1);

                }
                // faire pareil avec les forets.
                default -> throw new IllegalArgumentException();

            }

        }

        public void addInitialOccupant(PlayerColor player, Occupant.Kind occupantKind, Zone occupiedZone){
            switch(occupiedZone) {
                case Zone.Forest
                        when occupiedZone instanceof Zone.Forest->{ // remplire chaque cas.
                    forestsBuilder.addInitialOccupant((Zone.Forest)occupiedZone, );
                }
                case Zone.Meadow
                        when occupiedZone instanceof Zone.Meadow->{

                }
                case Zone.Lake
                        when occupiedZone instanceof Zone.Lake->{

                }
                case Zone.River
                        when occupiedZone instanceof Zone.River->{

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
