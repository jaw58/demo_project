package com.example.crs.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.crs.model.Course;
import com.example.crs.model.CourseRepository;
import com.example.crs.model.EnrollmentRequest;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api")
public class CourseController {

    @Autowired
    CourseRepository courseRepository;
    
    private static final Map<String, List<Long>> enrollments = new ConcurrentHashMap<>();

    @GetMapping("/")
    public String home() {
        return "API is working";
    }

    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getAllCourses(@RequestParam(required = false) String title) {
        try {
            List<Course> courses = new ArrayList<Course>();
            if (title == null)
                courseRepository.findAll().forEach(courses::add);
            else
                courseRepository.findByTitleContaining(title).forEach(courses::add);
            if (courses.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(courses, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @GetMapping("/enrollments")
    public ResponseEntity<?> getEnrolledCourses(@RequestParam String studentId) {
        // Return matching enrollments or course details for the given studentId
    	List<Long> courseIds = enrollments.getOrDefault(studentId, new ArrayList<>()); 
    	List<Course> courses = new ArrayList<>();
    	for (Long id : courseIds) {
    		courseRepository.findById(id).ifPresent(courses::add); // skip deleted courses basically
    		
    	}
    		
        // ADD your code here

        return ResponseEntity.ok(courses);
    } 


    @GetMapping("/courses/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable("id") long id) {
        Optional<Course> courseData = courseRepository.findById(id);
        if (courseData.isPresent()) {
            return new ResponseEntity<>(courseData.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/courses")
    public ResponseEntity<Course> addCourse(@RequestBody Course newCourse) {
        // QUIZ 2: using the JPA repository (H2 database)
        newCourse = courseRepository.save(new Course(newCourse.getCode(), newCourse.getTitle()));

        return ResponseEntity.status(HttpStatus.CREATED).body(newCourse);
    }
    
    @PostMapping("/enrollments")
    public ResponseEntity<?> enrollCourse(@RequestBody EnrollmentRequest request) {
    	Map<String, String> error = new HashMap<>();
        // Check if studentId and courseId are provided
    	if (request.getStudentId() == null || request.getStudentId().isBlank()
    			|| request.getCourseId() == null) {
    		error.put("message", "Student ID and Course ID are required.");
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    	}
        // Check if the course exists in your course list/repository
    	
    	if (!courseRepository.existsById(request.getCourseId())) {
    		error.put("message", "course not found.");
    		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    	}
        // ADD your code here
    	List<Long> studentCourses = enrollments.computeIfAbsent(request.getStudentId(), k -> new ArrayList<>());
    	if (studentCourses.contains(request.getCourseId())) {
    		error.put("message", "Student is already enrolled in this course.");
    		return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    	}
    	studentCourses.add(request.getCourseId());
        return ResponseEntity.status(HttpStatus.CREATED).body(request);
    }


    @PutMapping("/courses/{id}")
    public ResponseEntity<Course> updateCourse(@PathVariable("id") long id, @RequestBody Course course) {
        Optional<Course> courseData = courseRepository.findById(id);
        if (courseData.isPresent()) {
            Course _course = courseData.get();
            _course.setCode(course.getCode());
            _course.setTitle(course.getTitle());
            return new ResponseEntity<>(courseRepository.save(_course), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/courses/{id}")
    public ResponseEntity<HttpStatus> deleteCourse(@PathVariable("id") long id) {
        try {
            courseRepository.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/courses")
    public ResponseEntity<HttpStatus> deleteAllCourses() {
        try {
            courseRepository.deleteAll();
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}