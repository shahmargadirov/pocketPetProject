import java.io.FileReader;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class assignmentCheck {
    public String findNearestAssignmentDate() {
        try {
            JSONParser parser = new JSONParser();
            JSONObject obj = (JSONObject) parser.parse(new FileReader("data.json"));
            JSONObject datesObj = (JSONObject) obj.get("DATES");

            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-M-d");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

            LocalDate today = LocalDate.now();
            LocalDate closestDate = null;

            for (Object key : datesObj.keySet()) {
                LocalDate date = LocalDate.parse((String) key, dateFormatter);
                if (date.isBefore(today)) continue;

                if (closestDate == null || date.isBefore(closestDate)) {
                    closestDate = date;
                }
            }

            if (closestDate == null) {
                return "No upcoming assignments.";
            }

            String closestKey = closestDate.format(dateFormatter);
            JSONArray courses = (JSONArray) datesObj.get(closestKey);

            LocalTime earliestTime = null;
            String earliestCourse = null;
            String earliestAssignment = null;

            for (Object courseObjRaw : courses) {
                JSONObject courseObj = (JSONObject) courseObjRaw;
                String courseName = (String) courseObj.keySet().iterator().next();
                JSONObject assignments = (JSONObject) courseObj.get(courseName);

                if (assignments == null || assignments.isEmpty()) continue;

                for (Object a : assignments.keySet()) {
                    String assignmentName = (String) a;
                    String timeString = (String) assignments.get(a);

                    if (timeString == null) continue;

                    LocalTime time = LocalTime.parse(timeString, timeFormatter);

                    if (earliestTime == null || time.isBefore(earliestTime)) {
                        earliestTime = time;
                        earliestCourse = courseName;
                        earliestAssignment = assignmentName;
                    }
                }
            }

            if (earliestTime == null) {
                return "Date: " + closestDate +
                       "\nAll assignments on this day have no specified time.";
            }

            return "Date: " + closestDate +
                   "\nCourse: " + earliestCourse +
                   "\nAssignment: " + earliestAssignment +
                   "\nEarliest Due Time: " + earliestTime;

        } catch (Exception e) {
            e.printStackTrace();
            return "Error reading JSON.";
        }
    }
}
