package ch.epfl.chacun;

import java.util.*;


public record Area<Z extends Zone>(Set<Z> zones, List<PlayerColor> occupants, int openConnections) {

    public Area {
        Preconditions.checkArgument(openConnections >= 0);
        zones = Set.copyOf(zones);
        List<PlayerColor> sortedOccupants = new ArrayList<>(occupants);
        Collections.sort(sortedOccupants);
        occupants = List.copyOf(sortedOccupants);

    }

    public static boolean hasMenhir(Area<Zone.Forest> forest) {
        for (Zone.Forest zone : forest.zones()) {
            if (zone.kind() == Zone.Forest.Kind.WITH_MENHIR)
                return true;

        }
        return false;
    }

    public static int mushroomGroupCount(Area<Zone.Forest> forest) {
        int count = 0;
        for (Zone.Forest zone : forest.zones()) {
            if (zone.kind() == Zone.Forest.Kind.WITH_MUSHROOMS) {
                count += 1;

            }
        }
        return count;
    }

    public static Set<Animal> animals(Area<Zone.Meadow> meadow, Set<Animal> cancelledAnimals) {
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


    public static int riverFishCount(Area<Zone.River> river) {
        Set<Zone.Lake> lakes = new HashSet<>();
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

    public static int riverSystemFishCount(Area<Zone.Water> riverSystem) {
        int count = 0;
        for (Zone.Water zone : riverSystem.zones()) {
            count += zone.fishCount();
        }
        return count;
    }

    public static int lakeCount(Area<Zone.Water> riverSystem) {
        Set<Zone.Lake> lakes = new HashSet<>();
        int count = 0;
        for (Zone.Water zone : riverSystem.zones()) {
            boolean shouldBeTrue = true;
            for(Zone.Lake lake : lakes) {
                if (((Zone.River) zone).hasLake() && !lakes.add(((Zone.River) zone).lake())) {
                    shouldBeTrue = false;
                }
            }
            if (shouldBeTrue && ((Zone.River) zone).hasLake()) {
                count += 1;
                lakes.add(((Zone.River)zone).lake());
            }
        }
        return count;
    }

    public boolean isClosed() {
        return openConnections == 0;
    }

    public boolean isOccupied() {
        return !occupants.isEmpty();
    }

    public Set<PlayerColor> majorityOccupants() {
        int[] table = new int[PlayerColor.ALL.size()];
        for (PlayerColor playerColor : occupants) {
            table[playerColor.ordinal()]++;
        }

        Set<PlayerColor> playerColor = new HashSet<>();

        int max = Arrays.stream(table).max().getAsInt();
        /**
         * int max = 0;
         * for (int number : table) {
            if (number > max) {
                max = number;
            }
        }
         **/
        if (max > 0) {
            for (int i = 0; i < table.length; ++i) {
                if (table[i] == max) {
                    for (PlayerColor playerColor1 : occupants) {
                        if (playerColor1.equals(PlayerColor.ALL.get(i))) {
                            playerColor.add(playerColor1);
                        }
                    }
                }
            }
            return playerColor;
        } else
            return null;
    }

    public Area<Z> connectTo(Area<Z> that){
        if (this.equals(that)){
            return new Area<>(zones,occupants,openConnections-2);
        } else {
            Set<Z> allZones = this.zones;
            allZones.addAll(that.zones);
            List<PlayerColor> allOccupants = occupants;
            allOccupants.addAll(that.occupants);
            return new Area<>(allZones,allOccupants,openConnections + that.openConnections -2);
        }
    }

    public Area<Z> withInitialOccupant(PlayerColor occupant){
        Preconditions.checkArgument(!isOccupied());
        List<PlayerColor> occupantsWithTheNewOne = occupants;
        occupantsWithTheNewOne.add(occupant);
        return new Area<>(zones,occupantsWithTheNewOne,openConnections);
    }

    public Area<Z> withoutOccupant(PlayerColor occupant){
        Preconditions.checkArgument(occupants.contains(occupant));
        List<PlayerColor> occupantsWithoutOne = occupants;
        occupantsWithoutOne.remove(occupant);
        return new Area<>(zones, occupantsWithoutOne, openConnections);
    }

    public Area<Z> withoutOccupants(){
        //List<PlayerColor> noOccupants= occupants;
        //noOccupants.removeAll(occupants);
        List<PlayerColor> noOccupants = new ArrayList<>();
        return new Area<>(zones,noOccupants,openConnections);
    }

    public Set<Integer> tileIds(){
        Set<Integer> set = new HashSet<>();
        for (Zone zone : zones){
            set.add(zone.id());
        }
        return set;
    }

    public Zone zoneWithSpecialPower(Zone.SpecialPower specialPower){
        for (Zone zone : zones){
            if (zone.specialPower().equals(specialPower)){
                return zone;
            }
        }
        return null;
    }
}
