# Infrastructure Manager — Java CRUD

Настольное приложение для управления серверной инфраструктурой.

## Стек технологий

- Java 21
- Maven
- Swing
- PostgreSQL 16
- JDBC
- Docker Compose
- JUnit 5
- JaCoCo

## Функциональность

- Создание, просмотр, редактирование и удаление серверов.
- Валидация данных.
- Автоматическая генерация UUID и дат.
- Поиск по названию.
- Фильтрация и сортировка.
- Пагинация.
- Подтверждение удаления.
- Обработка ошибок.

## Запуск

Требуются Java 21+, Maven и Docker Compose.

```bash
docker compose up -d
mvn clean verify
java -jar target/crud-1.0-SNAPSHOT.jar
```

## Архитектура

Проект реализован с использованием MVC.

```text
Main
└── Controller
    ├── View (Swing)
    └── Service
        └── DAO
            └── JDBC
                └── PostgreSQL
```

## Тестирование

Для тестирования используются JUnit 5 и JaCoCo.

```bash
mvn clean verify
```

| Компонент | Покрытие строк |
|---|---:|
| Model | 99,35% |
| DAO | 98,57% |
| Service | 100% |
| **Логика работы с данными** | **99,02%** |

![Отчёт JaCoCo](docs/coverage.png)

## Остановка базы данных

```bash
docker compose stop
```

Данные сохраняются в Docker Volume.
