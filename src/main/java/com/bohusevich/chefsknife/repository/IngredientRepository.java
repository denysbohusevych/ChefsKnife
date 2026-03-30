package com.bohusevich.chefsknife.repository;

import com.bohusevich.chefsknife.domain.entity.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, UUID> {

    List<Ingredient> findByNameContainingIgnoreCase(String name);

    @Query(value = "SELECT * FROM ingredient WHERE CAST(aliases AS text) ILIKE CONCAT('%', :alias, '%')", nativeQuery = true)
    List<Ingredient> findByAliasILike(@Param("alias") String alias);
}