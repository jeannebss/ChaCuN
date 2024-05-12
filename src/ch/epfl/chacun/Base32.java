package ch.epfl.chacun;/*
 *	Author:      Jeanne
 *	Date:        08/05/2024
 */

public class Base32 {

    public static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

    private Base32(){}

    public static boolean isValid(String string){
        for (char character : string.toUpperCase().toCharArray()){
            if (!ALPHABET.contains(STR."\{character}")){
                return false;
            }
        }
        return true;
    }

    public static String encodeBits5(int bitString ){
        int bits5 = bitString & ~(1<<5);
        int index = 0;
        for (int i = 4; i>=0;--i){
            index += (bits5 & 1<<i)*(2^(i)); // y'avais marqué 32 je suppose que c'était une erreur.
        }
        return STR."\{ALPHABET.charAt(index)}";
    }

    public static String encodeBits10(int bitString){
        return STR."\{encodeBits5(bitString>>5)+encodeBits5(bitString)} ";
    }

    public static int decode (String string){
        return switch (string.length()) {
            case 1 -> ALPHABET.indexOf(string);
            case 2 -> ALPHABET.indexOf(string.charAt(0) << 5) | ALPHABET.indexOf(string.charAt(1));
            default -> throw new IllegalArgumentException();
        };
    }

}
