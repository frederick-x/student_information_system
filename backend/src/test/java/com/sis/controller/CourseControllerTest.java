package com.sis.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sis.entity.Course;
import com.sis.repository.CourseRepository;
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
public class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CourseRepository courseRepository;

    @BeforeEach
    public void setUp() {
        courseRepository.deleteAll();
    }

    @Test
    public void testCreateCourse() throws Exception {
        Course course = new Course();
        course.setCourseCode("CS101");
        course.setCourseName("Introduction to Programming");
        course.setDescription("Learn basic programming concepts");
        course.setCredits(3);
        course.setTeacherId(1L);

        mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(course)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseCode").value("CS101"))
                .andExpect(jsonPath("$.courseName").value("Introduction to Programming"))
                .andExpect(jsonPath("$.credits").value(3));

        System.out.println("✅ testCreateCourse PASSED");
    }

    @Test
    public void testGetAllCourses() throws Exception {
        Course course1 = new Course();
        course1.setCourseCode("CS101");
        course1.setCourseName("Introduction to Programming");
        course1.setDescription("Learn basic programming concepts");
        course1.setCredits(3);
        courseRepository.save(course1);

        Course course2 = new Course();
        course2.setCourseCode("CS102");
        course2.setCourseName("Data Structures");
        course2.setDescription("Learn data structures and algorithms");
        course2.setCredits(4);
        courseRepository.save(course2);

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].courseName").value("Introduction to Programming"))
                .andExpect(jsonPath("$[1].courseName").value("Data Structures"));

        System.out.println("✅ testGetAllCourses PASSED");
    }

    @Test
    public void testGetCourseById() throws Exception {
        Course course = new Course();
        course.setCourseCode("CS101");
        course.setCourseName("Introduction to Programming");
        course.setDescription("Learn basic programming concepts");
        course.setCredits(3);
        Course savedCourse = courseRepository.save(course);

        mockMvc.perform(get("/api/courses/" + savedCourse.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseName").value("Introduction to Programming"))
                .andExpect(jsonPath("$.courseCode").value("CS101"));

        System.out.println("✅ testGetCourseById PASSED");
    }

    @Test
    public void testUpdateCourse() throws Exception {
        Course course = new Course();
        course.setCourseCode("CS101");
        course.setCourseName("Introduction to Programming");
        course.setDescription("Learn basic programming concepts");
        course.setCredits(3);
        Course savedCourse = courseRepository.save(course);

        Course updatedCourse = new Course();
        updatedCourse.setCourseCode("CS101");
        updatedCourse.setCourseName("Advanced Programming");
        updatedCourse.setDescription("Learn advanced programming concepts");
        updatedCourse.setCredits(4);

        mockMvc.perform(put("/api/courses/" + savedCourse.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedCourse)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseName").value("Advanced Programming"))
                .andExpect(jsonPath("$.credits").value(4));

        System.out.println("✅ testUpdateCourse PASSED");
    }

    @Test
    public void testDeleteCourse() throws Exception {
        Course course = new Course();
        course.setCourseCode("CS101");
        course.setCourseName("Introduction to Programming");
        course.setDescription("Learn basic programming concepts");
        course.setCredits(3);
        Course savedCourse = courseRepository.save(course);

        mockMvc.perform(delete("/api/courses/" + savedCourse.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/courses/" + savedCourse.getId()))
                .andExpect(status().isNotFound());

        System.out.println("✅ testDeleteCourse PASSED");
    }
}
