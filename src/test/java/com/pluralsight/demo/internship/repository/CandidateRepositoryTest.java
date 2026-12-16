package com.pluralsight.demo.internship.repository;

import com.pluralsight.demo.internship.model.Candidate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@DataJpaTest
class CandidateRepositoryTest {

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void save_shouldPersistCandidate() {
        // ARRANGE
        Candidate candidate = new Candidate("Megan Clark", "megan@email.com",
                "Computer Science");
        candidate.setVisible(true);

        // ACT
        Candidate saved = candidateRepository.save(candidate);

        // ASSERT
        assertNotNull(saved.getId());  // ID was generated
        assertEquals("Megan Clark", saved.getName());

        // Verify it's in database
        Candidate found = entityManager.find(Candidate.class, saved.getId());
        assertNotNull(found);
        assertEquals("Megan Clark", found.getName());
    }

    @Test
    void findById_shouldReturnCandidate() {
        // ARRANGE
        Candidate candidate = new Candidate("Megan Clark", "megan@email.com",
                "Computer Science");
        Candidate saved = entityManager.persistAndFlush(candidate);

        // ACT
        Optional<Candidate> found = candidateRepository.findById(saved.getId());

        // ASSERT
        assertTrue(found.isPresent());
        assertEquals("Megan Clark", found.get().getName());
    }

    @Test
    void findById_whenCandidateDoesNotExist_shouldReturnEmpty() {
        // ACT
        Optional<Candidate> found = candidateRepository.findById(999L);

        // ASSERT
        assertFalse(found.isPresent());
    }

    @Test
    void findAll_shouldReturnAllCandidates() {
        // ARRANGE
        entityManager.persist(new Candidate("Name 1", "email@example.com 1", "Gen"));
        entityManager.persist(new Candidate("Name 2", "email@example.com 2", "Gen"));
        entityManager.persist(new Candidate("Name 3", "email@example.com 3", "Gen"));
        entityManager.flush();

        // ACT
        List<Candidate> all = candidateRepository.findAll();

        // ASSERT
        assertEquals(3, all.size());
    }

    @Test
    void update_shouldUpdateCandidate(){
        Candidate candidate = new Candidate("Megan Clark", "megan@email.com",
                "Computer Science"); // creates a new Candidate object

        Candidate saved = entityManager.persistAndFlush(candidate); // persist - tells JPA to insert the candidate into the database
                        // flush - sends the pending database changes to the database immediately
        Candidate existing = candidateRepository.findById(saved.getId()).orElseThrow();
                 // If the candidate exists, return the Candidate object ; If it doesn't exist, throw an exception

        // ACT
        existing.setFieldOfStudy("Software Engineering"); // This changes the field of study

        candidateRepository.save(existing); // sends the modified candidate to the repository
                // Since existing already has an ID, 'save' recognizes it as an existing entity and saves its changes

        entityManager.flush(); // forces pending changes to be sent to the database
        entityManager.clear(); // makes sure your test retrieves a fresh copy of the entity from the database

        // ASSERT & Verify it's in database
        Candidate found = entityManager.find(Candidate.class, existing.getId());
                // entityManager instead because it's checking the database independently of the repository's save() method

        assertNotNull(found); // checks that the database returned a candidate; if null, test failed
        assertEquals("Software Engineering", found.getFieldOfStudy());
                    // checking that the database contains the updated value
    }

    @Test
    void delete_shouldRemoveCandidate() {
        // ARRANGE
        Candidate candidate = new Candidate("Megan Clark", "megan@email.com",
                "Computer Science");

        Candidate saved = entityManager.persistAndFlush(candidate);
        Long id = saved.getId();

        // ACT
        candidateRepository.deleteById(id);
        entityManager.flush();

        // ASSERT
        Optional<Candidate> found = candidateRepository.findById(id);
        assertFalse(found.isPresent());  // Deleted!
    }

}
