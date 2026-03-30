-- V1: Создание базовых таблиц и JSONB индексов

CREATE TABLE project (
                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                         created_at TIMESTAMP NOT NULL,
                         updated_at TIMESTAMP,
                         version INTEGER DEFAULT 0,
                         name VARCHAR(255) NOT NULL,
                         description TEXT,
                         status VARCHAR(50) NOT NULL
);

CREATE TABLE equipment (
                           id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                           created_at TIMESTAMP NOT NULL,
                           updated_at TIMESTAMP,
                           version INTEGER DEFAULT 0,
                           name VARCHAR(255) NOT NULL,
                           description TEXT,
                           next_calibration_date TIMESTAMP
);

CREATE TABLE storage_location (
                                  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                  created_at TIMESTAMP NOT NULL,
                                  updated_at TIMESTAMP,
                                  version INTEGER DEFAULT 0,
                                  parent_location_id UUID REFERENCES storage_location(id),
                                  name VARCHAR(255) NOT NULL
);

CREATE TABLE ingredient (
                            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                            created_at TIMESTAMP NOT NULL,
                            updated_at TIMESTAMP,
                            version INTEGER DEFAULT 0,
                            name VARCHAR(255) NOT NULL,
                            aliases JSONB,
                            description TEXT,
                            unit VARCHAR(50) NOT NULL
);
-- GIN Индекс для быстрого поиска по массиву синонимов (aliases)
CREATE INDEX idx_ingredient_aliases ON ingredient USING GIN (aliases);

CREATE TABLE batch (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       created_at TIMESTAMP NOT NULL,
                       updated_at TIMESTAMP,
                       version INTEGER DEFAULT 0,
                       ingredient_id UUID NOT NULL REFERENCES ingredient(id),
                       manufacturer_lot VARCHAR(255),
                       location_id UUID REFERENCES storage_location(id),
                       available_quantity NUMERIC(19, 4) NOT NULL,
                       expiration_date TIMESTAMP
);

CREATE TABLE recipe (
                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                        created_at TIMESTAMP NOT NULL,
                        updated_at TIMESTAMP,
                        version INTEGER DEFAULT 0,
                        name VARCHAR(255) NOT NULL,
                        status VARCHAR(50) NOT NULL,
                        description TEXT,
                        tags JSONB,
                        project_id UUID REFERENCES project(id)
);
CREATE INDEX idx_recipe_tags ON recipe USING GIN (tags);

CREATE TABLE recipe_step (
                             id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             created_at TIMESTAMP NOT NULL,
                             updated_at TIMESTAMP,
                             version INTEGER DEFAULT 0,
                             recipe_id UUID NOT NULL REFERENCES recipe(id),
                             step_order INTEGER NOT NULL,
                             action_type VARCHAR(50) NOT NULL,
                             ingredient_id UUID REFERENCES ingredient(id),
                             action_parameters JSONB,
                             description TEXT
);

CREATE TABLE test_method (
                             id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             created_at TIMESTAMP NOT NULL,
                             updated_at TIMESTAMP,
                             version INTEGER DEFAULT 0,
                             name VARCHAR(255) NOT NULL,
                             description TEXT
);

CREATE TABLE test_method_step (
                                  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                  created_at TIMESTAMP NOT NULL,
                                  updated_at TIMESTAMP,
                                  version INTEGER DEFAULT 0,
                                  test_method_id UUID NOT NULL REFERENCES test_method(id),
                                  step_order INTEGER NOT NULL,
                                  action_type VARCHAR(50) NOT NULL,
                                  action_parameters JSONB,
                                  description TEXT
);

CREATE TABLE experiment (
                            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                            created_at TIMESTAMP NOT NULL,
                            updated_at TIMESTAMP,
                            version INTEGER DEFAULT 0,
                            human_readable_id VARCHAR(50) NOT NULL UNIQUE,
                            recipe_id UUID NOT NULL REFERENCES recipe(id),
                            test_method_id UUID REFERENCES test_method(id),
                            equipment_id UUID REFERENCES equipment(id),
                            project_id UUID REFERENCES project(id),
                            location_id UUID REFERENCES storage_location(id),
                            status VARCHAR(50) NOT NULL,
                            execution_date TIMESTAMP,
                            description TEXT,
                            metadata JSONB,
                            static_results JSONB,
                            attachments JSONB
);
-- Индексы для быстрого поиска аналитики по JSONB полям
CREATE INDEX idx_experiment_metadata ON experiment USING GIN (metadata);
CREATE INDEX idx_experiment_static_results ON experiment USING GIN (static_results);

CREATE TABLE experiment_batch_usage (
                                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                        created_at TIMESTAMP NOT NULL,
                                        updated_at TIMESTAMP,
                                        version INTEGER DEFAULT 0,
                                        experiment_id UUID NOT NULL REFERENCES experiment(id),
                                        batch_id UUID NOT NULL REFERENCES batch(id),
                                        amount_used NUMERIC(19, 4) NOT NULL
);