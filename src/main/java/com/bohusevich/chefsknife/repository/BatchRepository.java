package com.bohusevich.chefsknife.repository;

import com.bohusevich.chefsknife.domain.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface BatchRepository extends JpaRepository<Batch, UUID> {

    // === ЯДРО ЛОГИКИ FEFO (First Expired, First Out) ===
    // Находит партии конкретного ингредиента, где остаток больше 0,
    // и сортирует их по дате протухания (сначала те, что скоро испортятся).
    // Те партии, у которых expirationDate == null (бессрочные), окажутся в конце благодаря NULLS LAST (PostgreSQL default/настраивается)
    @Query("SELECT b FROM Batch b WHERE b.ingredient.id = :ingredientId AND b.availableQuantity > 0 ORDER BY b.expirationDate ASC")
    List<Batch> findAvailableBatchesForIngredientFEFO(@Param("ingredientId") UUID ingredientId);

    // Найти все просроченные партии, на которых еще есть остаток (для инвентаризации и списания)
    List<Batch> findByExpirationDateBeforeAndAvailableQuantityGreaterThan(LocalDateTime date, BigDecimal quantity);

    // Получить суммарный остаток ингредиента по всем партиям на складе
    @Query("SELECT COALESCE(SUM(b.availableQuantity), 0) FROM Batch b WHERE b.ingredient.id = :ingredientId")
    BigDecimal getTotalAvailableQuantityByIngredient(@Param("ingredientId") UUID ingredientId);
}