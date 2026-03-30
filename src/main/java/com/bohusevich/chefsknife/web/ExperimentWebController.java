package com.bohusevich.chefsknife.web;

import com.bohusevich.chefsknife.service.ExperimentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletResponse;
import java.util.UUID;

@Controller
@RequestMapping("/experiments")
@RequiredArgsConstructor
public class ExperimentWebController {

    private final ExperimentService experimentService;

    @PostMapping("/{id}/start")
    public String startExperiment(@PathVariable UUID id, Model model, HttpServletResponse response) {
        try {
            // Вызов сервиса (Hard Check списания по FEFO)
            experimentService.startExperiment(id);

            // Загружаем обновленные данные (DTO)
            model.addAttribute("experiment", experimentService.getExperimentById(id));

            // Возвращаем обновленный бейдж статуса (зеленый 'IN_PROGRESS')
            return "fragments/experiment :: statusBadge";

        } catch (IllegalStateException e) {
            // Если материалов не хватает (Service выбросил Exception)
            model.addAttribute("errorMessage", e.getMessage());

            // Указываем HTMX вставить этот ответ в контейнер для Toast-уведомлений,
            // а не заменять текущий бейдж статуса
            response.setHeader("HX-Retarget", "#toast-container");
            response.setHeader("HX-Reswap", "beforeend");

            return "fragments/alerts :: errorToast";
        }
    }
}