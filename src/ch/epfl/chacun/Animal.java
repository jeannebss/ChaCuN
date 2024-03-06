package ch.epfl.chacun;

/**
 * A record representing an animal in the game
 *
 * @param id the id of the animal
 * @param kind the kind of the animal
 * @author Jeanne
 * @author Guillaume
 */
public record Animal(int id, Kind kind) {

    // The different kinds of animals
    public enum Kind{
        MAMMOTH,
        AUROCHS,
        DEER,
        TIGER
    }

    /**
     * Getter for the tile id where the animal is*
     *
     * @return the tile id
     */
    public int tileId() {
        return id / 100;
    }
}