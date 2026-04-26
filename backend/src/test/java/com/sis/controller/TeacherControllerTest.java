package com.sis.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sis.entity.Teacher;
import com.sis.repository.TeacherRepository;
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
public class TeacherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TeacherRepository teacherRepository;

    @BeforeEach
    public void setUp() {
        teacherRepository.deleteAll();
    }

    @Test
    public void testCreateTeacher() throws Exception {
        Teacher teacher = new Teacher();
        teacher.setEmployeeId("EMP001");
        teacher.setName("Dr. Smith");
        teacher.setEmail("smith@example.com");
        teacher.setPhone("9876543210");
        teacher.setDepartment("Computer Science");
        teacher.setQualification("PhD");
        teacher.setDateOfJoining("2020-01-15");

        mockMvc.perform(post("/api/teachers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(teacher)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeId").value("EMP001"))
                .andExpect(jsonPath("$.name").value("Dr. Smith"))
                .andExpect(jsonPath("$.department").value("Computer Science"));

        System.out.println("✅ testCreateTeacher PASSED");
    }

    @Test
    public void testGetAllTeachers() throws Exception {
        Teacher teacher1 = new Teacher();
        teacher1.setEmployeeId("EMP001");
        teacher1.setName("Dr. Smith");
        teacher1.setEmail("smith@example.com");
        teacher1.setPhone("9876543210");
        teacher1.setDepartment("Computer Science");
        teacher1.setQualification("PhD");
        teacherRepository.save(teacher1);

        Teacher teacher2 = new Teacher();
        teacher2.setEmployeeId("EMP002");
        teacher2.setName("Prof. Johnson");
        teacher2.setEmail("johnson@example.com");
        teacher2.setPhone("9876543211");
        teacher2.setDepartment("Mathematics");
        teacher2.setQualification("M.Tech");
        teacherRepository.save(teacher2);

        mockMvc.perform(get("/api/teachers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Dr. Smith"))
                .andExpect(jsonPath("$[1].name").value("Prof. Johnson"));

        System.out.println("✅ testGetAllTeachers PASSED");
    }

    @Test
    public void testGetTeacherById() throws Exception {
        Teacher teacher = new Teacher();
        teacher.setEmployeeId("EMP001");
        teacher.setName("Dr. Smith");
        teacher.setEmail("smith@example.com");
        teacher.setPhone("9876543210");
        teacher.setDepartment("Computer Science");
        teacher.setQualification("PhD");
        Teacher savedTeacher = teacherRepository.save(teacher);

        mockMvc.perform(get("/api/teachers/" + savedTeacher.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Dr. Smith"))
                .andExpect(jsonPath("$.employeeId").value("EMP001"));

        System.out.println("✅ testGetTeacherById PASSED");
    }

    @Test
    public void testUpdateTeacher() throws Exception {
        Teacher teacher = new Teacher();
        teacher.setEmployeeId("EMP001");
        teacher.setName("Dr. Smith");
        teacher.setEmail("smith@example.com");
        teacher.setPhone("9876543210");
        teacher.setDepartment("Computer Science");
        teacher.setQualification("PhD");
        Teacher savedTeacher = teacherRepository.save(teacher);

        Teacher updatedTeacher = new Teacher();
        updatedTeacher.setEmployeeId("EMP001");
        updatedTeacher.setName("Dr. Smith Updated");
        updatedTeacher.setEmail("smith.updated@example.com");
        updatedTeacher.setPhone("9876543210");
        updatedTeacher.setDepartment("Information Technology");
        updatedTeacher.setQualification("PhD");

        mockMvc.perform(put("/api/teachers/" + savedTeacher.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedTeacher)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Dr. Smith Updated"))
                .andExpect(jsonPath("$.department").value("Information Technology"));

        System.out.println("✅ testUpdateTeacher PASSED");
    }

    @Test
    public void testDeleteTeacher() throws Exception {
        Teacher teacher = new Teacher();
        teacher.setEmployeeId("EMP001");
        teacher.setName("Dr. Smith");
        teacher.setEmail("smith@example.com");
        teacher.setPhone("9876543210");
        teacher.setDepartment("Computer Science");
        teacher.setQualification("PhD");
        Teacher savedTeacher = teacherRepository.save(teacher);

        mockMvc.perform(delete("/api/teachers/" + savedTeacher.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/teachers/" + savedTeacher.getId()))
                .andExpect(status().isNotFound());

        System.out.println("✅ testDeleteTeacher PASSED");
    }
}
