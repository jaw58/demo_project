package com.example.crs.controller;
import com.example.crs.model.Student; // import Student
import com.example.crs.model.StudentLoginRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@CrossOrigin(origins = "http://localhost:5173") // Stay consistent with CourseController for Vue
@RestController
@RequestMapping("/api")
public class StudentController {

    // Task 1: Simulate "in-memory" Student "Database"
    private static final Map<String, Student> studentDatabase = new ConcurrentHashMap<>();

    // generate a test account
    static {
        Student defaultStudent = new Student();
        defaultStudent.setStudentId("1001");
        defaultStudent.setPassword("123456");
        defaultStudent.setName("Test Student");
        defaultStudent.setEmail("test@school.edu");
        studentDatabase.put("1001", defaultStudent);
    }

    // ============================================================
    // QUIZ 2 (1.2): Login endpoint with role support
    // POST /api/login
    // Request body (StudentLoginRequest): { userId, password, role }
    // role is "STUDENT" or "FACULTY"
    // Success -> 200 with status, userId, role (and name for students)
    // Failure -> 401 with status and message
    // ============================================================
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody StudentLoginRequest loginRequest) {

        // Read the values sent by the frontend login form
        String password = loginRequest.getPassword();
        String userId = loginRequest.getUserId();
        String role = loginRequest.getRole(); // "STUDENT" or "FACULTY"

        // One response map, used for both success and error replies
        Map<String, Object> response = new HashMap<>();

        // ---------- 1. Faculty login ----------
        // Faculty is a hardcoded test account for Quiz 2 (no database)
        // ID: faculty1, Password: 123, Role: FACULTY
        if ("FACULTY".equals(role)) {
            if ("faculty1".equals(userId) && "123".equals(password)) {
                // Correct faculty credentials -> 200 OK
                response.put("status", "success");
                response.put("userId", userId);
                response.put("role", "FACULTY");
                return ResponseEntity.ok(response);
            } else {
                // Wrong faculty ID or password -> 401 Unauthorized
                response.put("status", "error");
                response.put("message", "Invalid Faculty credentials.");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        }

        // ---------- 2. Student login ----------
        // Existing student logic, modified to use userId from StudentLoginRequest
        // Look up the student in the in-memory database
        // (the null check stops ConcurrentHashMap from crashing on get(null))
        Student student = (userId != null) ? studentDatabase.get(userId) : null;

        // Student found and password matches -> 200 OK
        if (student != null && student.getPassword().equals(password)) {
            response.put("status", "success");
            response.put("userId", userId);
            response.put("name", student.getName());
            response.put("role", "STUDENT");
            return ResponseEntity.ok(response);
        }

        // ---------- 3. Invalid student login ----------
        // Student not found or wrong password -> 401 Unauthorized
        response.put("status", "error");
        response.put("message", "Invalid Student ID or Password");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    // Task 2: Registration endpoint
    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(@RequestBody Student newStudent) {
        // validate required fields -> 400
        if (newStudent.getStudentId() == null || newStudent.getStudentId().trim().isEmpty() ||
            newStudent.getPassword() == null || newStudent.getPassword().trim().isEmpty()) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Student ID and Password cannot be empty.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }

        // 1 and 2. ID already exists -> 409 Conflict
        if (studentDatabase.containsKey(newStudent.getStudentId())) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Registration failed: Student ID already exists.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
        }

        // 3. unique ID -> save to the map
        studentDatabase.put(newStudent.getStudentId(), newStudent);

        // 4. 201 Created
        Map<String, String> successResponse = new HashMap<>();
        successResponse.put("message", "Registration successful!");
        return ResponseEntity.status(HttpStatus.CREATED).body(successResponse);
    }

    // MIDTERM: Remove endpoint, DELETE /api/students/{studentId}
    // The password is sent in the request body and must match the stored one.
    @DeleteMapping("/students/{studentId}")
    public ResponseEntity<?> removeStudent(@PathVariable("studentId") String studentId,
                                           @RequestBody Map<String, String> removeRequest) {
        String password = removeRequest.get("password");

        // 1. password must not be empty -> 400
        if (password == null || password.trim().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Password cannot be empty.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }

        // 2. student must exist -> 404
        Student student = studentDatabase.get(studentId);
        if (student == null) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Student ID not found.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        // 3. password must match -> 401
        if (!student.getPassword().equals(password)) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Invalid Student ID or Password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        // 4. remove from the map -> 200
        studentDatabase.remove(studentId);
        Map<String, String> success = new HashMap<>();
        success.put("message", "Student removed successfully.");
        return ResponseEntity.ok(success);
    }
}
