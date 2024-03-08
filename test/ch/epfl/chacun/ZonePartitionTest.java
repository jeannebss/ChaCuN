package ch.epfl.chacun;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ZonePartitionTest {

    @Test
    public void testZonePartition() {
        // Création de quelques aires
        Area<Zone.Forest> area1 = new Area<>(Set.of(new Zone.Forest(1, Zone.Forest.Kind.PLAIN)), List.of(PlayerColor.RED), 2);
        Area<Zone.Forest> area2 = new Area<>(Set.of(new Zone.Forest(2, Zone.Forest.Kind.WITH_MENHIR)), List.of(PlayerColor.BLUE), 3);

        // Création de la partition de zones
        ZonePartition<Zone.Forest> zonePartition = new ZonePartition.Builder<>(new ZonePartition<>(Set.of(area1, area2)))
                .build();

        // Vérification de la présence des aires dans la partition
        assertTrue(zonePartition.areaContaining(new Zone.Forest(1, Zone.Forest.Kind.PLAIN)).equals(area1));
        assertTrue(zonePartition.areaContaining(new Zone.Forest(2, Zone.Forest.Kind.WITH_MENHIR)).equals(area2));
    }

    @Test
    public void testZonePartitionBuilder() {
        // Création de quelques aires
        Area<Zone.Forest> area1 = new Area<>(Set.of(new Zone.Forest(1, Zone.Forest.Kind.PLAIN)), List.of(PlayerColor.RED), 2);
        Area<Zone.Forest> area2 = new Area<>(Set.of(new Zone.Forest(2, Zone.Forest.Kind.WITH_MENHIR)), List.of(PlayerColor.BLUE), 3);

        // Création d'une partition de zones existante
        ZonePartition<Zone.Forest> existingZonePartition = new ZonePartition<>(Set.of(area1, area2));

        // Création d'un builder à partir de la partition existante
        ZonePartition.Builder<Zone.Forest> builder = new ZonePartition.Builder<>(existingZonePartition);

        // Vérification de la présence des aires dans le builder
        assertTrue(builder.build().areaContaining(new Zone.Forest(1, Zone.Forest.Kind.PLAIN)) != null);
        assertTrue(builder.build().areaContaining(new Zone.Forest(2, Zone.Forest.Kind.WITH_MENHIR)) != null);

        // Ajout d'une nouvelle aire à la partition
        builder.addSingleton(new Zone.Forest(3, Zone.Forest.Kind.PLAIN), 2);

        // Vérification de la présence de la nouvelle aire dans le builder
        assertTrue(builder.build().areaContaining(new Zone.Forest(3, Zone.Forest.Kind.PLAIN)) != null);
    }
}