package ch.epfl.chacun;

import java.util.*;

public class Board {

    private final PlacedTile[] placedTiles;
    private final int[] tilesIndex;
    private final ZonePartitions boardZones;
    private final Set<Animal> canceledAnimals;
    public static final int REACH = 12;

    public static final Board EMPTY = new Board(new PlacedTile[625], new int[625] , new ZonePartitions(new ZonePartition<>(), new ZonePartition<>(), new ZonePartition<>(), new ZonePartition<>()), new HashSet<>());

    private Board(PlacedTile[] placedTiles, int[] tilesIndex, ZonePartitions boardZones, Set<Animal> canceledAnimals){
        this.placedTiles = placedTiles;
        this.tilesIndex = tilesIndex;
        this.boardZones = boardZones;
        this.canceledAnimals = canceledAnimals;
    }

    public PlacedTile tileAt(Pos pos){
        int indexe = (-12- pos.y())*12 + (-12- pos.x());
        if(pos.y()>12 || pos.x()>12 || pos.y()<-12 || pos.x()<-12)
            return null;
        return placedTiles[indexe];

    }

    public PlacedTile tileWithId(int tileId){
        for(PlacedTile tile : placedTiles){
            if(tile.id() == tileId)
                return tile;
        }
        throw new IllegalArgumentException();
    }

    public Set<Animal> cancelledAnimals(){
        return Set.copyOf(canceledAnimals);
    }

    public Set<Occupant> occupants(){
        Set<Occupant> occupants = new HashSet<>();
        for(PlacedTile tile : placedTiles){
            if(!(tile.occupant() == null))
                occupants.add(tile.occupant());
        }
        return occupants;
    }

    public Area<Zone.Forest> forestArea(Zone.Forest forest){
        for(Area<Zone.Forest> aire : boardZones.forests().areas()){
            if(aire.zones().contains(forest)){
                return aire;
            }
        }
        throw new IllegalArgumentException();
    }

    public Area<Zone.Meadow> meadowArea(Zone.Meadow meadow){
        for(Area<Zone.Meadow> aire : boardZones.meadows().areas()){
            if(aire.zones().contains(meadow)){
                return aire;
            }
        }
        throw new IllegalArgumentException();
    }

    public Area<Zone.River> riverArea(Zone.River riverZone){
        for(Area<Zone.River> aire : boardZones.rivers().areas()){
            if(aire.zones().contains(riverZone)){
                return aire;
            }
        }
        throw new IllegalArgumentException();
    }

    public Area<Zone.Water> riverSystemArea(Zone.Water water){
        for(Area<Zone.Water> aire : boardZones.riverSystems().areas()){
            if(aire.zones().contains(water)){
                return aire;
            }
        }
        throw new IllegalArgumentException();
    }

    public Set<Area<Zone.Meadow>> meadowAreas(){
        return boardZones.meadows().areas();
    }
    public Set<Area<Zone.Water>> riverSystemAreas(){
        return boardZones.riverSystems().areas();
    }

    public Area<Zone.Meadow> adjacentMeadow(Pos pos, Zone.Meadow meadowZone){
        Set<Zone.Meadow> zones = new HashSet<>();
        List<PlayerColor> occupants = new ArrayList<>();
        int classement = (-12- pos.y())*12 + (-12- pos.x());
        int[] adjacents = new int[9];
        for(int i = 0; i <adjacents.length; i++){
            adjacents[i] = classement -26+26*(i%3) + i%3;
        }

        Area<Zone.Meadow> areaOfTrap = meadowArea(meadowZone);

        for(int place : adjacents){
            if(place >=0 && place < 625)
                for(Zone.Meadow zone : placedTiles[place].meadowZones())
                    if(meadowArea(zone).equals(areaOfTrap)){
                        zones.add(zone);
                    }
        }
        return new Area<>(zones, areaOfTrap.occupants(), 0);
    }

    public int occupantCount(PlayerColor player, Occupant.Kind occupantKind){
        for(PlacedTile tile : placedTiles){
            tile.occupant().kind().equals(occupantKind);

        }



    }

    public Set<Pos> insertionPositions(){
        Set<Pos> insertion = new HashSet<>();
        for(PlacedTile tile : placedTiles){
            if(!(tile.equals(null))){
                Pos tilePos = tile.pos();
                Pos leftPos = new Pos(tilePos.x()-1, tilePos.y());
                Pos upPos = new Pos(tilePos.x(), tilePos.y()-1);
                Pos rightPos = new Pos(tilePos.x()+1, tilePos.y());
                Pos downPos = new Pos(tilePos.x(), tilePos.y()+1);
                if(tileAt(leftPos).equals(null)){
                    insertion.add(leftPos);
                }
                if(tileAt(rightPos).equals(null)){
                    insertion.add(rightPos);
                }
                if(tileAt(upPos).equals(null)){
                    insertion.add(upPos);
                }
                if(tileAt(downPos).equals(null)){
                    insertion.add(downPos);
                }
            }
        }
        return insertion;
    }

    public PlacedTile lastPlacedTile(){
        if(tilesIndex.length == 0){
            return null;
        }
        return placedTiles[tilesIndex.length];
    }

    public Set<Area<Zone.Forest>> forestsClosedByLastTile(){
        Set<Area<Zone.Forest>> closedForest = new HashSet<>();
        if(tilesIndex.length == 0){
            return null;
        }
        PlacedTile lastOne = lastPlacedTile();

        for(Area<Zone.Forest> forestArea : boardZones.forests().areas()){
            for(Zone.Forest forest : lastOne.forestZones()) {
                if (forestArea.isClosed() && forestArea.zones().contains(forest))
                    closedForest.add(forestArea);
            }
        }
        return closedForest;
    }

    public Set<Area<Zone.River>> riversClosedByLastTile(){
        Set<Area<Zone.River>> closedRiver = new HashSet<>();
        if(tilesIndex.length == 0){
            return null;
        }
        PlacedTile lastOne = lastPlacedTile();

        for(Area<Zone.River> riverArea : boardZones.rivers().areas()){
            for(Zone.Forest river : lastOne.forestZones()) {
                if (riverArea.isClosed() && riverArea.zones().contains(river))
                    closedRiver.add(riverArea);
            }
        }
        return closedRiver;
    }

    public boolean canAddTile(PlacedTile tile){
        if(insertionPositions().contains(tile.pos())){

        }


    }






}
