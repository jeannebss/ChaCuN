package ch.epfl.chacun;
import static org.junit.jupiter.api.Assertions.*;

import ch.epfl.chacun.Area;
import ch.epfl.chacun.PlayerColor;
import ch.epfl.chacun.Zone;

import org.junit.jupiter.api.Test;

import java.util.*;

public class AreaTest {

    @Test
    public void testAreaCreation() {
        Set<Zone> zones = new HashSet<>();
        zones.add(new Zone.River(1002, 1, new Zone.Lake(1, 1, Zone.SpecialPower.SHAMAN)));
        zones.add(new Zone.Forest(1000, Zone.Forest.Kind.WITH_MENHIR));
        List<PlayerColor> occupants = new ArrayList<>();
        occupants.add(PlayerColor.RED);
        occupants.add(PlayerColor.BLUE);
        Area<Zone> area = new Area<>(zones, occupants, 2);
        assertEquals(zones, area.zones());
        assertEquals(occupants, area.occupants());
        assertEquals(2, area.openConnections());
    }

    @Test//(expected = IllegalArgumentException.class)
    public void testNegativeOpenConnections() {
        Set<Zone> zones = new HashSet<>();
        zones.add(new Zone.River(1002, 1, new Zone.Lake(1, 1, Zone.SpecialPower.SHAMAN)));
        List<PlayerColor> occupants = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, ()-> new Area<>(zones, occupants, -1));
    }

    @Test
    public void testSortedOccupants() {
        Set<Zone> zones = new HashSet<>();
        zones.add(new Zone.River(1002, 1, new Zone.Lake(1, 1, Zone.SpecialPower.SHAMAN)));
        List<PlayerColor> occupants = new ArrayList<>();
        occupants.add(PlayerColor.RED);
        occupants.add(PlayerColor.BLUE);
        Area<Zone> area = new Area<>(zones, occupants, 2);
        List<PlayerColor> expectedOccupants = new ArrayList<>(List.of(PlayerColor.RED, PlayerColor.BLUE));
        assertEquals(expectedOccupants, area.occupants());
    }

    @Test
    public void testImmutableFields() {
        Set<Zone> zones = new HashSet<>();
        zones.add(new Zone.River(1002, 1, new Zone.Lake(1, 1, Zone.SpecialPower.SHAMAN)));
        List<PlayerColor> occupants = new ArrayList<>();
        occupants.add(PlayerColor.RED);
        Area<Zone> area = new Area<>(zones, occupants, 2);
        assertThrows(UnsupportedOperationException.class, () -> area.zones().add(new Zone.River(1002, 1, new Zone.Lake(1, 1, Zone.SpecialPower.SHAMAN))));
        assertThrows(UnsupportedOperationException.class, () -> area.occupants().add(PlayerColor.BLUE));
    }

    @Test
    public void testEqualsAndHashCode() {
        Set<Zone> zones1 = new HashSet<>();
        zones1.add(new Zone.River(1002, 1, new Zone.Lake(1, 1, Zone.SpecialPower.SHAMAN)));
        Set<Zone> zones2 = new HashSet<>();
        zones2.add(new Zone.River(1002, 1, new Zone.Lake(1, 1, Zone.SpecialPower.SHAMAN)));
        List<PlayerColor> occupants1 = new ArrayList<>();
        occupants1.add(PlayerColor.RED);
        List<PlayerColor> occupants2 = new ArrayList<>();
        occupants2.add(PlayerColor.RED);
        Area<Zone> area1 = new Area<>(zones1, occupants1, 2);
        Area<Zone> area2 = new Area<>(zones2, occupants2, 2);
        assertEquals(area1, area2);
        assertEquals(area1.hashCode(), area2.hashCode());
    }

    @Test
    public void testHasMenhirNoMenhir() {
        Set<Zone.Forest> zones = new HashSet<>();
        zones.add(new Zone.Forest(1001, Zone.Forest.Kind.WITH_MENHIR));
        zones.add(new Zone.Forest(1000, Zone.Forest.Kind.PLAIN));
        Area<Zone.Forest> area = new Area<>(zones, Collections.emptyList(), 2);
        assertTrue(Area.hasMenhir(area));
    }

    @Test
    public void testHasMenhirWithMenhir() {
        Set<Zone.Forest> zones = new HashSet<>();
        zones.add(new Zone.Forest(100, Zone.Forest.Kind.PLAIN));
        zones.add(new Zone.Forest(101, Zone.Forest.Kind.WITH_MENHIR));
        Area<Zone.Forest> area = new Area<>(zones, Collections.emptyList(), 2);
        assertTrue(Area.hasMenhir(area));
    }

    @Test
    public void testHasMenhirEmptyForest() {
        Set<Zone.Forest> zones = new HashSet<>();
        Area<Zone.Forest> area = new Area<>(zones, Collections.emptyList(), 2);
        assertFalse(Area.hasMenhir(area));
    }


    @Test
    public void testMushroomGroupCountNoMushrooms() {
        Set<Zone.Forest> zones = new HashSet<>();
        zones.add(new Zone.Forest(1, Zone.Forest.Kind.PLAIN));
        zones.add(new Zone.Forest(2, Zone.Forest.Kind.PLAIN));
        Area<Zone.Forest> area = new Area<>(zones, Collections.emptyList(), 2);
        assertEquals(0, Area.mushroomGroupCount(area));
    }

    @Test
    public void testMushroomGroupCountOneMushroomGroup() {
        Set<Zone.Forest> zones = new HashSet<>();
        zones.add(new Zone.Forest(5, Zone.Forest.Kind.PLAIN));
        zones.add(new Zone.Forest(12, Zone.Forest.Kind.WITH_MUSHROOMS));
        Area<Zone.Forest> area = new Area<>(zones, Collections.emptyList(), 2);
        assertEquals(1, Area.mushroomGroupCount(area));
    }

    @Test
    public void testMushroomGroupCountMultipleMushroomGroups() {
        Set<Zone.Forest> zones = new HashSet<>();
        zones.add(new Zone.Forest(4, Zone.Forest.Kind.WITH_MUSHROOMS));
        zones.add(new Zone.Forest(3, Zone.Forest.Kind.WITH_MUSHROOMS));
        Area<Zone.Forest> area = new Area<>(zones, Collections.emptyList(), 2);
        assertEquals(2, Area.mushroomGroupCount(area));
    }

    @Test
    public void testMushroomGroupCountEmptyForest() {
        Set<Zone.Forest> zones = new HashSet<>();
        Area<Zone.Forest> area = new Area<>(zones, Collections.emptyList(), 2);
        assertEquals(0, Area.mushroomGroupCount(area));
    }

    public void testAnimalsNoAnimals() {
        Set<Zone.Meadow> zones = new HashSet<>();
        zones.add(new Zone.Meadow(1, Collections.emptyList(), Zone.SpecialPower.HUNTING_TRAP));
        zones.add(new Zone.Meadow(3, Collections.emptyList(), Zone.SpecialPower.SHAMAN));
        Area<Zone.Meadow> area = new Area<>(zones, Collections.emptyList(), 2);
        Set<Animal> cancelledAnimals = new HashSet<>();
        cancelledAnimals.add(new Animal(1, Animal.Kind.MAMMOTH));
        assertEquals(0, Area.animals(area, cancelledAnimals).size());
    }

    @Test
    public void testAnimalsOneAnimalNotCancelled() {
        Set<Zone.Meadow> zones = new HashSet<>();
        List<Animal> animals = new ArrayList<>();
        animals.add(new Animal(3, Animal.Kind.AUROCHS));
        zones.add(new Zone.Meadow(42, animals, Zone.SpecialPower.PIT_TRAP));
        Area<Zone.Meadow> area = new Area<>(zones, Collections.emptyList(), 2);
        Set<Animal> cancelledAnimals = new HashSet<>();
        cancelledAnimals.add(new Animal(7, Animal.Kind.MAMMOTH));
        assertEquals(1, Area.animals(area, cancelledAnimals).size());
    }

    @Test
    public void testAnimalsMultipleAnimalsNotCancelled() {
        Set<Zone.Meadow> zones = new HashSet<>();
        List<Animal> animals = new ArrayList<>();
        animals.add(new Animal(3, Animal.Kind.MAMMOTH));
        animals.add(new Animal(4, Animal.Kind.AUROCHS));
        zones.add(new Zone.Meadow(23, animals, Zone.SpecialPower.RAFT));
        Area<Zone.Meadow> area = new Area<>(zones, Collections.emptyList(), 2);
        Set<Animal> cancelledAnimals = new HashSet<>();
        cancelledAnimals.add(new Animal(1, Animal.Kind.DEER));
        assertEquals(2, Area.animals(area, cancelledAnimals).size());
    }

    @Test
    public void testAnimalsAllAnimalsCancelled() {
        Set<Zone.Meadow> zones = new HashSet<>();
        List<Animal> animals = new ArrayList<>();
        animals.add(new Animal(6, Animal.Kind.DEER));
        animals.add(new Animal(3, Animal.Kind.TIGER));
        zones.add(new Zone.Meadow(45, animals, Zone.SpecialPower.WILD_FIRE));
        Area<Zone.Meadow> area = new Area<>(zones, Collections.emptyList(), 2);
        Set<Animal> cancelledAnimals = new HashSet<>(animals);
        assertEquals(0, Area.animals(area, cancelledAnimals).size());
    }

    @Test
    public void testAnimalsEmptyMeadow() {
        Set<Zone.Meadow> zones = new HashSet<>();
        Area<Zone.Meadow> area = new Area<>(zones, Collections.emptyList(), 2);
        Set<Animal> cancelledAnimals = new HashSet<>();
        cancelledAnimals.add(new Animal(90, Animal.Kind.TIGER));
        assertEquals(0, Area.animals(area, cancelledAnimals).size());
    }

    @Test
    public void testRiverFishCountNoLakes() {
        Set<Zone.River> zones = new HashSet<>();
        zones.add(new Zone.River(0, 0, new Zone.Lake(997, 0, Zone.SpecialPower.LOGBOAT)));
        zones.add(new Zone.River(2, 2, new Zone.Lake(996, 0, Zone.SpecialPower.LOGBOAT)));
        Area<Zone.River> area = new Area<>(zones, Collections.emptyList(), 2);
        assertEquals(2, Area.riverFishCount(area));
    }

    @Test
    public void testRiverFishCountWithLakes() {
        Set<Zone.River> zones = new HashSet<>();
        zones.add(new Zone.River(0, 0, new Zone.Lake(998, 0, Zone.SpecialPower.LOGBOAT)));
        Zone.Lake lake1 = new Zone.Lake(1000, 2, Zone.SpecialPower.LOGBOAT);
        zones.add(new Zone.River(1283, 0, lake1));
        zones.add(new Zone.River(267, 3, new Zone.Lake(999, 0, Zone.SpecialPower.LOGBOAT)));
        Zone.Lake lake2 = new Zone.Lake(5, 5, Zone.SpecialPower.LOGBOAT);
        zones.add(new Zone.River(134, 0, lake2));
        Area<Zone.River> area = new Area<>(zones, Collections.emptyList(), 2);
        assertEquals(10, Area.riverFishCount(area)); // 0 + 3 + 2 + 5
    }

    @Test
    public void testRiverFishCountSomeLakes() {
        Set<Zone.River> zones = new HashSet<>();
        zones.add(new Zone.River(1, 0, new Zone.Lake(1000, 0, Zone.SpecialPower.LOGBOAT)));
        Zone.Lake lake1 = new Zone.Lake(2, 3, Zone.SpecialPower.RAFT);
        zones.add(new Zone.River(3, 0, lake1));
        zones.add(new Zone.River(4, 2, new Zone.Lake(1001, 0, Zone.SpecialPower.LOGBOAT)));
        zones.add(new Zone.River(5, 5, new Zone.Lake(1002, 0, Zone.SpecialPower.LOGBOAT)));
        Area<Zone.River> area = new Area<>(zones, Collections.emptyList(), 2);
        assertEquals(10, Area.riverFishCount(area)); // 0 + 3 + 2 + 5
    }

    @Test
    public void testRiverFishCountEmptyRiver() {
        Set<Zone.River> zones = new HashSet<>();
        Area<Zone.River> area = new Area<>(zones, Collections.emptyList(), 2);
        assertEquals(0, Area.riverFishCount(area));
    }



        // Les autres tests précédents

        @Test
        public void testRiverSystemFishCountNoLakes() {
            Set<Zone.Water> zones = new HashSet<>();
            zones.add(new Zone.River(1, 2, null));
            zones.add(new Zone.River(2, 3, null));
            Area<Zone.Water> area = new Area<>(zones, Collections.emptyList(), 2);
            assertEquals(5, Area.riverSystemFishCount(area));
        }

        @Test
        public void testRiverSystemFishCountWithLakes() {
            Set<Zone.Water> zones = new HashSet<>();
            zones.add(new Zone.River(1, 2, null));
            Zone.Lake lake1 = new Zone.Lake(2, 3, null);
            zones.add(new Zone.River(3, 4, lake1));
            zones.add(new Zone.River(4, 5, null));
            Zone.Lake lake2 = new Zone.Lake(5, 6, null);
            zones.add(new Zone.River(6, 7, lake2));
            Area<Zone.Water> area = new Area<>(zones, Collections.emptyList(), 2);
            assertEquals(27, Area.riverSystemFishCount(area)); // 2 + (3 + 4) + 5 + (6 + 7)
        }

        @Test
        public void testRiverSystemFishCountSomeLakes() {
            Set<Zone.Water> zones = new HashSet<>();
            zones.add(new Zone.River(1, 2, null));
            Zone.Lake lake1 = new Zone.Lake(2, 3, null);
            zones.add(new Zone.River(3, 4, lake1));
            zones.add(new Zone.River(4, 5, null));
            zones.add(new Zone.River(5, 6, null));
            Area<Zone.Water> area = new Area<>(zones, Collections.emptyList(), 2);
            assertEquals(20, Area.riverSystemFishCount(area)); // 2 + (3 + 4) + 5 + 6
        }

        @Test
        public void testRiverSystemFishCountEmptyRiverSystem() {
            Set<Zone.Water> zones = new HashSet<>();
            Area<Zone.Water> area = new Area<>(zones, Collections.emptyList(), 2);
            assertEquals(0, Area.riverSystemFishCount(area));
        }

    @Test
    public void testLakeCountNoLakes() {
        Set<Zone.Water> zones = new HashSet<>();
        zones.add(new Zone.River(1, 2, null));
        zones.add(new Zone.River(2, 3, null));
        Area<Zone.Water> area = new Area<>(zones, Collections.emptyList(), 2);
        assertEquals(0, Area.lakeCount(area));
    }

    @Test
    public void testLakeCountWithLakes() {
        Set<Zone.Water> zones = new HashSet<>();
        zones.add(new Zone.River(1, 2, null));
        Zone.Lake lake1 = new Zone.Lake(2, 3, null);
        zones.add(new Zone.River(3, 4, lake1));
        zones.add(new Zone.River(4, 5, null));
        Zone.Lake lake2 = new Zone.Lake(5, 6, null);
        zones.add(new Zone.River(6, 7, lake2));
        Area<Zone.Water> area = new Area<>(zones, Collections.emptyList(), 2);
        assertEquals(2, Area.lakeCount(area));
    }

    @Test
    public void testLakeCountSomeLakes() {
        Set<Zone.Water> zones = new HashSet<>();
        zones.add(new Zone.River(1, 2, null));
        Zone.Lake lake1 = new Zone.Lake(2, 3, null);
        zones.add(new Zone.River(3, 4, lake1));
        zones.add(new Zone.River(4, 5, null));
        zones.add(new Zone.River(5, 6, null));
        Area<Zone.Water> area = new Area<>(zones, Collections.emptyList(), 2);
        assertEquals(1, Area.lakeCount(area));
    }

    @Test
    public void testLakeCountEmptyRiverSystem() {
        Set<Zone.Water> zones = new HashSet<>();
        Area<Zone.Water> area = new Area<>(zones, Collections.emptyList(), 2);
        assertEquals(0, Area.lakeCount(area));
    }

    @Test
    public void testMajorityOccupantsEmpty() {
        Area<Zone.Forest> area = new Area<>(Collections.emptySet(), Collections.emptyList(), 2);
        assertNull(area.majorityOccupants());
    }

    @Test
    public void testMajorityOccupantsSingleOccupant() {
        List<PlayerColor> occupants = Collections.singletonList(PlayerColor.RED);
        Area<Zone.Forest> area = new Area<>(Collections.emptySet(), occupants, 2);
        Set<PlayerColor> expected = new HashSet<>(Collections.singletonList(PlayerColor.RED));
        assertEquals(expected, area.majorityOccupants());
    }

    @Test
    public void testMajorityOccupantsEqualOccupants() {
        List<PlayerColor> occupants = Arrays.asList(PlayerColor.RED, PlayerColor.BLUE, PlayerColor.GREEN);
        Area<Zone.Forest> area = new Area<>(Collections.emptySet(), occupants, 2);
        Set<PlayerColor> expected = new HashSet<>(occupants);
        assertEquals(expected, area.majorityOccupants());
    }

    @Test
    public void testMajorityOccupantsMajorityOccupant() {
        List<PlayerColor> occupants = Arrays.asList(PlayerColor.RED, PlayerColor.RED, PlayerColor.BLUE, PlayerColor.GREEN);
        Area<Zone.Forest> area = new Area<>(Collections.emptySet(), occupants, 2);
        Set<PlayerColor> expected = new HashSet<>(Collections.singletonList(PlayerColor.RED));
        assertEquals(expected, area.majorityOccupants());
    }
    @Test
    public void testConnectToIdenticalAreas() {
        Set<Zone.Forest> zones = new HashSet<>();
        zones.add(new Zone.Forest(1, Zone.Forest.Kind.PLAIN));
        zones.add(new Zone.Forest(2, Zone.Forest.Kind.WITH_MENHIR));
        List<PlayerColor> occupants = Arrays.asList(PlayerColor.RED, PlayerColor.BLUE);
        Area<Zone.Forest> area1 = new Area<>(zones, occupants, 4);
        Area<Zone.Forest> area2 = new Area<>(zones, occupants, 4);
        Area<Zone.Forest> connectedArea = area1.connectTo(area2);
        assertEquals(2, connectedArea.openConnections());
    }

    @Test
    public void testConnectToDifferentAreas() {
        Set<Zone.Forest> zones1 = new HashSet<>();
        zones1.add(new Zone.Forest(1, Zone.Forest.Kind.PLAIN));
        List<PlayerColor> occupants1 = Collections.singletonList(PlayerColor.RED);
        Area<Zone.Forest> area1 = new Area<>(zones1, occupants1, 2);

        Set<Zone.Forest> zones2 = new HashSet<>();
        zones2.add(new Zone.Forest(2, Zone.Forest.Kind.WITH_MENHIR));
        List<PlayerColor> occupants2 = Collections.singletonList(PlayerColor.BLUE);
        Area<Zone.Forest> area2 = new Area<>(zones2, occupants2, 3);

        Area<Zone.Forest> connectedArea = area1.connectTo(area2);
        assertEquals(3, connectedArea.openConnections());
        assertEquals(2, connectedArea.zones().size());
        assertTrue(connectedArea.occupants().containsAll(occupants1));
        assertTrue(connectedArea.occupants().containsAll(occupants2));
    }

    @Test
    public void testConnectToEmptyArea() {
        Set<Zone.Forest> zones = new HashSet<>();
        zones.add(new Zone.Forest(1, Zone.Forest.Kind.PLAIN));
        List<PlayerColor> occupants = Collections.singletonList(PlayerColor.RED);
        Area<Zone.Forest> area1 = new Area<>(zones, occupants, 2);
        Area<Zone.Forest> emptyArea = new Area<>(Collections.emptySet(), Collections.emptyList(), 1);
        Area<Zone.Forest> connectedArea = area1.connectTo(emptyArea);
        assertEquals(1, connectedArea.openConnections());
        assertEquals(area1.zones(), connectedArea.zones());
        assertEquals(area1.occupants(), connectedArea.occupants());
    }

    @Test
    public void testWithInitialOccupantAlreadyOccupied() {
        Set<Zone.Forest> zones = Collections.singleton(new Zone.Forest(1, Zone.Forest.Kind.PLAIN));
        List<PlayerColor> occupants = Collections.singletonList(PlayerColor.RED);
        Area<Zone.Forest> area = new Area<>(zones, occupants, 2);

        assertThrows(IllegalArgumentException.class, ()-> area.withInitialOccupant(PlayerColor.BLUE));
    }

    @Test
    public void testWithInitialOccupantNotOccupied() {
        Set<Zone.Forest> zones = Collections.singleton(new Zone.Forest(1, Zone.Forest.Kind.PLAIN));
        List<PlayerColor> occupants = Collections.emptyList();
        Area<Zone.Forest> area = new Area<>(zones, occupants, 2);
        Area<Zone.Forest> updatedArea = area.withInitialOccupant(PlayerColor.RED);
        assertEquals(1, updatedArea.occupants().size());
        assertTrue(updatedArea.occupants().contains(PlayerColor.RED));
    }



    @Test
    public void testWithoutOccupantPresent() {
        Set<Zone.Forest> zones = Collections.singleton(new Zone.Forest(1, Zone.Forest.Kind.PLAIN));
        List<PlayerColor> occupants = new ArrayList<>(Arrays.asList(PlayerColor.RED, PlayerColor.BLUE));
        Area<Zone.Forest> area = new Area<>(zones, occupants, 2);
        Area<Zone.Forest> updatedArea = area.withoutOccupant(PlayerColor.RED);
        assertEquals(1, updatedArea.occupants().size());
        assertFalse(updatedArea.occupants().contains(PlayerColor.RED));
    }

    @Test
    public void testWithoutOccupantAbsent() {
        Set<Zone.Forest> zones = Collections.singleton(new Zone.Forest(1, Zone.Forest.Kind.PLAIN));
        List<PlayerColor> occupants = Collections.singletonList(PlayerColor.RED);
        Area<Zone.Forest> area = new Area<>(zones, occupants, 2);
        assertThrows(IllegalArgumentException.class, ()-> area.withInitialOccupant(PlayerColor.BLUE));
    }

    @Test
    public void testWithoutOccupantsWithOccupants() {
        Set<Zone.Forest> zones = Collections.singleton(new Zone.Forest(1, Zone.Forest.Kind.PLAIN));
        List<PlayerColor> occupants = new ArrayList<>(Arrays.asList(PlayerColor.RED, PlayerColor.BLUE));
        Area<Zone.Forest> area = new Area<>(zones, occupants, 2);
        Area<Zone.Forest> updatedArea = area.withoutOccupants();
        assertTrue(updatedArea.occupants().isEmpty());
    }

    @Test
    public void testWithoutOccupantsWithoutOccupants() {
        Set<Zone.Forest> zones = Collections.singleton(new Zone.Forest(1, Zone.Forest.Kind.PLAIN));
        List<PlayerColor> occupants = Collections.emptyList();
        Area<Zone.Forest> area = new Area<>(zones, occupants, 2);
        Area<Zone.Forest> updatedArea = area.withoutOccupants();
        assertEquals(0, updatedArea.occupants().size());
    }













}




