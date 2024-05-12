package ch.epfl.chacun.gui;

import ch.epfl.chacun.Base32;
import ch.epfl.chacun.Tile;
import ch.epfl.chacun.Tiles;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.util.*;
import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;
import java.util.stream.Collectors;

public class Main extends Application {




    public void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {

        Parameters parameters = getParameters();
        List<String> players = parameters.getUnnamed();
        Map<String, String> seed = parameters.getNamed();
        long graine = Long.parseUnsignedLong(seed.get("seed"));

        if(players.size() > 5 || players.size()<2 || graine > (1 << 64 -1))
            throw new IllegalArgumentException();

        RandomGenerator randomFactory = RandomGeneratorFactory.getDefault().create(graine);

        List<Tile> shuffledTiles = List.copyOf(Tiles.TILES);
        Collections.shuffle(shuffledTiles, randomFactory);
        Map<Tile.Kind, List<Tile>> groups = shuffledTiles.stream().collect(Collectors.groupingBy(Tile::kind));

        List<Tile> normalTiles = groups.get(Tile.Kind.NORMAL);
        List<Tile> menhirTiles = groups.get(Tile.Kind.MENHIR);









    }
}
