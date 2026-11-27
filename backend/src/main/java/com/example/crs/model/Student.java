package com.example.crs.model;

public class Student {
    private String studentId;
    private String password;
    private String name;
    private String email;
    private String role = "student";

    // Jackson needs the no-arg constructor and getters/setters to map the JSON body
    public Student() {}

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
