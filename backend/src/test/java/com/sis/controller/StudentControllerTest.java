package com.sis.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sis.entity.Student;
import com.sis.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    public void setUp() {
        studentRepository.deleteAll();
    }

    @Test
    public void testCreateStudent() throws Exception {
        Student student = new Student();
        student.setRollNumber("STU001");
        student.setName("John Doe");
        student.setEmail("john@example.com");
        student.setPhone("9876543210");
        student.setAddress("123 Main St");
        student.setDateOfBirth("2000-01-15");

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rollNumber").value("STU001"))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john@example.com"));

        System.out.println("✅ testCreateStudent PASSED");
    }

    @Test
    public void testGetAllStudents() throws Exception {
        // Create test students
        Student student1 = new Student();
        student1.setRollNumber("STU001");
        student1.setName("John Doe");
        student1.setEmail("john@example.com");
        student1.setPhone("9876543210");
        student1.setAddress("123 Main St");
        studentRepository.save(student1);

        Student student2 = new Student();
        student2.setRollNumber("STU002");
        student2.setName("Jane Smith");
        student2.setEmail("jane@example.com");
        student2.setPhone("9876543211");
        student2.setAddress("456 Oak Ave");
        studentRepository.save(student2);

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("John Doe"))
                .andExpect(jsonPath("$[1].name").value("Jane Smith"));

        System.out.println("✅ testGetAllStudents PASSED");
    }

    @Test
    public void testGetStudentById() throws Exception {
        Student student = new Student();
        student.setRollNumber("STU001");
        student.setName("John Doe");
        student.setEmail("john@example.com");
        student.setPhone("9876543210");
        student.setAddress("123 Main St");
        Student savedStudent = studentRepository.save(student);

        mockMvc.perform(get("/api/students/" + savedStudent.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.rollNumber").value("STU001"));

        System.out.println("✅ testGetStudentById PASSED");
    }

    @Test
    public void testUpdateStudent() throws Exception {
        Student student = new Student();
        student.setRollNumber("STU001");
        student.setName("John Doe");
        student.setEmail("john@example.com");
        student.setPhone("9876543210");
        student.setAddress("123 Main St");
        Student savedStudent = studentRepository.save(student);

        Student updatedStudent = new Student();
        updatedStudent.setRollNumber("STU001");
        updatedStudent.setName("John Updated");
        updatedStudent.setEmail("john.updated@example.com");
        updatedStudent.setPhone("9876543210");
        updatedStudent.setAddress("789 Pine Rd");

        mockMvc.perform(put("/api/students/" + savedStudent.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedStudent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Updated"))
                .andExpect(jsonPath("$.email").value("john.updated@example.com"));

        System.out.println("✅ testUpdateStudent PASSED");
    }

    @Test
    public void testDeleteStudent() throws Exception {
        Student student = new Student();
        student.setRollNumber("STU001");
        student.setName("John Doe");
        student.setEmail("john@example.com");
        student.setPhone("9876543210");
        student.setAddress("123 Main St");
        Student savedStudent = studentRepository.save(student);

        mockMvc.perform(delete("/api/students/" + savedStudent.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/students/" + savedStudent.getId()))
                .andExpect(status().isNotFound());

        System.out.println("✅ testDeleteStudent PASSED");
    }

    @Test
    public void testGetNonExistentStudent() throws Exception {
        mockMvc.perform(get("/api/students/999"))
                .andExpect(status().isNotFound());

        System.out.println("✅ testGetNonExistentStudent PASSED");
    }
}
