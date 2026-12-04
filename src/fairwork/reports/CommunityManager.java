/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fairwork.reports;
import java.util.ArrayList;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * 
 * @author Ritika Mahajan
 * 
 */
public class CommunityManager {
    //encapsulation
    private ArrayList<CommunityPost> posts;
    private int nextPostId;
    private int nextCommentId;
    private static final String STORAGE_FILE = "community_posts.txt";
    
    //constructor
    public CommunityManager() {
        posts = new ArrayList<>();
        nextPostId = 1;
        nextCommentId = 1;
    }
    
    public int generatePostId(){
        return nextPostId++;
    }
    
    //adding and displaying posts
    public void addPost(CommunityPost post){
        if(post != null){
            posts.add(post);
        }   
    }
    //DISPLAY ALL
    public ArrayList<CommunityPost> getAllPosts() {
        return posts;
    }
    
    //FILTER BY CATEGORY
    public ArrayList<CommunityPost> filterByCategory(String category){
        ArrayList<CommunityPost> results = new ArrayList<>();
        for (CommunityPost p: posts){
            if (category.equalsIgnoreCase("All") || p.getCategory().equalsIgnoreCase(category)){
                results.add(p);
            }
        }
        return results;
    }
    
    //SEARCH THE POSTS
    public ArrayList<CommunityPost> searchPosts(String keyword){
        ArrayList<CommunityPost> results = new ArrayList<>();
        String term = keyword.trim().toLowerCase();
        for (CommunityPost p: posts){
            if(p.getTitle().toLowerCase().contains(term) || p.getCategory().toLowerCase().contains(term) || p.getDetails().toLowerCase().contains(term)){
                results.add(p);
            }
        }
        return results;
    }
    
    //DELETE POSTS
    public boolean deletePostById(int postId){
        for(int i=0; i<posts.size(); i++){
            if(posts.get(i).getPostId() == postId){
                posts.remove(i);
                return true;
            }
        
        }
        return false;
    }
    
    //LIKING
    public boolean likePostById(int postId){
        for(CommunityPost p: posts){
            if(p.getPostId() == postId){
                p.addLike();
                return true;
            }
        }
        return false;
    }
    
    //COMMENTING
    public boolean addCommentToPost(int postId, String text, boolean isAnonymous){
        for(CommunityPost p: posts){
            if(p.getPostId() == postId){
                Comment c = new Comment(nextCommentId++, text,isAnonymous);
                p.addComment(c);
                return true;
            }
        }
        return false;
    }
    
    //cleaning & formatting text input
    private String cleanText(String text){
    if (text == null) {
        return "";
    }
    return text.replace("\r\n", " ").replace("\n", " ").replace("|", "/");
    }
    
    //using bufferwriter to save the posts & their comments to .txt file
    public void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(STORAGE_FILE))) {
            writer.write("META|" + nextPostId + "|" + nextCommentId);
            writer.newLine();

            for (CommunityPost p : posts) {
                if (p instanceof ViolationReport) {
                    ViolationReport v = (ViolationReport) p;
                    writer.write("VIOLATION|"
                            + v.getPostId() + "|"
                            + cleanText(v.getCategory()) + "|"
                            + cleanText(v.getIncidentDate()) + "|"
                            + cleanText(v.getTitle()) + "|"
                            + cleanText(v.getDescription()) + "|"
                            + v.isAnonymous() + "|"
                            + v.getLikes());
                    writer.newLine();
                } else if (p instanceof SolutionSuggestion) {
                    SolutionSuggestion s = (SolutionSuggestion) p;
                    writer.write("SOLUTION|"
                            + s.getPostId() + "|"
                            + cleanText(s.getCategory()) + "|"
                            + cleanText(s.getTitle()) + "|"
                            + cleanText(s.getDescription()) + "|"
                            + cleanText(s.getProblemStatement()) + "|"
                            + cleanText(s.getProposedSolution()) + "|"
                            + s.isAnonymous() + "|"
                            + s.getLikes());
                    writer.newLine();
                }

                for (Comment c : p.getComments()) {
                    writer.write("COMMENT|"
                            + c.getCommentId() + "|"
                            + c.isAnonymous() + "|"
                            + cleanText(c.getText()));
                    writer.newLine();
                }
            }
        } catch (IOException ex) {
            System.out.println("Error saving posts file: " + ex.getMessage());
        }
    }
    
    //function for loading posts & their comments form the .txt file
    public void loadFromFile() {
        File file = new File(STORAGE_FILE);
        if (!file.exists()) {
            return;
        }

        posts.clear();
        CommunityPost currentPost = null;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 0) {
                    continue;
                }

                if ("META".equals(parts[0]) && parts.length >= 3) {
                    nextPostId = Integer.parseInt(parts[1]);
                    nextCommentId = Integer.parseInt(parts[2]);
                } else if ("VIOLATION".equals(parts[0]) && parts.length >= 8) {
                    int id = Integer.parseInt(parts[1]);
                    String category = parts[2];
                    String date = parts[3];
                    String title = parts[4];
                    String desc = parts[5];
                    boolean anon = Boolean.parseBoolean(parts[6]);
                    int likes = Integer.parseInt(parts[7]);

                    ViolationReport v = new ViolationReport(id, title, desc, category, anon, date);
                    v.setLikes(likes);
                    posts.add(v);
                    currentPost = v;
                } else if ("SOLUTION".equals(parts[0]) && parts.length >= 9) {
                    int id = Integer.parseInt(parts[1]);
                    String category = parts[2];
                    String title = parts[3];
                    String desc = parts[4];
                    String problem = parts[5];
                    String solution = parts[6];
                    boolean anon = Boolean.parseBoolean(parts[7]);
                    int likes = Integer.parseInt(parts[8]);

                    SolutionSuggestion s = new SolutionSuggestion(id, title, desc, category, anon, problem, solution);
                    s.setLikes(likes);
                    posts.add(s);
                    currentPost = s;
                } else if ("COMMENT".equals(parts[0]) && parts.length >= 4 && currentPost != null) {
                    int commentId = Integer.parseInt(parts[1]);
                    boolean anon = Boolean.parseBoolean(parts[2]);
                    String text = parts[3];
                    currentPost.addComment(new Comment(commentId, text, anon));
                }
            }
        } catch (IOException | NumberFormatException ex) {
            System.out.println("Error loading posts file: " + ex.getMessage());
        }
    }
}
