import java.io.*;
import java.util.Scanner;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class dataEditor {
    File file = new File("data.json");

    JSONObject obj = new JSONObject();
    JSONObject datesList = new JSONObject();

    dataEditor() {
        if (!file.exists()) {
            System.out.println("data.json not found. Creating a new one...");
            obj.put("DATES", new JSONObject());
            updateTheFile();
        } else {
            System.out.println("data.json found. Loading...");
            loadExisting();
        }
    }

    dataEditor(String date, String type, String thing1, String thing2, String thing3){
        loadExisting();
        if (type.equals("addDate")){
            System.out.println("Adding date: " + date);
            datesList.put(date, null);
            updateTheFile();
        }
        if (type.equals("removeDate")){
            if (datesList.containsKey(date)) {
                datesList.remove(date);
                System.out.println("deleted");
            }
            updateTheFile();
        } 
        if (type.equals("addCourse")){
            System.out.println("Adding Course: " + thing1);
            if (datesList.containsKey(date)) {
                JSONArray courseList = (JSONArray) datesList.get(date);
                if (courseList == null) {
                    courseList = new JSONArray();
                }
                JSONObject courseAdd = new JSONObject();
                courseAdd.put(thing1 , null);

                courseList.add(courseAdd);
                datesList.put(date, courseList);
            } else {
                System.out.println("No date found!");
            }
        }
        if (type.equals("removeCourse")){
            System.out.println("Removing: " + thing1);
            if (datesList.containsKey(date)){
                System.out.println("Date found.");

                JSONArray courseList = (JSONArray) datesList.get(date);
                if (courseList == null) {
                    courseList = new JSONArray();
                }
                JSONObject toRemove = null;
                for (Object o : courseList) {
                    JSONObject courseObj = (JSONObject) o;
                    if (courseObj.containsKey(thing1)) {
                        toRemove = courseObj;
                        break;
                    }
                }

                if (toRemove != null) {
                    courseList.remove(toRemove);
                    System.out.println("Removed course: " + thing1);
                } else {
                    System.out.println("Course not found: " + thing1);
                }

                datesList.put(date, courseList);
            } else {
                System.out.println("Date not found in list.");
            }
        }
        if (type.equals("addAssignment")) {
            if (datesList.containsKey(date)) {
                JSONArray courseList = (JSONArray) datesList.get(date);

                for (Object o : courseList) {
                    JSONObject courseObj = (JSONObject) o;

                    if (courseObj.containsKey(thing1)) {
                        JSONObject assignments = (JSONObject) courseObj.get(thing1);

                        if (assignments == null) {
                            assignments = new JSONObject();
                            courseObj.put(thing1, assignments); // ✅ PUT BACK
                        }

                        assignments.put(thing2, thing3);
                        break;
                    }
                }
            }
        }
        if (type.equals("addAssignmentType")) {
            if (datesList.containsKey(date)) {
                JSONArray courseList = (JSONArray) datesList.get(date);

                for (Object o : courseList) {
                    JSONObject courseObj = (JSONObject) o;

                    if (courseObj.containsKey(thing1)) {
                        JSONObject assignments = (JSONObject) courseObj.get(thing1);
                        assignments.put("Assignment Type", thing3);
                        // assignments.put("Status", false);
                        break;
                    }
                }
            }
        }
        obj.put("DATES", datesList);
        updateTheFile();
    }

    public void loadExisting(){
        try {
            JSONParser parser = new JSONParser();
            obj = (JSONObject) parser.parse(new FileReader(file));

            datesList = (JSONObject) obj.get("DATES");
            if (datesList == null) {
                datesList = new JSONObject();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public boolean checkDateExists(String date) {
        loadExisting();
        return datesList.containsKey(date);
    }   
    public JSONArray getDataForDate(String date) {
        loadExisting(); 
        if (!datesList.containsKey(date)) {
            return null;
        }
        Object data = datesList.get(date);
        if (data == null) {
            return new JSONArray(); 
        }
        return (JSONArray) data;
    }
    public void updateTheFile(){
        try (FileWriter writer = new FileWriter("data.json")) {
            writer.write(obj.toJSONString());
            writer.flush();
        } 
        catch(IOException e) {
            e.printStackTrace();
        }
    }
    public JSONObject getCourse(JSONArray courses, String courseName) {
        for (Object o : courses) {
            JSONObject courseObj = (JSONObject) o;

            if (courseObj.containsKey(courseName)) {
                return (JSONObject) courseObj.get(courseName);
            }
        }
        return null; // course not found
    }
    public java.util.List<String> getAllDates() {
        loadExisting();
        java.util.List<String> dates = new java.util.ArrayList<>();
        for (Object key : datesList.keySet()) {
            dates.add((String) key);
        }

        return dates;
    }
    
}
