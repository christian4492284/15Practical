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

    public static void readAndCountWords(String filname) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filename), "ISO-8859-1"))){

            String line;
            while((line = reader.readLine()) != null){
                //split line into words
                String[] words = line.split("\\s+");

                for (String w : words){
                    //clean each word
                    String cleaned = cleanWord(w);
                    if (!cleaned.isEmpty()){
                        //count word frequency
                        wordCount.put(cleaned, wordCount.getOrDefault(cleaned, 0) + 1);
                    }
                }
            }
        }catch (IOException e){
            System.out.println("Error reading file: " + e.getMessage());
        }
    }
//  Build anagram groups
    public static void buildAnagramGroups(){
        for (String word : wordCount.keySet()) {
            String signature = createSignature(word);
            anagramsGroups.computeIfAbsent(signature, k -> new ArrayList<>()).add(word);
        }

    }
    //creted the get true anagram that filter groups to only those with >1 unique word
    public static Map<String, List<String>> getTrueAnagrams(){
        Map<String, List<String>> trueAnagrams = new HashMap<>();

        for (Map.Entry<String, List<String>> entry : anagramsGroups.entrySet()){
            List<String> words = entry.getValue();
            //remove duplicates
            Set<String> uniqueWords = new HashSet<>(words);

            if (uniqueWords.size() > 1){
                List<String> sortedWords = new ArrayList<>(uniqueWords);
                Collections.sort(sortedWords);
                trueAnagrams.put(entry.getKey(), sortedWords);
            }
        }

        return trueAnagrams;


    }

}
