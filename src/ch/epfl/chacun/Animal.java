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
        //The animal is a Mammoth
        MAMMOTH,
        //The animal is an Aurochs
        AUROCHS,
        //The animal is a Deer
        DEER,
        //The animal is a Tiger
        TIGER
    }

    /**
     * Getter for the tile id where the animal is*
     *
     * @return the tile id
     */
    public int tileId() {return Zone.tileId(id/10);}
}