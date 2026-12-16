package com.pluralsight.demo.internship.service;

import com.pluralsight.demo.internship.model.Candidate;
import com.pluralsight.demo.internship.repository.CandidateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CandidateServiceTest {

    @Mock
    private CandidateRepository candidateRepository;

    @InjectMocks
    private CandidateService candidateService;

    @Test
    void getAllCandidates_shouldReturnAllCandidates() {
        // ARRANGE
        Candidate notVisible1 = new Candidate("Emma Jansen", "emma@example.com", "Data Science");
        notVisible1.setVisible(false);

        Candidate notVisible2 = new Candidate("Hugo Lopez", "hugo@example.com", "Computer Engineer");
        notVisible2.setVisible(false);

        Candidate visible = new Candidate("Hannah Martin", "hannah@example.com", "Chemical Engineering");
        visible.setVisible(true);

        List<Candidate> allCandidates = Arrays.asList(notVisible1, notVisible2, visible);

        when(candidateRepository.findAll()).thenReturn(allCandidates);

        // ACT
        List<Candidate> result = candidateService.getAllCandidates();

        // ASSERT
        assertEquals(3, result.size());  // will show all candidates regardless of visibility
        assertTrue(result.contains(notVisible1));
        assertTrue(result.contains(notVisible2));
        assertTrue(result.contains(visible));

        verify(candidateRepository).findAll();
    }

    @Test
    void getAllCandidates_whenNoneExist_shouldReturnEmptyList() {
        // ARRANGE
        when(candidateRepository.findAll()).thenReturn(Collections.emptyList());

        // ACT
        List<Candidate> result = candidateService.getAllCandidates();

        // ASSERT
        assertTrue(result.isEmpty());
    }

    @Test
    void createCandidate_shouldSetRegisteredAt() {
        // ARRANGE
        ReflectionTestUtils.setField(candidateService, "visibleByDefault", false);

        Candidate inputCandidate = new Candidate(
                "Name", "email@example.com", "General"
        );

        // ACT
        candidateService.createCandidate(inputCandidate);

        // ASSERT
        verify(candidateRepository).save(argThat(candidate ->
                candidate.getRegisteredAt() != null
        ));
    }

    @Test
    void createCandidate_whenVisibleByDefaultTrue_shouldBeVisible() {
        // ARRANGE
        // Set the auto-visible field to true (use reflection or setter)
        ReflectionTestUtils.setField(candidateService, "visibleByDefault", true);

        Candidate inputCandidate = new Candidate("Name", "email@example.com", "General");
        inputCandidate.setVisible(false);  // Not visible initially

        Candidate savedCandidate = new Candidate("Name", "email@example.com", "General");
        savedCandidate.setId(1L);
        savedCandidate.setVisible(true);  // Should be visible

        when(candidateRepository.save(any(Candidate.class))).thenReturn(savedCandidate);

        // ACT
        Candidate result = candidateService.createCandidate(inputCandidate);

        // ASSERT
        assertTrue(result.isVisible());  // Auto-published!
        verify(candidateRepository, times(1)).save(any(Candidate.class));
    }

    @Test
    void createCandidate_whenVisibleByDefaultFalse_shouldNotBeVisible() {
        // ARRANGE
        ReflectionTestUtils.setField(candidateService, "visibleByDefault", false);

        Candidate inputCandidate = new Candidate("Name", "email@example.com", "General");
        inputCandidate.setVisible(false);

        when(candidateRepository.save(any(Candidate.class))).thenReturn(inputCandidate);

        // ACT
        Candidate result = candidateService.createCandidate(inputCandidate);

        // ASSERT
        assertFalse(result.isVisible());  // Not auto-visible
    }
}