package com.bohusevich.chefsknife.web;

import com.bohusevich.chefsknife.dto.batch.BatchDto;
import com.bohusevich.chefsknife.service.BatchService;
import com.bohusevich.chefsknife.service.IngredientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryWebController {

    private final IngredientService ingredientService;
    private final BatchService batchService;

    // --- ПОЛНЫЕ СТРАНИЦЫ ---

    @GetMapping
    public String inventoryPage(Model model) {
        // Загружаем все ингредиенты при первой отрисовке
        model.addAttribute("ingredients", ingredientService.getAllIngredients());
        return "inventory/list";
    }

    // --- HTMX ФРАГМЕНТЫ ---

    // Живой поиск по ингредиентам
    @GetMapping("/search")
    public String searchIngredients(@RequestParam("query") String query, Model model) {
        if (query == null || query.trim().isEmpty()) {
            model.addAttribute("ingredients", ingredientService.getAllIngredients());
        } else {
            model.addAttribute("ingredients", ingredientService.searchIngredients(query));
        }
        return "fragments/inventory :: ingredientList";
    }

    // Форма приемки новой партии (возвращает обновленный список партий для ингредиента)
    @PostMapping("/batches/receive")
    public String receiveBatch(@ModelAttribute BatchDto.Create dto, Model model) {
        batchService.receiveBatch(dto);

        // После успешного сохранения загружаем обновленный список партий
        model.addAttribute("batches", batchService.getAvailableBatches(dto.getIngredientId()));

        // Возвращаем HTML-таблицу с обновленными остатками
        return "fragments/inventory :: batchList";
    }

    // Подгрузка списка активных партий для конкретного ингредиента (например, при клике)
    @GetMapping("/ingredients/{id}/batches")
    public String getIngredientBatches(@PathVariable UUID id, Model model) {
        model.addAttribute("batches", batchService.getAvailableBatches(id));
        model.addAttribute("ingredientId", id);
        return "fragments/inventory :: batchList";
    }
}