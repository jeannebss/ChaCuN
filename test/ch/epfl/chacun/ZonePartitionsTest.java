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

        var meadow1 = new Zone.Meadow(12, new ArrayList<>(), null);
        var meadow2 = new Zone.Meadow(13, new ArrayList<>(), null);
        var riverNoLake = new Zone.River(14, 3, null);
        var Lake1 = new Zone.Lake(7, 2, null);
        var riverLake1 = new Zone.River(15, 3, Lake1);
        var forest4 =new Zone.Forest(11, Zone.Forest.Kind.WITH_MENHIR);

        var side1 = new TileSide.Forest(new Zone.Forest(11, Zone.Forest.Kind.WITH_MENHIR));
        var side2 = new TileSide.Meadow(meadow1);
        var side3= new TileSide.River(meadow1, riverLake1, meadow2);
        var side4 = new TileSide.River(meadow1, riverNoLake, meadow2);




        var partition1 = new ZonePartition<>(areas1);
        var partition2 = new ZonePartition<>(areas2);
        var partition3 = new ZonePartition<>(areas3);




        var partitions = new ZonePartitions(partition1, partition3, partition2, new ZonePartition<>(new HashSet<>()));
        var tileToAdd1 = new Tile(11, Tile.Kind.NORMAL, side1, side2, side3, side4);
        var builders = new ZonePartitions.Builder(partitions);


        builders.addTile(tileToAdd1);


        var builder1 = new ZonePartition.Builder<>(partition1);
        builder1.addSingleton(forest4, 2);
        var builder2 = new ZonePartition.Builder<>(partition2);
        builder2.addSingleton(riverLake1, 2);
        builder2.addSingleton(riverNoLake, 2);


        var aTest1 = new Area<>(Set.of(forest4), List.of(), 1);
        areas1.add(aTest1);
        var partitionTest1 = new ZonePartition<>(areas1); // je le refais ca la classe est immuable et donc perméable aux modifs

        var aTest2 = new Area<Zone>(Set.of(riverLake1), List.of(), 1);

        var areaTest = new Area<>(Set.of(riverNoLake), List.of(), 2);

        var partitionTestNull = new ZonePartition<>(Set.of(areaTest));



        assertEquals(partitionTest1, builders.build().forests() );
        assertEquals(partitionTestNull, builders.build().riverSystems() );
        //assertEquals(builder2.build().areas(), builders.build().rivers() );
        //assertEquals(builder2.build().areas(), builders.build().rivers() );

    }






}
