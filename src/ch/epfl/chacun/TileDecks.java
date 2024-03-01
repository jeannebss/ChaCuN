package ch.epfl.chacun;


import java.util.*;
import java.util.function.Predicate;

public record TileDecks(List<Tile> startTiles, List<Tile> normalTiles, List<Tile> menhirTiles) {

    public TileDecks {
        startTiles = List.copyOf(startTiles);
        normalTiles = List.copyOf(normalTiles);
        menhirTiles = List.copyOf(menhirTiles);
    }

    public int deckSize(Tile.Kind kind) {
        return switch (kind) {
            case START -> startTiles.size();
            case NORMAL -> normalTiles.size();
            case MENHIR -> menhirTiles.size();
        };
    }

    public Tile topTile(Tile.Kind kind) {
        if (deckSize(kind) == 0) {
            return null;
        }

        return switch (kind) {
            case START -> startTiles.getFirst();
            case NORMAL -> normalTiles.getFirst();
            case MENHIR -> menhirTiles.getFirst();
        };
    }

    public TileDecks withTopTileDrawn(Tile.Kind kind) {
        Preconditions.checkArgument(deckSize(kind)!= 0);

        switch (kind) {
            case START -> {return new TileDecks(startTiles.subList(1, startTiles.size()), normalTiles, menhirTiles);}
            case NORMAL -> {return new TileDecks(startTiles, normalTiles.subList(1, normalTiles.size()), menhirTiles);}
            case MENHIR -> {return new TileDecks(startTiles,normalTiles, menhirTiles.subList(1, menhirTiles.size()));}
        };
        return new TileDecks(startTiles, normalTiles, menhirTiles);
    }

    public TileDecks withTopTileDrawnUntil(Tile.Kind kind, Predicate<Tile> predicate){
        Preconditions.checkArgument(!startTiles.isEmpty() || !normalTiles.isEmpty() || !menhirTiles.isEmpty());

        if(!predicate.test(topTile(kind))){
            return(withTopTileDrawn(kind).withTopTileDrawnUntil(kind, predicate));
        }
        else
            return new TileDecks(startTiles, normalTiles, menhirTiles);


        /*switch (kind){
            case START -> {
                while(predicate.test(topTile(Tile.Kind.START)) || !startTiles.isEmpty())
                    startTiles.remove(0);
            }
            case NORMAL -> {
                while(predicate.test(topTile(Tile.Kind.NORMAL)) || !normalTiles.isEmpty())
                    normalTiles.remove(0);
            }
            case MENHIR -> {
                while(predicate.test(topTile(Tile.Kind.MENHIR)) || !menhirTiles.isEmpty())
                    menhirTiles.remove(0);
            }
        }

        return new TileDecks(startTiles, normalTiles, menhirTiles);*/
    }
}