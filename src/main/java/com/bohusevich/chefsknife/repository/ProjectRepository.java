package com.bohusevich.chefsknife.repository;

import com.bohusevich.chefsknife.domain.entity.Project;
import com.bohusevich.chefsknife.domain.enums.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {

    List<Project> findAllByStatus(ProjectStatus status);

    List<Project> findByNameContainingIgnoreCase(String nameSubstring);
}