import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class FirebaseService {

    // The Firebase Realtime Database URL
    private static final String FIREBASE_URL = "https://employee-management-syst-e0c7d-default-rtdb.asia-southeast1.firebasedatabase.app/";

    /**
     * Connects to Firebase and adds a new Employee
     */
    public static boolean addEmployee(Employee emp) {
        try {
            URL url = new URL(FIREBASE_URL + "employees/" + emp.getId() + ".json");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("PUT");
            conn.setRequestProperty("Content-Type", "application/json; utf-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);

            // Construct simple JSON string manually for this example
            String json = String.format(
                "{\"id\":\"%s\",\"name\":\"%s\",\"fatherName\":\"%s\",\"motherName\":\"%s\"," +
                "\"phone\":\"%s\",\"email\":\"%s\",\"address\":\"%s\",\"dob\":\"%s\"," +
                "\"gender\":\"%s\",\"department\":\"%s\",\"designation\":\"%s\"," +
                "\"salary\":\"%s\",\"joiningDate\":\"%s\"}",
                escapeJson(emp.getId()), escapeJson(emp.getName()), escapeJson(emp.getFatherName()), escapeJson(emp.getMotherName()),
                escapeJson(emp.getPhone()), escapeJson(emp.getEmail()), escapeJson(emp.getAddress()), escapeJson(emp.getDob()),
                escapeJson(emp.getGender()), escapeJson(emp.getDepartment()), escapeJson(emp.getDesignation()),
                escapeJson(emp.getSalary()), escapeJson(emp.getJoiningDate())
            );

            try(OutputStream os = conn.getOutputStream()) {
                byte[] input = json.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            int code = conn.getResponseCode();
            return code >= 200 && code < 300;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Connects to Firebase and retrieves an employee by ID
     */
    public static String getEmployeeJsonById(String id) {
        try {
            URL url = new URL(FIREBASE_URL + "employees/" + id + ".json");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            if (conn.getResponseCode() != 200) {
                return null;
            }

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"));
            StringBuilder response = new StringBuilder();
            String responseLine = null;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }

            return response.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Connects to Firebase and deletes an employee by ID
     */
    public static boolean deleteEmployee(String id) {
        try {
            URL url = new URL(FIREBASE_URL + "employees/" + id + ".json");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");
            conn.setRequestProperty("Accept", "application/json");

            int code = conn.getResponseCode();
            return code >= 200 && code < 300;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Connects to Firebase Authentication to verify email and password
     */
    public static String loginUser(String email, String password, String apiKey) {
        try {
            String authUrl = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + apiKey;
            URL url = new URL(authUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; utf-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);

            String json = String.format("{\"email\":\"%s\",\"password\":\"%s\",\"returnSecureToken\":true}", escapeJson(email), escapeJson(password));

            try(OutputStream os = conn.getOutputStream()) {
                byte[] input = json.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            if (conn.getResponseCode() == 200) {
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"));
                StringBuilder response = new StringBuilder();
                String responseLine = null;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                // Return the full JSON response containing idToken
                return response.toString(); 
            } else {
                return null; // Login failed
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Helper method to safely escape JSON strings
    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
