package com.bohusevich.chefsknife.controller;

import com.bohusevich.chefsknife.dto.project.ProjectSummaryDto;
import com.bohusevich.chefsknife.repository.ProjectRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Projects", description = "API for lab projects")
@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectRepository projectRepository;

    @Operation(summary = "List projects", description = "All projects (id and name) for pickers")
    @GetMapping
    public ResponseEntity<List<ProjectSummaryDto>> list() {
        List<ProjectSummaryDto> list = projectRepository.findAll().stream()
                .map(p -> {
                    ProjectSummaryDto d = new ProjectSummaryDto();
                    d.setId(p.getId());
                    d.setName(p.getName());
                    return d;
                })
                .toList();
        return ResponseEntity.ok(list);
    }
}
