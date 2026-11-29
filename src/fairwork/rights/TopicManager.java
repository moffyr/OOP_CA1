package fairwork.rights;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * keeps all the rights topics in a list and saves them to a file.
 * @author Salma Hussein
 */
 
public class TopicManager {

    private ArrayList<RightsTopic> topics;
    private String fileName = "topics.txt";

    public TopicManager() {
        topics = new ArrayList<>();
        loadFromFile();   // get the saved topics when the app opens
    }

    // adds a topic then saves
    public void addTopic(RightsTopic t) {
        topics.add(t);
        saveToFile();
    }

    // shows all the topics
    public String displayTopics() {
        String result = "";
        for (RightsTopic t : topics) {
            result = result + t.toString() + "\n\n";
        }
        return result;
    }

    // finds topics with the word in the title
    public ArrayList<RightsTopic> searchTopic(String keyword) {
        ArrayList<RightsTopic> found = new ArrayList<>();
        for (RightsTopic t : topics) {
            if (t.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                found.add(t);
            }
        }
        return found;
    }

    // removes a topic by its title
       public boolean deleteTopic(String title) {
        for (int i = 0; i < topics.size(); i++) {
            if (topics.get(i).getTitle().equalsIgnoreCase(title)) {
                topics.remove(i);
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public ArrayList<RightsTopic> getTopics() {
        return topics;
    }

    // saves all topics to the file
    public void saveToFile() {
        try (PrintWriter out = new PrintWriter(new FileWriter(fileName))) {
            for (RightsTopic t : topics) {
                out.println(t.getCategory() + "|" + t.getTitle() + "|" + t.getExplanation());
            }
        } catch (IOException e) {
            System.out.println("Could not save topics: " + e.getMessage());
        }
    }

    // reads the topics back from the file
    public void loadFromFile() {
        try (BufferedReader in = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = in.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    String category = parts[0];
                    String title = parts[1];
                    String explanation = parts[2];
                    if (category.equals("Pay")) {
                        topics.add(new PayTopic(title, explanation));
                    } else if (category.equals("Safety")) {
                        topics.add(new SafetyTopic(title, explanation));
                    } else {
                        topics.add(new LeaveTopic(title, explanation));
                    }
                }
            }
        } catch (IOException e) {
                       // no file yet the first time so nothing to load 
        }
    }
}