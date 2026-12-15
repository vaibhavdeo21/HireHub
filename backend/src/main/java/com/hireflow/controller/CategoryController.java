package com.hireflow.controller;

import com.hireflow.dto.response.ApiResponse;
import com.hireflow.dto.response.JobCategoryResponse;
import com.hireflow.repository.JobCategoryRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Job Categories", description = "Public active job categories")
public class CategoryController {

    private final JobCategoryRepository jobCategoryRepository;

    @GetMapping
    @Operation(summary = "List active job categories")
    public ResponseEntity<ApiResponse<List<JobCategoryResponse>>> listActiveCategories() {
        List<JobCategoryResponse> categories = jobCategoryRepository.findByActiveTrueOrderByNameAsc()
                .stream().map(JobCategoryResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.ok(categories));
    }
}
