package com.bohusevich.chefsknife.web;

import com.bohusevich.chefsknife.domain.enums.ActionType;
import com.bohusevich.chefsknife.dto.recipe.RecipeCreateDto;
import com.bohusevich.chefsknife.service.IngredientService;
import com.bohusevich.chefsknife.service.RecipeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
@RequestMapping("/recipes")
@RequiredArgsConstructor
public class RecipeWebController {

    private final RecipeService recipeService;
    private final IngredientService ingredientService;
    // Предполагается наличие ProjectService для выборки проектов
    // private final ProjectService projectService;

    @GetMapping("/new")
    public String createRecipePage(Model model) {
        // Подгружаем справочники для выпадающих списков
        model.addAttribute("ingredients", ingredientService.getAllIngredients());
        // model.addAttribute("projects", projectService.getAllActiveProjects());
        return "recipes/builder";
    }

    // Возвращает динамический кусок HTML для нового шага рецепта
    @GetMapping("/fragments/new-step")
    public String getNewStepRow(@RequestParam ActionType type, @RequestParam int index, Model model) {
        model.addAttribute("type", type);
        model.addAttribute("index", index); // Важно для маппинга List<RecipeStepCreateDto>

        // Если шаг требует ингредиент, прокидываем список ингредиентов
        if (type == ActionType.ADD_INGREDIENT) {
            model.addAttribute("ingredients", ingredientService.getAllIngredients());
        }

        return "fragments/recipe :: stepRow";
    }

    @PostMapping("/new")
    public String saveRecipe(@ModelAttribute RecipeCreateDto dto) {
        // Spring MVC автоматически соберет dto.getSteps() благодаря индексам в name="steps[0].actionType"
        recipeService.createRecipe(dto);
        // Редирект на список рецептов после создания
        return "redirect:/recipes";
    }
}