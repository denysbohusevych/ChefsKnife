package com.bohusevich.chefsknife.web;

import com.bohusevich.chefsknife.service.EquipmentService;
import com.bohusevich.chefsknife.service.ExperimentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class DashboardWebController {

    private final EquipmentService equipmentService;
    private final ExperimentService experimentService;

    // --- ПОЛНЫЕ СТРАНИЦЫ ---

    @GetMapping("/")
    public String dashboard(Model model) {
        // Мы не загружаем тяжелые данные здесь.
        // Дашборд загрузит виджеты асинхронно через HTMX атрибут hx-trigger="load".
        return "dashboard";
    }

    // --- HTMX ФРАГМЕНТЫ (Частичные обновления) ---

    @GetMapping("/fragments/dashboard/calibration-alerts")
    public String calibrationAlerts(Model model) {
        // Вызов бизнес-логики сервиса. Предупреждаем за 14 дней.
        model.addAttribute("alerts", equipmentService.getEquipmentPendingCalibration(14));
        // Возвращаем только HTML-кусок таблицы
        return "fragments/dashboard :: calibrationAlerts";
    }

    @GetMapping("/fragments/dashboard/top-experiments")
    public String topExperiments(@RequestParam(required = false) UUID recipeId, Model model) {
        if (recipeId != null) {
            // Метрика берется из JSONB, используем сервис для запроса аналитики
            model.addAttribute("experiments", experimentService.getTopExperiments(recipeId, "max_force_kn", 5));
        }
        return "fragments/dashboard :: topExperiments";
    }
}