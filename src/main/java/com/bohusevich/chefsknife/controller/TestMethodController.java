package com.bohusevich.chefsknife.controller;

import com.bohusevich.chefsknife.dto.testmethod.TestMethodSummaryDto;
import com.bohusevich.chefsknife.repository.TestMethodRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Test methods", description = "API for test methods")
@RestController
@RequestMapping("/api/v1/test-methods")
@RequiredArgsConstructor
public class TestMethodController {

    private final TestMethodRepository testMethodRepository;

    @Operation(summary = "List test methods", description = "All test methods (id and name) for pickers")
    @GetMapping
    public ResponseEntity<List<TestMethodSummaryDto>> list() {
        List<TestMethodSummaryDto> list = testMethodRepository.findAll().stream()
                .map(t -> {
                    TestMethodSummaryDto d = new TestMethodSummaryDto();
                    d.setId(t.getId());
                    d.setName(t.getName());
                    return d;
                })
                .toList();
        return ResponseEntity.ok(list);
    }
}
