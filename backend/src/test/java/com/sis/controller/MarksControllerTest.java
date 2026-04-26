package com.sis.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sis.entity.Marks;
import com.sis.repository.MarksRepository;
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
public class MarksControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MarksRepository marksRepository;

    @BeforeEach
    public void setUp() {
        marksRepository.deleteAll();
    }

    @Test
    public void testCreateMarks() throws Exception {
        Marks marks = new Marks();
        marks.setStudentId(1L);
        marks.setCourseId(1L);
        marks.setMarks(85.5);
        marks.setGrade("A");

        mockMvc.perform(post("/api/marks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marks)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.courseId").value(1))
                .andExpect(jsonPath("$.marks").value(85.5))
                .andExpect(jsonPath("$.grade").value("A"));

        System.out.println("✅ testCreateMarks PASSED");
    }

    @Test
    public void testGetAllMarks() throws Exception {
        Marks marks1 = new Marks();
        marks1.setStudentId(1L);
        marks1.setCourseId(1L);
        marks1.setMarks(85.5);
        marks1.setGrade("A");
        marksRepository.save(marks1);

        Marks marks2 = new Marks();
        marks2.setStudentId(2L);
        marks2.setCourseId(1L);
        marks2.setMarks(75.0);
        marks2.setGrade("B");
        marksRepository.save(marks2);

        mockMvc.perform(get("/api/marks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].grade").value("A"))
                .andExpect(jsonPath("$[1].grade").value("B"));

        System.out.println("✅ testGetAllMarks PASSED");
    }

    @Test
    public void testGetMarksByStudent() throws Exception {
        Marks marks1 = new Marks();
        marks1.setStudentId(1L);
        marks1.setCourseId(1L);
        marks1.setMarks(85.5);
        marks1.setGrade("A");
        marksRepository.save(marks1);

        Marks marks2 = new Marks();
        marks2.setStudentId(1L);
        marks2.setCourseId(2L);
        marks2.setMarks(90.0);
        marks2.setGrade("A");
        marksRepository.save(marks2);

        mockMvc.perform(get("/api/marks/student/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].studentId").value(1))
                .andExpect(jsonPath("$[1].studentId").value(1));

        System.out.println("✅ testGetMarksByStudent PASSED");
    }

    @Test
    public void testGetMarksByCourse() throws Exception {
        Marks marks1 = new Marks();
        marks1.setStudentId(1L);
        marks1.setCourseId(1L);
        marks1.setMarks(85.5);
        marks1.setGrade("A");
        marksRepository.save(marks1);

        Marks marks2 = new Marks();
        marks2.setStudentId(2L);
        marks2.setCourseId(1L);
        marks2.setMarks(75.0);
        marks2.setGrade("B");
        marksRepository.save(marks2);

        mockMvc.perform(get("/api/marks/course/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].courseId").value(1))
                .andExpect(jsonPath("$[1].courseId").value(1));

        System.out.println("✅ testGetMarksByCourse PASSED");
    }

    @Test
    public void testUpdateMarks() throws Exception {
        Marks marks = new Marks();
        marks.setStudentId(1L);
        marks.setCourseId(1L);
        marks.setMarks(85.5);
        marks.setGrade("A");
        Marks savedMarks = marksRepository.save(marks);

        Marks updatedMarks = new Marks();
        updatedMarks.setStudentId(1L);
        updatedMarks.setCourseId(1L);
        updatedMarks.setMarks(92.0);
        updatedMarks.setGrade("A");

        mockMvc.perform(put("/api/marks/" + savedMarks.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedMarks)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(92.0));

        System.out.println("✅ testUpdateMarks PASSED");
    }

    @Test
    public void testDeleteMarks() throws Exception {
        Marks marks = new Marks();
        marks.setStudentId(1L);
        marks.setCourseId(1L);
        marks.setMarks(85.5);
        marks.setGrade("A");
        Marks savedMarks = marksRepository.save(marks);

        mockMvc.perform(delete("/api/marks/" + savedMarks.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/marks/" + savedMarks.getId()))
                .andExpect(status().isNotFound());

        System.out.println("✅ testDeleteMarks PASSED");
    }
}
