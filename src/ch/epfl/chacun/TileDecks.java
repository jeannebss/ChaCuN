package ch.epfl.chacun;


import java.util.*;
import java.util.function.Predicate;

/**
 * A record representing the decks of tiles
 * Contains the start, normal and menhir decks
 * Makes the decks immutable
 *
 * @author Jeanne
 * @author Guillaume
 * @param startTiles the start tiles
 * @param normalTiles the normal tiles
 * @param menhirTiles the menhir tiles
 */
public record TileDecks(List<Tile> startTiles, List<Tile> normalTiles, List<Tile> menhirTiles) {

    /** Constructs a TileDecks with the given
     * start, normal and menhir decks
     * Makes the decks immutable
     */
    public TileDecks {
        startTiles = List.copyOf(startTiles);
        normalTiles = List.copyOf(normalTiles);
        menhirTiles = List.copyOf(menhirTiles);
    }

    /**
     * Returns the size of the deck of the given kind
     *
     * @param kind the kind of the deck
     * @return the size of the deck
     */
    public int deckSize(Tile.Kind kind) {
        return getDeckByKind(kind).size();
    }

    /**
     * Returns the top tile of the deck of the given kind,
     * or null if the deck is empty
     *
     * @param kind the kind of the deck
     * @return the top tile of the deck
     */
    public Tile topTile(Tile.Kind kind) {
        List<Tile> deck = getDeckByKind(kind);
        return deck.isEmpty() ? null : deck.getFirst();
        //TODO check lequel est le mieux
        //return (deckSize(kind) != 0) ? getDeckByKind(kind).getFirst() : null;
    }

    /**
     * Returns a new TileDecks with the top tile of the given kind drawn
     *
     * @param kind the kind of the deck
     * @return a new TileDecks with the top tile drawn
     * @throws IllegalArgumentException if the deck is empty
     */
    public TileDecks withTopTileDrawn(Tile.Kind kind) {
        Preconditions.checkArgument(deckSize(kind)!= 0);

        return switch (kind) {
            case START -> new TileDecks(startTiles.subList(1, startTiles.size()), normalTiles, menhirTiles);
            case NORMAL -> new TileDecks(startTiles, normalTiles.subList(1, normalTiles.size()), menhirTiles);
            case MENHIR -> new TileDecks(startTiles,normalTiles, menhirTiles.subList(1, menhirTiles.size()));
        };
    }

    /**
     * Returns a new TileDecks with the top tile of the given kind drawn
     * until the predicate is satisfied
     *
     * @param kind the kind of the deck
     * @param predicate the predicate to satisfy
     * @return a new TileDecks with the top tile drawn until the predicate is satisfied
     */
    public TileDecks withTopTileDrawnUntil(Tile.Kind kind, Predicate<Tile> predicate){
        return (!predicate.test(this.topTile(kind)) && deckSize(kind) != 0) ?
                this.withTopTileDrawn(kind).withTopTileDrawnUntil(kind, predicate) : this;
    }

    /**
     * Returns the deck according to its kind
     *
     * @param kind the kind of the deck
     * @return the deck wanted
     */
    private List<Tile> getDeckByKind(Tile.Kind kind) {
        return switch (kind) {
            case START -> startTiles;
            case NORMAL -> normalTiles;
            case MENHIR -> menhirTiles;
        };
    }
}