package ch.epfl.chacun;

import java.util.HashSet;
import java.util.List;
import java.util.Set;


public record Area<Z>(Set<Z> zones, List<PlayerColor> occupants, int openConnections) {

    public Area{
        if (openConnections<0)
            throw new IllegalArgumentException();
        zones = Set.copyOf(zones);
        occupants = List.copyOf(occupants);

    }

    public static boolean hasMenhir(Area<Zone.Forest> forest){
        for(Zone.Forest zone : forest.zones()){
            if(zone.kind() == Zone.Forest.Kind.WITH_MENHIR)
                return true;

        }
        return false;
    }

    public static int mushroomGroupCount(Area<Zone.Forest> forest){
        int count = 0;
        for(Zone.Forest zone : forest.zones()){
            if(zone.kind() == Zone.Forest.Kind.WITH_MUSHROOMS){
                count+=1;

            }
        }
        return count;
    }

    static Set<Animal> animals(Area<Zone.Meadow> meadow, Set<Animal> cancelledAnimals){
        Set<Animal> animals = new HashSet<>();
        for (Zone.Meadow zone : meadow.zones()) {
            for (Animal animal : zone.animals()) {
                boolean mustBeTrue = true;
                for (Animal cancelled : cancelledAnimals) {
                    if (!animals.equals(cancelled))
                        mustBeTrue = false;
                }
                if (mustBeTrue)
                    animals.add(animal);
            }
        }

        return animals;
    }

    public static int riverFishCount(Area<Zone.River> river){
        int count = 0;
        for (Zone.River zone : river.zones()) {
            if (zone.hasLake() && lakes.add(zone.lake())) { // est ce que le .add dans le if fait la fonction ou juste la boolean
                lakes.add(zone.lake());
                count += zone.fishCount();
                count += zone.lake().fishCount();
            } else {
                count += zone.fishCount();
            }
        }
        return count;
    }

    public static int riverSystemFishCount(Area<Zone.Water> riverSystem){
        int count = 0;
        for(Zone.Water zone : riverSystem.zones()){
            count += zone.fishCount();
        }
        return count;
    }

    public static int lakeCount(Area<Zone.Water> riverSystem) {
        Set<Animal> lakes = new HashSet<>();
        int count = 0;
        for (Zone.Water zone : riverSystem.zones()) {


        }
        return count;
    }

    public boolean isClosed() {
        return openConnections == 0;
    }

    public boolean isOccupied() {
        return !occupants.isEmpty();
    }





}