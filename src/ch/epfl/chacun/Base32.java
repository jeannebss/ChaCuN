package ch.epfl.chacun;/*
 *	Author:      Jeanne, Guillaume
 *	Date:        08/05/2024
 */


/** Classe de l'encodage des actions
 * @author Jeanne
 * @author Guillaume
 *
 */
public final class Base32 {

    /**
     * Un alphabet permetant de base dans laquelle doivent se trouver tous les caractères des mots
     *
     */
    public static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

    private Base32(){}

    /**
     *
     * @param string sur lequel est réalisé le test de validité
     * @return si les caractères appartiennent tous à l'alphabet
     */
    public static boolean isValid(String string){
        if (string != null){
            for (char character : string.toCharArray()){
                if (!ALPHABET.contains(STR."\{character}")){
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    /**
     *
     * @param bitString un mot en bits
     * @return la valeur encodée de bitString selon l'alphabet
     */
    public static String encodeBits5(int bitString ){
        if (bitString<0 || bitString>=32)
            throw new IllegalArgumentException();
        int index = 0;
        for (int i = 4; i>=0;--i){
            index += (bitString & 1<<i);
        }
        return STR."\{ALPHABET.charAt(index)}";
    }

    /**
     *
     * @param bitString un mot en bits
     * @return la valeur encodée de bitString selon l'alphabet
     */
    public static String encodeBits10(int bitString){
        return STR."\{encodeBits5(bitString>>5)
                + encodeBits5(bitString & ((1<<5)-1))}";
    }

    /**
     *
     * @param string le mot à décoder
     * @return la valeur décodée de string selon l'alphabet
     */
    public static int decode (String string){
        Preconditions.checkArgument(canBeDecoded(string));
        if (string.length()==1)
            return ALPHABET.indexOf(string);
        else
            return ALPHABET.indexOf(string.charAt(0)) << 5 | ALPHABET.indexOf(string.charAt(1));
    }
    public static boolean canBeDecoded(String string){
        return isValid(string) && (string.length()==1||string.length()==2);
    }
}
