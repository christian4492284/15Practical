import java.io.*;
import java.util.*;

public class Anagrams {

    private static Map<String, Integer> wordCount = new HashMap<>();
    private static Map<String, List<String>> anagramsGroups = new HashMap<>();

    //This cleans each individual word
    public static String cleanWord(String word){
        String cleaned = word.trim();

        //remove leading punctuation/ numbers
        cleaned = cleaned.replaceAll("^[0-9(,.;:_.!?\\-\\[\\]]+", "");
        // Remove trailing punctuation/numbers
        cleaned = cleaned.replaceAll("[0-9(,.;:_.!?\\-\\[\\]]+$", "");
        // Remove any remaining punctuation (keep apostrophes)
        cleaned = cleaned.replaceAll("[^a-zA-Z']", "");
        //Convert to lowercase
        return cleaned.toLowerCase();

    }

    public static String createSignature(String word) {
        char [] chars = word.toCharArray();
        Arrays.sort(chars);
        return new String(chars);
    }
}
