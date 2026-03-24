

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

// Basic description:
// Saves dog's current mood and health value.

public class DogStatus {
    private static final String FILE_NAME = "dogStatus.json";
    private static final String ROOT_KEY = "DOG";
    private static final String HEARTS_KEY = "hearts";
    private static final int MAX_HEARTS = 5;
    private static final int MIN_HEARTS = 0;
    private static final int DEFAULT_HEARTS = MAX_HEARTS;

    private static JSONObject loadRoot() {
        JSONParser parser = new JSONParser();
        JSONObject root;

        try (FileReader reader = new FileReader(new File(FILE_NAME))) {
            root = (JSONObject) parser.parse(reader);
        } catch (IOException | ParseException e) {

            root = new JSONObject();
        }
        if (!root.containsKey(ROOT_KEY) || !(root.get(ROOT_KEY) instanceof JSONObject)) {
            JSONObject dog = new JSONObject();
            dog.put(HEARTS_KEY, (long) DEFAULT_HEARTS);
            root.put(ROOT_KEY, dog);
            saveRoot(root);
        }
        return root;
    }


    private static void saveRoot(JSONObject root) {
        try (FileWriter writer = new FileWriter(new File(FILE_NAME))) {
            writer.write(root.toJSONString());
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private static int readHearts(JSONObject root) { 
        JSONObject dog = (JSONObject) root.get(ROOT_KEY);
        if (dog == null) {
            dog.put(HEARTS_KEY, (long) DEFAULT_HEARTS);
            root.put(ROOT_KEY, dog);
            saveRoot(root);
            return DEFAULT_HEARTS;
        }
        Object num = dog.get(HEARTS_KEY);
        if (num == null) {
            dog.put(HEARTS_KEY, (long) DEFAULT_HEARTS);
            saveRoot(root);
            return DEFAULT_HEARTS;
        }
        return ((Long) num).intValue();
    }
    private static void writeHearts(JSONObject root, int hearts) {
        if (hearts < MIN_HEARTS) hearts = MIN_HEARTS;
        if (hearts > MAX_HEARTS) hearts = MAX_HEARTS;
        JSONObject dog = (JSONObject) root.get(ROOT_KEY);
        if (dog == null) {
            dog = new JSONObject();
            root.put(ROOT_KEY, dog);
        }
        dog.put(HEARTS_KEY, (long) hearts);
        saveRoot(root);
    }
    public static int getHearts() {
        JSONObject root = loadRoot();
        return readHearts(root);
    }
    public static int addHeart() {        
        JSONObject root = loadRoot();
        int hearts = readHearts(root);
        hearts++;
        writeHearts(root, hearts);
        return hearts;
    }
    public static int loseHeart() {
        JSONObject root = loadRoot();
        int hearts = readHearts(root);
        hearts--;
        writeHearts(root, hearts);
        return hearts;
    }
    public static String getHeartBar() { // returns current value of hearts left for the dog to any script that calls for this function.
        int hearts = getHearts();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hearts; i++) {
            sb.append("♥");
        }
        for (int i = hearts; i < MAX_HEARTS; i++) {
            sb.append("♡");
        }
        return sb.toString();
    }
    public static String getMood() { // returns current mood of the dog to any script that calls for it.
        int hearts = getHearts();
        if (hearts <= 1) {
            return "Horrible";
        } else if (hearts == 2) {
            return "Bad";
        } else if (hearts == 3){
            return "Fine";
        } else if (hearts == 4){
            return "Good";
        }else {
            return "Healthy";
        }
    }
}

