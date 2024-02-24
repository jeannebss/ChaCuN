package ch.epfl.chacun;


import java.util.*;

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
        if (kind == Tile.Kind.START && startTiles.isEmpty() ||
                (kind == Tile.Kind.NORMAL && normalTiles.isEmpty()) ||
                (kind == Tile.Kind.MENHIR && menhirTiles.isEmpty())) {
            return null;
        }

        if (kind == Tile.Kind.START)
            return startTiles.getFirst();
        else if (kind == Tile.Kind.NORMAL)
            return normalTiles.getFirst();
        else
            return menhirTiles.getFirst();

    }

    public TileDecks withTopTileDrawn(Tile.Kind kind) {
        Preconditions.checkArgument((kind == Tile.Kind.START && !startTiles.isEmpty()) ||
                (kind == Tile.Kind.NORMAL && !normalTiles.isEmpty()) ||
                (kind == Tile.Kind.MENHIR && !menhirTiles.isEmpty()));

        if (kind == Tile.Kind.START) {
            startTiles.remove(0);
            return new TileDecks(startTiles, normalTiles, menhirTiles);
        } else if (kind == Tile.Kind.NORMAL) {
            normalTiles.remove(0);
            return new TileDecks(startTiles, normalTiles, menhirTiles);
        } else {
            menhirTiles.remove(0);
            return new TileDecks(startTiles, normalTiles, menhirTiles);
        }
    }

    //public TileDecks withTopTileDrawnUntil(Tile.Kind kind, Predicate<Tile> predicate);
}