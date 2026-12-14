# ITlingo

Веб-приложение для подготовки к IT-собеседованиям в формате Duolingo: регистрация, выбор темы, тесты с
вариантами ответа, XP и дневная серия (огонёк).

## Стек

- **Backend:** Java 17, Spring Boot 3.2, Spring Security (JWT), Spring Data JPA, MySQL 8, Maven.
- **Frontend:** React 19, TypeScript, Vite 8, React Router 7, Protobuf для контента.

## Структура

- `backend/` — сервер (модули `auth`, `content`, `progress`).
- `frontend/` — веб-интерфейс.
- `proto/` — схема Protobuf для ответов с контентом.
- `docs/adr/` — архитектурные решения.
- `design/` — макеты экранов.
- `scripts/` — проверка запуска бэкенда (`smoke-backend.sh`) и визуальная проверка (`visual-check.mjs`).

## Быстрый запуск (разработка)

Нужны JDK 17, Maven, Node.js 22 и MySQL 8 на `localhost:3306` (пользователь `root`, пароль `root` — только для
локальной разработки; база `itlingo` создаётся автоматически).

```bash
# бэкенд (порт 8081)
cd backend && mvn spring-boot:run

# фронтенд (порт 5173), в другом терминале
cd frontend && npm ci && npm run dev
```

Открыть `http://localhost:5173`.

Проверки:

```bash
cd backend && mvn -B clean verify
cd frontend && npm run lint && npm run build
```

## Переменные окружения

Все необязательны для локальной работы. Вход через Google требует `GOOGLE_CLIENT_ID` и `GOOGLE_CLIENT_SECRET`;
секрет задаётся только через окружение и не хранится в репозитории. Остальные переменные перечислены в
`backend/src/main/resources/application.yml`.
