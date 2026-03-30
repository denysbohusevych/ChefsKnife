package com.bohusevich.chefsknife.repository;

import com.bohusevich.chefsknife.domain.entity.TestMethod;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TestMethodRepository extends JpaRepository<TestMethod, UUID> {

    // Сразу подтягиваем все шаги метода тестирования
    @EntityGraph(attributePaths = {"steps"})
    Optional<TestMethod> findDetailedById(UUID id);

    List<TestMethod> findByNameContainingIgnoreCase(String name);
}