package ch.epfl.chacun;/*
 *	Author:      Jeanne
 *	Date:        08/05/2024
 */

public class Base32 {

    public static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

    private Base32(){}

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

    public static String encodeBits5(int bitString ){
        if (bitString<0 || bitString>=32)
            throw new IllegalArgumentException();
        int index = 0;
        for (int i = 4; i>=0;--i){
            index += (bitString & 1<<i);
        }
        return STR."\{ALPHABET.charAt(index)}";
    }

    public static String encodeBits10(int bitString){
        return STR."\{encodeBits5(bitString>>5)+encodeBits5(bitString & ((1<<5)-1))}";
    }

    public static int decode (String string){
        if (isValid(string) && (string.length()==1||string.length()==2)) {
            if (string.length()==1)
                return ALPHABET.indexOf(string);
            else
                return ALPHABET.indexOf(string.charAt(0)) << 5 | ALPHABET.indexOf(string.charAt(1));
        }
        throw new IllegalArgumentException();
    }

}
