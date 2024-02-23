package ch.epfl.chacun;

/** Represents the number of points for a given forest, river, meadow, river system, with logboat or raft
 *
 * @author Jeanne
 * @author Guillaume
 */
public final class Points {

    // Prevents the Points class from being instantiated
    private Points() {}

    /** Returns the number of points for a given forest
     *
     * @param tileCount the number of tiles forming the forest
     * @param mushroomGroupCount the number of mushroom groups in the forest
     * @return the number of points for the forest
     */
    public static int forClosedForest(int tileCount, int mushroomGroupCount){
        Preconditions.checkArgument(tileCount > 1 && mushroomGroupCount >= 0);
        return 2 * tileCount + 3 * mushroomGroupCount;
    }

    /** Returns the number of points for a given river
     *
     * @param tileCount the number of tiles forming the river
     * @param fishCount the number of fish in the river
     * @return the number of points for the river
     */
    public static int forClosedRiver(int tileCount, int fishCount){
        Preconditions.checkArgument(tileCount > 1 && fishCount >= 0);
        return tileCount + fishCount;
    }

    /** Returns the number of points for a given meadow
     *
     * @param mammothCount the number of mammoths in the meadow
     * @param aurochsCount the number of aurochs in the meadow
     * @param deerCount the number of deers in the meadow
     * @return the number of points for the meadow
     */
    public static int forMeadow(int mammothCount, int aurochsCount, int deerCount){
        Preconditions.checkArgument(mammothCount >= 0 && aurochsCount >= 0 && deerCount >= 0);
        return 3 * mammothCount + 2 * aurochsCount + deerCount;
    }

    /** Returns the number of points for a given river system
     *
     * @param fishCount the number of fish in the lake
     * @return the number of points for the river system
     */
    public static int forRiverSystem(int fishCount){
        Preconditions.checkArgument(fishCount >= 0);
        return fishCount;
    }

    /** Returns the number of points for a given river system with a logboat
     *
     * @param lakeCount the number of lake in the river system
     * @return the number of points for the river system with a logboat
     */
    public static int forLogboat(int lakeCount){
        Preconditions.checkArgument(lakeCount > 0);
        return 2 * lakeCount;
    }

    /** Returns the number of points for a given river system with a raft
     *
     * @param lakeCount the number of lake in the river system
     * @return the number of points for the river system with a raft
     */
    public static int forRaft(int lakeCount){
        Preconditions.checkArgument(lakeCount > 0);
        return lakeCount;}
}