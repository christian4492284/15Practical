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

    public static void readAndCountWords(String filename) {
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
    public static void writeAnagramsFIle(Map<String, List<String>> trueAnagrams){

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("anagrams"))) {
            for (Map.Entry<String, List<String>> entry : trueAnagrams.entrySet()) {
                List<String> sortedWords = entry.getValue();

                // Write original order
                String anagramlist = String.join(" ", sortedWords);
                writer.write(anagramlist + " \\\\\n");

                // Generate and write rotations
                for (int i = 1; i < sortedWords.size(); i++) {
                    List<String> rotated = new ArrayList<>();

                    for (int j = i; j < sortedWords.size(); j++) rotated.add(sortedWords.get(j));
                    for (int j = 0; j < i; j++) rotated.add(sortedWords.get(j));
                    writer.write(String.join(" ", rotated) + " \\\\\n");
                }
            }
        } catch (IOException e) {
            System.out.println("Error writing anagrams file: " + e.getMessage());
        }
    }

    //generate latex output
    public static void createLatexOutput(){
        try {
            // Read the anagrams file
            List<String> lines = new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(new FileReader("anagrams"))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            }

            // Sort lines alphabetically
            Collections.sort(lines);

            // Create latex directory
            new File("latex").mkdir();

            // Write LaTeX file with letter headings
            try (BufferedWriter writer = new BufferedWriter(new FileWriter("latex/theAnagrams.tex"))) {
                char currentLetter = ' ';

                for (String lemma : lines) {
                    if (!lemma.isEmpty()) {
                        char initial = lemma.charAt(0);

                        // Add section heading when letter changes
                        if (initial != currentLetter) {
                            currentLetter = initial;
                            writer.write("\n\\vspace{14pt}\n");
                            writer.write("\\noindent\\textbf{\\Large " +
                                    Character.toUpperCase(initial) + "}\\\\*[+12pt]\n");
                        }
                        writer.write(lemma + "\n");
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error creating LaTeX: " + e.getMessage());
        }
    }

    //clean up temp files
    public static void cleanupTempFiles(){
        File anaggramsFile = new File("anagrams");
        if (anaggramsFile.exists()) {
            anaggramsFile.delete();
        }
    }

    private static void generatePdf() {
        try {
            System.out.println("Generating PDF...");
            Process process = Runtime.getRuntime().exec("pdflatex -output-directory=latex latex/theAnagrams.tex");
            process.waitFor();
            System.out.println("PDF created: latex/theAnagrams.pdf");
        } catch (Exception e) {
            System.out.println("Could not generate PDF: " + e.getMessage());
            System.out.println("LaTeX file is still available at latex/theAnagrams.tex");
        }
    }

    //main method
    public static void main(String[] args){
        String filename = "joyce1922_ulysses-1.text";
        if (args.length == 1){
            filename = args[0];
        }

        File file = new File(filename);
        if (!file.exists()){
            System.out.println("Error: File '" + filename + "' not found!");
            return;
        }

        System.out.println("Processing file: " + filename);

        //read and count words
        readAndCountWords(filename);

        //build anagram groups
        buildAnagramGroups();

        //get true anagrams
        Map<String, List <String>> trueAnagrams = getTrueAnagrams();

        //Write anagrams file with rotations
        writeAnagramsFIle(trueAnagrams);

        //Generate LaTeX output
        createLatexOutput();
// trt to create pdf
        generatePdf();

        //Clean up temporary files
        cleanupTempFiles();

        System.out.println("Anagram file successfully created");

    }

}
