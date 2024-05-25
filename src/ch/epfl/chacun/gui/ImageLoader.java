package ch.epfl.chacun.gui;/*
 *	Author:      Guillaume, Jeanne
 *	Date:        19/04/2024
 */

import javafx.scene.image.Image;

import static java.lang.StringTemplate.STR;

public class ImageLoader {

    private ImageLoader(){}

    public static final int LARGE_TILE_PIXEL_SIZE = 512;
    public static final int LARGE_TILE_FIT_SIZE = 256;
    public static final int NORMAL_TILE_PIXEL_SIZE = 256;
    public static final int NORMAL_TILE_FIT_SIZE = 128;
    public static final int MARKER_PIXEL_SIZE = 96;
    public static final int MARKER_FIT_SIZE = 48;

    //

    public static Image normalImageForTile(int id){
        return new Image(STR."/256/\{id<10? "0":""}\{id}.jpg");
    }

    public static Image largeImageForTile(int id){
        return new Image(STR."/512/\{id<10? "0":""}\{id}.jpg");
    }
}
