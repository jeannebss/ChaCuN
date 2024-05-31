package ch.epfl.chacun.gui;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/** Final class that loads the images of the game
 *
 * @author Jeanne
 * @author Guillaume
 */
public final class ImageLoader {

    // Private constructor to prevent instantiation
    private ImageLoader(){}

    //to prevent a one digit case
    private static final int AT_LEAST_TWO_DIGITS = 10;

    /**
     * Constant string for the size of the tiles and markers
     * Distinction between the pixel size and the fit size
     * Distinction between the large and normal tiles, and the marker
     */
    public static final int LARGE_TILE_PIXEL_SIZE = 512;
    public static final int LARGE_TILE_FIT_SIZE = 256;
    public static final int NORMAL_TILE_PIXEL_SIZE = 256;
    public static final int NORMAL_TILE_FIT_SIZE = 128;
    public static final int MARKER_PIXEL_SIZE = 96;
    public static final int MARKER_FIT_SIZE = 48;

    /** Load the normal image of the tile associated with the id
     *
     * @param id the identifier of the tile
     * @return the wanted image
     */
    public static Image normalImageForTile(int id){
        return new Image(STR."/256/\{id < AT_LEAST_TWO_DIGITS ? "0" : ""}\{id}.jpg");
    }

    /** Load the large image of the tile associated with the id
     *
     * @param id the identifier of the tile
     * @return the wanted image
     */
    public static Image largeImageForTile(int id){
        return new Image(STR."/512/\{id < AT_LEAST_TWO_DIGITS ? "0" : ""}\{id}.jpg");
    }

    /** Public method that creates an ImageView and fits it to a constant size
     * The Height and Width are set to the constant size
     *
     * @param constant the constant size to fit the ImageView
     * @return the new ImageView
     */
    public static ImageView createAndFit(int constant){
        ImageView imageView = new ImageView();

        imageView.setFitHeight(constant);
        imageView.setFitWidth(constant);

        return imageView;
    }
}