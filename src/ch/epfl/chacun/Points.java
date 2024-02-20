package ch.epfl.chacun;/*
 *	Author:      Jeanne
 *	Date:        20/02/2024
 */

public final class Points {
    private Points() {}

    public static int forClosedForest(int tileCount, int mushroomGroupCount){
        Preconditions.checkArgument(tileCount > 1 && mushroomGroupCount >= 0);
        return 2 * tileCount + 3 * mushroomGroupCount;
    }

    public static int forClosedRiver(int tileCount, int fishCount){
        Preconditions.checkArgument(tileCount > 1 && fishCount >= 0);
        return tileCount + fishCount;
    }

    public static int forMeadow(int mammothCount, int aurochsCount, int deerCount){
        Preconditions.checkArgument(mammothCount >= 0 && aurochsCount >= 0 && deerCount >= 0);
        return 3 * mammothCount + 2 * aurochsCount + deerCount;
    }

    public static int forRiverSystem(int fishCount){
        Preconditions.checkArgument(fishCount >= 0);
        return fishCount;
    }

    public static int forLogboat(int lakeCount){
        Preconditions.checkArgument(lakeCount > 0);
        return 2 * lakeCount;
    }

    public static int forRaft(int lakeCount){
        Preconditions.checkArgument(lakeCount > 0);
        return lakeCount;}
}
