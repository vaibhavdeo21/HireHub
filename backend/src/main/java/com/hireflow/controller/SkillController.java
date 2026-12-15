package com.hireflow.controller;

import com.hireflow.dto.response.ApiResponse;
import com.hireflow.dto.response.SkillResponse;
import com.hireflow.repository.SkillRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/skills")
@RequiredArgsConstructor
@Tag(name = "Skills", description = "Public skill catalog search")
public class SkillController {

    private final SkillRepository skillRepository;

    @GetMapping
    @Operation(summary = "Search skills by prefix or substring")
    public ResponseEntity<ApiResponse<List<SkillResponse>>> searchSkills(
            @RequestParam(value = "q", defaultValue = "") String query) {
        List<SkillResponse> results = skillRepository
                .findTop20ByNameContainingIgnoreCaseOrderByNameAsc(query.trim())
                .stream()
                .map(SkillResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(results));
    }
}
