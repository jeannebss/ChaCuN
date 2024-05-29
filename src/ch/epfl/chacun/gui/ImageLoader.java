package ch.epfl.chacun.gui;/*
 *	Author:      Guillaume, Jeanne
 *	Date:        19/04/2024
 */

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import static java.lang.StringTemplate.STR;

/** Classe qui donne l'image de tuile
 *
 * @author Jeanne
 * @author Guillaume
 */
public final class ImageLoader {


    private ImageLoader(){}

    /**
     * Ce sont les tailles en pixels des differentes images selon l'endroit ou elles sont affichées
     */
    public static final int LARGE_TILE_PIXEL_SIZE = 512;
    public static final int LARGE_TILE_FIT_SIZE = 256;
    public static final int NORMAL_TILE_PIXEL_SIZE = 256;
    public static final int NORMAL_TILE_FIT_SIZE = 128;
    public static final int MARKER_PIXEL_SIZE = 96;
    public static final int MARKER_FIT_SIZE = 48;


    /**
     *
     * @param id identifiant de la tuile
     * @return l'image de taille normale de la tuille associée à id
     */
    public static Image normalImageForTile(int id){
        return new Image(STR."/256/\{id < 10 ? "0" : ""}\{id}.jpg");
    }

    /**
     *
     * @param id identifiant de la tuile
     * @return l'image de grande taille de la tuille associée à id
     */
    public static Image largeImageForTile(int id){
        return new Image(STR."/512/\{id < 10 ? "0" : ""}\{id}.jpg");
    }

    public static ImageView createAndFit(int constant){
        ImageView imageView = new ImageView();
        imageView.setFitHeight(constant);
        imageView.setFitWidth(constant);
        return imageView;
    }
}
