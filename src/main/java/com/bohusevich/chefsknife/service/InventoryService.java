package com.bohusevich.chefsknife.service;

import com.bohusevich.chefsknife.domain.entity.Batch;
import com.bohusevich.chefsknife.domain.entity.Experiment;
import com.bohusevich.chefsknife.domain.entity.ExperimentBatchUsage;
import com.bohusevich.chefsknife.domain.entity.RecipeStep;
import com.bohusevich.chefsknife.domain.enums.ActionType;
import com.bohusevich.chefsknife.repository.BatchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final BatchRepository batchRepository;

    /**
     * Soft Check: Проверяет, хватает ли ингредиентов на складе для эксперимента.
     * Не списывает материалы, просто возвращает true/false.
     */
    public boolean checkMaterialAvailability(Experiment experiment) {
        List<RecipeStep> steps = experiment.getRecipe().getSteps();

        for (RecipeStep step : steps) {
            if (step.getActionType() == ActionType.ADD_INGREDIENT && step.getIngredient() != null) {
                BigDecimal requiredAmount = getAmountFromStep(step);
                BigDecimal availableOnStock = batchRepository.getTotalAvailableQuantityByIngredient(step.getIngredient().getId());

                if (availableOnStock.compareTo(requiredAmount) < 0) {
                    log.warn("Not enough ingredient {} on stock. Required: {}, Available: {}",
                            step.getIngredient().getName(), requiredAmount, availableOnStock);
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Hard Check & Consume (FEFO): Списывает материалы с конкретных партий.
     * Если не хватает - кидает исключение, что приведет к Rollback транзакции в ExperimentService.
     */
    public void consumeMaterialsFEFO(Experiment experiment) {
        List<RecipeStep> steps = experiment.getRecipe().getSteps();
        List<ExperimentBatchUsage> usages = new ArrayList<>();

        for (RecipeStep step : steps) {
            if (step.getActionType() == ActionType.ADD_INGREDIENT && step.getIngredient() != null) {
                BigDecimal amountToConsume = getAmountFromStep(step);
                UUID ingredientId = step.getIngredient().getId();

                // Получаем партии, отсортированные по сроку годности (FEFO)
                List<Batch> batches = batchRepository.findAvailableBatchesForIngredientFEFO(ingredientId);

                for (Batch batch : batches) {
                    if (amountToConsume.compareTo(BigDecimal.ZERO) <= 0) break;

                    BigDecimal batchAvailable = batch.getAvailableQuantity();
                    BigDecimal amountTakenFromBatch;

                    if (batchAvailable.compareTo(amountToConsume) >= 0) {
                        // В этой партии хватает материала, чтобы покрыть весь остаток
                        amountTakenFromBatch = amountToConsume;
                        batch.setAvailableQuantity(batchAvailable.subtract(amountToConsume));
                        amountToConsume = BigDecimal.ZERO;
                    } else {
                        // Забираем всё из этой партии и идем к следующей
                        amountTakenFromBatch = batchAvailable;
                        batch.setAvailableQuantity(BigDecimal.ZERO);
                        amountToConsume = amountToConsume.subtract(batchAvailable);
                    }

                    batchRepository.save(batch);

                    // Логируем, из какой именно партии мы взяли
                    ExperimentBatchUsage usage = ExperimentBatchUsage.builder()
                            .experiment(experiment)
                            .batch(batch)
                            .amountUsed(amountTakenFromBatch)
                            .build();
                    usages.add(usage);
                }

                if (amountToConsume.compareTo(BigDecimal.ZERO) > 0) {
                    throw new IllegalStateException("Not enough material on stock for ingredient: " + step.getIngredient().getName());
                }
            }
        }

        // Привязываем историю использования партий к эксперименту
        experiment.setBatchUsages(usages);
    }

    /**
     * Извлекает нужное количество из JSONB параметров шага рецепта
     */
    private BigDecimal getAmountFromStep(RecipeStep step) {
        Map<String, Object> params = step.getActionParameters();
        if (params != null && params.containsKey("amount")) {
            // Безопасное приведение через toString для любых чисел из JSON
            return new BigDecimal(params.get("amount").toString());
        }
        return BigDecimal.ZERO;
    }
}