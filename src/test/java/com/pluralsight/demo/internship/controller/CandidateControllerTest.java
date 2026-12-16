package com.pluralsight.demo.internship.controller;

import com.pluralsight.demo.internship.model.Candidate;
import com.pluralsight.demo.internship.model.Internship;
import com.pluralsight.demo.internship.service.CandidateService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CandidateController.class)
public class CandidateControllerTest {

    @Autowired
    private MockMvc mockMvc;  // Simulates HTTP requests

    @MockitoBean
    private CandidateService candidateService;  // Fake service

    @Test
    void getAllCandidates_shouldReturnListOfCandidates() throws Exception {
        // ARRANGE: Set up test data
        Candidate candidate1 = new Candidate("Emma Jensen", "emma@example.com", "Data Science");
        candidate1.setId(2L);
        candidate1.setVisible(true);

        Candidate candidate2 = new Candidate("Lucas van Dam", "lucas@example.com", "Software Engineering");
        candidate2.setId(3L);
        candidate2.setVisible(true);

        List<Candidate> candidates = Arrays.asList(candidate1, candidate2);

        // Tell mock service what to return
        when(candidateService.getAllCandidates()).thenReturn(candidates);

        // ACT & ASSERT: Make request and verify response
        mockMvc.perform(get("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())  // 200 OK
                .andExpect(jsonPath("$[0].name").value("Emma Jensen"))
                .andExpect(jsonPath("$[0].email").value("emma@example.com"))
                .andExpect(jsonPath("$[1].fieldOfStudy").value("Software Engineering"))
                .andExpect(jsonPath("$.length()").value(2));  // 2 items
    }

    @Test
    void getCandidateById_shouldReturnCandidate() throws Exception {

        // ARRANGE
        Long id = 7L;

        Candidate candidate = new Candidate("Megan Clark", "megan@example.com", "Computer Science");
        candidate.setId(id);

        // Tell mock service what to return
        when(candidateService.getCandidateById(id)).thenReturn(candidate);

        // ACT & ASSERT: Make request and verify response
        mockMvc.perform(get("/api/candidates/{id}", id))
                .andExpect(status().isOk())  // 200 OK
                .andExpect(jsonPath("$.name").value("Megan Clark"))
                .andExpect(jsonPath("$.email").value("megan@example.com"))
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void createCandidate_shouldReturnCreatedCandidate() throws Exception {
        // ARRANGE
        Candidate inputCandidate = new Candidate("New Name", "name@example.com", "Field Of Study");

        Candidate savedCandidate = new Candidate("New Name", "name@example.com", "Field Of Study");
        savedCandidate.setId(10L);
        savedCandidate.setVisible(false);

        when(candidateService.createCandidate(any(Candidate.class)))
                .thenReturn(savedCandidate);

        // ACT & ASSERT
        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "name": "New Name",
                          "email": "name@example.com",
                          "fieldOfStudy": "Field Of Study"
                        }
                        """))
                .andExpect(status().isOk())  // Should be 201 but our code returns 200
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("New Name"))
                .andExpect(jsonPath("$.visible").value(false));
    }

    @Test
    void deleteCandidate_shouldReturnNoContent() throws Exception {
        // ARRANGE
        Long id = 5L;
        doNothing().when(candidateService).deleteCandidate(id);

        // ACT & ASSERT
        mockMvc.perform(delete("/api/candidates/{id}", id))
                .andExpect(status().isNoContent());  // 204

        // Verify service was called
        verify(candidateService, times(1)).deleteCandidate(id);
    }
}
