-- V3: Настройка TimescaleDB для телеметрии экспериментов

-- Включаем расширение TimescaleDB (если оно еще не включено на уровне сервера базы)
CREATE EXTENSION IF NOT EXISTS timescaledb CASCADE;

-- Создаем обычную таблицу
CREATE TABLE experiment_telemetry (
                                      time TIMESTAMP WITH TIME ZONE NOT NULL,
                                      experiment_id UUID NOT NULL REFERENCES experiment(id),
                                      metric_name VARCHAR(255) NOT NULL,
                                      value DOUBLE PRECISION NOT NULL,
                                      event_annotation TEXT,

    -- В TimescaleDB первичный ключ ОБЯЗАН включать в себя колонку времени (time)
                                      PRIMARY KEY (time, experiment_id, metric_name)
);

-- Превращаем обычную таблицу в гипертаблицу TimescaleDB
-- Партицирование происходит по колонке 'time' (по умолчанию чанками по 7 дней)
SELECT create_hypertable('experiment_telemetry', 'time');

-- Создаем индекс для быстрого поиска графиков по конкретному эксперименту и метрике
CREATE INDEX idx_telemetry_exp_metric ON experiment_telemetry (experiment_id, metric_name, time DESC);