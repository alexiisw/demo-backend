package com.pluralsight.demo.internship.controller;

import com.pluralsight.demo.internship.model.Candidate;
import com.pluralsight.demo.internship.model.Internship;
import com.pluralsight.demo.internship.service.CandidateService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidates")
@CrossOrigin(origins = "*")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    // Get all candidates
    @GetMapping
    public ResponseEntity<List<Candidate>> getAllCandidates() {
        List<Candidate> candidates = candidateService.getAllCandidates();
        return ResponseEntity.ok(candidates);
    }
    // Get candidates by field of study
    @GetMapping("/search/fieldOfStudy")
    public ResponseEntity<List<Candidate>> getCandidatesByFieldOfStudy(@RequestParam String fieldOfStudy) {
        List<Candidate> candidates = candidateService.getCandidatesByFieldOfStudy(fieldOfStudy);
        return ResponseEntity.ok(candidates);
    }
    // Get candidates by name
    @GetMapping("/search/name")
    public ResponseEntity<List<Candidate>> searchByName(@RequestParam String name) {
        List<Candidate> candidates = candidateService.searchByName(name);
        return ResponseEntity.ok(candidates);
    }
    // Get candidates by email
    @GetMapping("/search/email")
    public ResponseEntity<List<Candidate>> searchByEmail(@RequestParam String email) {
        List<Candidate> candidates = candidateService.searchByName(email);
        return ResponseEntity.ok(candidates);
    }
    // Get candidates by ID
    @GetMapping("/{id}")
    public ResponseEntity<Candidate> getCandidateById(@PathVariable Long id) {
        Candidate candidate = candidateService.getCandidateById(id);
        return ResponseEntity.ok(candidate);
    }


    @PostMapping
    public ResponseEntity<Candidate> createCandidate(@RequestBody Candidate candidate) {
        // Same flaw: returns 200 instead of 201
        Candidate created = candidateService.createCandidate(candidate);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Candidate> updateCandidate(
            @PathVariable Long id,
            @RequestBody Candidate candidate) {
        Candidate updated = candidateService.updateCandidate(id, candidate);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCandidate(@PathVariable Long id) {
        candidateService.deleteCandidate(id);
        return ResponseEntity.noContent().build();
    }
}
