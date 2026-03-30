package com.bohusevich.chefsknife.service;

import com.bohusevich.chefsknife.domain.entity.Batch;
import com.bohusevich.chefsknife.domain.entity.Ingredient;
import com.bohusevich.chefsknife.domain.entity.StorageLocation;
import com.bohusevich.chefsknife.dto.batch.BatchDto;
import com.bohusevich.chefsknife.mapper.BatchMapper;
import com.bohusevich.chefsknife.repository.BatchRepository;
import com.bohusevich.chefsknife.repository.IngredientRepository;
import com.bohusevich.chefsknife.repository.StorageLocationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BatchService {

    private final BatchRepository batchRepository;
    private final IngredientRepository ingredientRepository;
    private final StorageLocationRepository storageLocationRepository;
    private final BatchMapper batchMapper;

    /**
     * Приемка новой партии на склад
     */
    @Transactional
    public BatchDto.Response receiveBatch(BatchDto.Create dto) {
        log.info("Receiving new batch for ingredient ID: {}", dto.getIngredientId());

        Ingredient ingredient = ingredientRepository.findById(dto.getIngredientId())
                .orElseThrow(() -> new EntityNotFoundException("Ingredient not found"));

        Batch batch = batchMapper.toEntity(dto);
        batch.setIngredient(ingredient);

        if (dto.getLocationId() != null) {
            StorageLocation location = storageLocationRepository.findById(dto.getLocationId())
                    .orElseThrow(() -> new EntityNotFoundException("Location not found"));
            batch.setLocation(location);
        }

        Batch savedBatch = batchRepository.save(batch);
        return batchMapper.toDto(savedBatch);
    }

    /**
     * Получить все активные партии (где остаток > 0) для конкретного ингредиента
     */
    @Transactional(readOnly = true)
    public List<BatchDto.Response> getAvailableBatches(UUID ingredientId) {
        List<Batch> batches = batchRepository.findAvailableBatchesForIngredientFEFO(ingredientId);
        return batchMapper.toDtoList(batches);
    }
}