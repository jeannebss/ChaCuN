package ch.epfl.chacun;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ZonePartitionsTest {

    @Test
    void zonePartitionsIsImmutable() {
        var f0 = new Zone.Forest(0, Zone.Forest.Kind.PLAIN);
        var f1 = new Zone.Forest(1, Zone.Forest.Kind.PLAIN);
        var f2 = new Zone.River(2, 5, null);
        var f3 = new Zone.River(3, 3, null);
        var f4 = new Zone.Meadow(4, new ArrayList<>(), null);
        var f5 = new Zone.Meadow(5, new ArrayList<>(), null);

        var a0 = new Area<>(Set.of(f0), List.of(), 0);
        var a1 = new Area<>(Set.of(f1), List.of(), 0);
        var a2 = new Area<>(Set.of(f2), List.of(), 0);
        var a3 = new Area<>(Set.of(f3), List.of(), 0);
        var a4 = new Area<>(Set.of(f4), List.of(), 0);
        var a5 = new Area<>(Set.of(f5), List.of(), 0);
        var areas1 = new HashSet<Area<Zone.Forest>>();
        var areas2 = new HashSet<Area<Zone.River>>();
        var areas3 = new HashSet<Area<Zone.Meadow>>();
        areas1.add(a0);
        areas1.add(a1);
        areas2.add(a2);
        areas2.add(a3);
        areas3.add(a4);
        areas3.add(a5);

        var partition1 = new ZonePartition<>(areas1);
        var partition2 = new ZonePartition<>(areas2);
        var partition3 = new ZonePartition<>(areas3);

        var partitions = new ZonePartitions(partition1, partition3, partition2, null);


        areas1.clear();
        //partition1.areas().remove(f1);
        assertEquals(partition1, partitions.forests());
        assertEquals(partition2, partitions.rivers());
        assertEquals(partition3, partitions.meadows());
        assertEquals(null, partitions.riverSystems());
        //assertEquals(null, partitions.meadows());

    }


    @Test
    void zonePartitionsBuilderTest() {
        var f0 = new Zone.Forest(0, Zone.Forest.Kind.PLAIN);
        var f1 = new Zone.Forest(1, Zone.Forest.Kind.PLAIN);
        var f2 = new Zone.River(2, 5, null);
        var f3 = new Zone.River(3, 3, null);
        var f4 = new Zone.Meadow(4, new ArrayList<>(), null);
        var f5 = new Zone.Meadow(5, new ArrayList<>(), null);
        var f6 = new Zone.Lake(3, 3, null);
        var f7 = new Zone.River(2, 5, f6);



        var a0 = new Area<>(Set.of(f0), List.of(), 0);
        var a1 = new Area<>(Set.of(f1), List.of(), 0);
        var a2 = new Area<>(Set.of(f2), List.of(), 0);
        var a3 = new Area<>(Set.of(f3), List.of(), 0);
        var a4 = new Area<>(Set.of(f4), List.of(), 0);
        var a5 = new Area<>(Set.of(f5), List.of(), 0);
        var a7 = new Area<>(Set.of(f7), List.of(), 0);

        var areas1 = new HashSet<Area<Zone.Forest>>();
        var areas2 = new HashSet<Area<Zone.River>>();
        var areas3 = new HashSet<Area<Zone.Meadow>>();

        areas1.add(a0);
        areas1.add(a1);
        areas2.add(a2);
        areas2.add(a3);
        areas3.add(a4);
        areas3.add(a5);




        var partition1 = new ZonePartition<>(areas1);
        var partition2 = new ZonePartition<>(areas2);
        var partition3 = new ZonePartition<>(areas3);



        var partitions = new ZonePartitions(partition1, partition3, partition2, new ZonePartition<>(new HashSet<>()));


        var builder = new ZonePartitions.Builder(partitions);
        assertEquals(partition1, builder.build().forests());

    }


    @Test
    void addTileTests() {
        var f0 = new Zone.Forest(0, Zone.Forest.Kind.PLAIN);
        var f1 = new Zone.Forest(1, Zone.Forest.Kind.PLAIN);
        var f2 = new Zone.River(2, 5, null);
        var f3 = new Zone.River(3, 3, null);
        var f4 = new Zone.Meadow(4, new ArrayList<>(), null);
        var f5 = new Zone.Meadow(5, new ArrayList<>(), null);
        var f6 = new Zone.Lake(3, 3, null);
        var f7 = new Zone.River(2, 5, f6);



        var a0 = new Area<>(Set.of(f0), List.of(), 0);
        var a1 = new Area<>(Set.of(f1), List.of(), 0);
        var a2 = new Area<>(Set.of(f2), List.of(), 0);
        var a3 = new Area<>(Set.of(f3), List.of(), 0);
        var a4 = new Area<>(Set.of(f4), List.of(), 0);
        var a5 = new Area<>(Set.of(f5), List.of(), 0);
        var a7 = new Area<>(Set.of(f7), List.of(), 0);

        var areas1 = new HashSet<Area<Zone.Forest>>();
        var areas2 = new HashSet<Area<Zone.River>>();
        var areas3 = new HashSet<Area<Zone.Meadow>>();

        areas1.add(a0);
        areas1.add(a1);
        areas2.add(a2);
        areas2.add(a3);
        areas3.add(a4);
        areas3.add(a5);




        var partition1 = new ZonePartition<>(areas1);
        var partition2 = new ZonePartition<>(areas2);
        var partition3 = new ZonePartition<>(areas3);



        var partitions = new ZonePartitions(partition1, partition3, partition2, new ZonePartition<>(new HashSet<>()));




    }






}
