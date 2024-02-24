package ch.epfl.chacun;

/** A record representing a position in a 2D grid
 * A position is represented by its x and y coordinates
 *
 * @author Jeanne
 * @author Guillaume
 */
public record Pos(int x, int y){

    // The origin of the coordinate system
    public final static Pos ORIGIN = new Pos(0, 0);

    /** Translate the position by dX and dY
     *
     * @param dX the translation on the x axis
     * @param dY the translation on the y axis
     * @return a new position translated by dX and dY
     */
    public Pos translated(int dX, int dY){
        return new Pos(x+dX, y+dY);
    }

    /** Return the neighbor of the position in the given direction
     *
     * @param direction the direction of the neighbor
     * @return the neighbor of the position in the given direction
     */
    public Pos neighbor(Direction direction){
        return switch (direction) {
            case N -> new Pos(x, y - 1);
            case E -> new Pos(x + 1, y);
            case S -> new Pos(x, y + 1);
            case W -> new Pos(x - 1, y);
        };
    }
}