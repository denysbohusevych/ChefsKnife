package com.bohusevich.chefsknife.repository;

import com.bohusevich.chefsknife.domain.entity.Recipe;
import com.bohusevich.chefsknife.domain.enums.RecipeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, UUID> {

    Page<Recipe> findAllByOrderByNameAsc(Pageable pageable);

    Page<Recipe> findByStatusOrderByNameAsc(RecipeStatus status, Pageable pageable);

    // EntityGraph позволяет избежать проблемы N+1, сразу подтягивая все шаги (steps) рецепта
    @EntityGraph(attributePaths = {"steps", "project"})
    Optional<Recipe> findDetailedById(UUID id);

    List<Recipe> findByProjectIdAndStatus(UUID projectId, RecipeStatus status);

    // Поиск рецептов по тегу в JSONB массиве (например, найти все рецепты с тегом "high-temp")
    @Query(value = "SELECT * FROM recipe WHERE CAST(tags AS text) ILIKE CONCAT('%', :tag, '%')", nativeQuery = true)
    List<Recipe> findByTag(@Param("tag") String tag);
}