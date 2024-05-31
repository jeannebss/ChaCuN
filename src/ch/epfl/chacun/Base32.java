package ch.epfl.chacun;

/** Final class that encodes and decodes values in base 32
 *
 * @author Jeanne
 * @author Guillaume
 *
 */
public final class Base32 {

    // Alphabet used for encoding and decoding
    public static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

    // Correct length of the code for the place tile case
    public static final int CODE_LENGTH_CASE_PLACE_TILE = 2;
    public static final int CODE_LENGTH_CASE_OCCUPYTILE_OR_UNOCCUPY = 1 ;

    // Shift value used for encoding and decoding
    private static final int SCHIFT_BY_5 = 5;


    // Private constructor to prevent instantiation
    private Base32(){}

    /** Checks if a string is valid
     *
     * @param string the string to check
     * @return true if the alphabet contains all the characters of the string, false otherwise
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

    /** Encodes a 5bits value in base 32
     *
     * @param bitString a 5bits value
     * @return the corresponding value in base 32
     */
    public static String encodeBits5(int bitString ){
        Preconditions.checkArgument(bitString >= 0 && bitString < Integer.SIZE);
        int index = 0;
        for (int i = 4; i >= 0; --i){
            index += (bitString & (1 << i));
        }
        return STR."\{ALPHABET.charAt(index)}";
    }

    /** Encodes a 10bits value in base 32
     *
     * @param bitString a 10bits value
     * @return the corresponding value in base 32
     */
    public static String encodeBits10(int bitString){
        return STR."\{encodeBits5(bitString >> SCHIFT_BY_5)
                + encodeBits5(bitString & ((1 << SCHIFT_BY_5) - 1))}";
    }

    /** Decodes a value in base 32
     *
     * @param string the value to decode
     * @return the decoded value
     */
    public static int decode (String string){
        Preconditions.checkArgument(canBeDecoded(string));
        if (string.length() == CODE_LENGTH_CASE_OCCUPYTILE_OR_UNOCCUPY)
            return ALPHABET.indexOf(string);
        else
            return ALPHABET.indexOf(string.charAt(0)) << SCHIFT_BY_5 | ALPHABET.indexOf(string.charAt(1));
    }

    /** Checks if a string can be decoded
     * meaning if it is valid and has a length of 1 or 2
     * Static method that can be used by other classes
     *
     * @param string the string to check
     * @return true if the string is valid and has a length of 1 or 2, false otherwise
     */
    public static boolean canBeDecoded(String string){
        return isValid(string) && (string.length() == CODE_LENGTH_CASE_OCCUPYTILE_OR_UNOCCUPY || string.length() == CODE_LENGTH_CASE_PLACE_TILE);
    }
}