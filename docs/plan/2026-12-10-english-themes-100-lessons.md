# English IT path: 10 themes × 10 lessons × 10 questions

Decisions: this plan. Owner: techlead. Status: in progress.

## Goal

The English course `english-it` gets 100 lessons (the user calls them "задания"). Each lesson has 10 questions,
in English, with Russian text and explanations. The lessons are grouped into 10 themes about IT situations,
and the path shows them as one long snake, ordered basic → hard inside each theme and theme by theme.

## Rules for every lesson

- Slug: `en-<theme code>-<nn>`, nn = 01..10 (for example `en-memory-01`).
- Title (EN) and titleRu (RU) from the table below. Description and descriptionRu: one sentence each.
- Exactly 10 questions per lesson. Mix types where it fits: CHOICE most of the time, TRANSLATE, WORD_BANK,
  TRANSCRIBE, MATCH, LISTEN. Do not add new types.
- Each CHOICE has exactly one correct option. Correct English. Explanation EN and RU, short.
- TRANSLATE and WORD_BANK accepted answers include natural variants and never a wrong sentence the grader would
  accept (watch apostrophes: the grader drops them).
- Original wording only. No copied material.
- Ordering: lesson 01 is the easiest, lesson 10 the hardest within its theme.

## Themes and lesson titles

### Theme 1 — memory (code `memory`): PC memory
01 What is memory? / Что такое память
02 RAM and storage / ОЗУ и накопители
03 Cache levels / Уровни кэша
04 Virtual memory and swap / Виртуальная память и подкачка
05 Memory leaks in plain English / Утечки памяти простыми словами
06 Symptoms of low memory / Признаки нехватки памяти
07 Upgrading RAM: a short dialogue / Апгрейд ОЗУ: короткий диалог
08 Reading memory usage / Чтение использования памяти
09 Memory limits in containers / Лимиты памяти в контейнерах
10 Memory issue in a team report / Проблема с памятью в отчёте команды

### Theme 2 — hardware (code `hardware`)
01 Computer parts / Части компьютера
02 CPU and cores / Процессор и ядра
03 Graphics cards / Видеокарты
04 Motherboard and ports / Материнская плата и порты
05 Power supply and cooling / Блок питания и охлаждение
06 SSD and HDD / SSD и HDD
07 Keyboard, mouse, monitor / Клавиатура, мышь, монитор
08 Talking about laptop specs / Разговор о характеристиках ноутбука
09 Hardware failures and symptoms / Поломки и симптомы
10 Calling a hardware support line / Звонок в службу поддержки железа

### Theme 3 — software (code `software`)
01 Operating systems / Операционные системы
02 Installing and updating apps / Установка и обновление программ
03 Licenses and free software / Лицензии и бесплатное ПО
04 Bugs and patches / Ошибки и патчи
05 Drivers and compatibility / Драйверы и совместимость
06 Antivirus and updates / Антивирус и обновления
07 Settings and configuration / Настройки и конфигурация
08 Software requirements / Системные требования
09 Versions and releases / Версии и релизы
10 Writing a bug report / Баг-репорт

### Theme 4 — network (code `network`): networks and the internet
01 Router and modem / Роутер и модем
02 Wi-Fi vs Ethernet / Wi-Fi и кабель
03 IP address and DNS / IP-адрес и DNS
04 Ports and firewalls / Порты и файрволы
05 VPN basics / Основы VPN
06 Troubleshooting a slow connection / Медленное соединение
07 Network cables and devices / Сетевые кабели и устройства
08 Shared folders and printers / Общие папки и принтеры
09 Latency and bandwidth / Задержка и пропускная способность
10 Reporting a network outage / Сообщение о сбое сети

### Theme 5 — dev (code `dev`): development workflow
01 Source code and bugs / Исходный код и ошибки
02 Talking about functions / Разговор о функциях
03 Git commands in English / Команды Git на английском
04 Pull requests and reviews / Pull request и ревью
05 Writing tests / Написание тестов
06 Deployments and releases / Деплой и релизы
07 Code comments and docs / Комментарии и документация
08 Code style discussions / Обсуждение стиля кода
09 Debugging sessions / Отладка
10 Refactoring a function / Рефакторинг функции

### Theme 6 — cloud (code `cloud`): servers and cloud
01 Servers and clients / Серверы и клиенты
02 Cloud services basics / Основы облачных сервисов
03 Virtual machines / Виртуальные машины
04 Containers and Docker basics / Контейнеры и Docker
05 Scaling and load / Масштабирование и нагрузка
06 Backups and recovery / Резервные копии и восстановление
07 Monitoring and alerts / Мониторинг и оповещения
08 Server downtime / Простой сервера
09 Cloud costs / Стоимость облака
10 Writing an incident report / Отчёт об инциденте

### Theme 7 — security (code `security`): security basics
01 Passwords and accounts / Пароли и аккаунты
02 Two-factor authentication / Двухфакторная аутентификация
03 Phishing emails / Фишинговые письма
04 Malware and viruses / Вредоносное ПО
05 Encryption basics / Основы шифрования
06 Access rights / Права доступа
07 Security updates / Обновления безопасности
08 Data leaks / Утечки данных
09 Reporting a security incident / Сообщение об инциденте безопасности
10 Security policy talk / Разговор о политике безопасности

### Theme 8 — database (code `database`): databases
01 Tables, rows and columns / Таблицы, строки, столбцы
02 Simple SELECT queries / Простые запросы SELECT
03 Primary and foreign keys / Первичные и внешние ключи
04 Indexes and speed / Индексы и скорость
05 Database backups / Резервные копии БД
06 Transactions basics / Основы транзакций
07 Data types / Типы данных
08 Joins / Соединения
09 Database migrations / Миграции БД
10 Reporting a slow query / Сообщение о медленном запросе

### Theme 9 — mobile (code `mobile`): phones and everyday tech
01 Smartphone settings / Настройки смартфона
02 Apps and permissions / Приложения и разрешения
03 Battery and charging / Батарея и зарядка
04 Storage full message / Сообщение «память заполнена»
05 Tablet vs laptop / Планшет или ноутбук
06 Bluetooth and pairing / Bluetooth и сопряжение
07 Screen problems / Проблемы с экраном
08 Phone updates / Обновления телефона
09 Cloud photo backup / Облачная копия фото
10 Lost device steps / Что делать при потере устройства

### Theme 10 — support (code `support`): IT support and team communication
01 Ticket system basics / Основы системы заявок
02 Describing a problem clearly / Ясное описание проблемы
03 Asking for help politely / Вежливая просьба о помощи
04 Email to the IT team / Письмо в IT-отдел
05 Meetings and status updates / Встречи и статусы
06 Escalating a problem / Эскалация проблемы
07 Onboarding a new colleague / Знакомство с новым коллегой
08 Writing documentation / Написание документации
09 Complaints about IT / Жалобы на IT
10 Closing a ticket / Закрытие заявки

## Structure in code

Each theme is one new Java class in `backend/src/main/java/com/itlingo/content/` exposing
`static final List<StarterContent.StarterTopic> TOPICS`: `ContentEnglishMemory`, `ContentEnglishHardware`,
`ContentEnglishSoftware`, `ContentEnglishNetwork`, `ContentEnglishDev`, `ContentEnglishCloud`,
`ContentEnglishSecurity`, `ContentEnglishDatabase`, `ContentEnglishMobile`, `ContentEnglishSupport`.
The prep branch P1 (senior-dev) creates the empty classes and registers them in `StarterContent.TOPICS`
after the existing topics. Then ten junior branches fill one class each, so they never conflict.

## Waves

- **P1** (senior-dev): empty classes, registration, registry test (all 10 themes, 100 slugs expected once filled).
- **Wave T1–T10** (junior-backend, ten branches in parallel, one per theme). Each agent writes 10 lessons in
  its own file; long files may be written in parts (one method per lesson).
- **Review** per branch (reviewer), then fixes, then merge. Tech lead checks a sample of lessons on the screen.

## Not in this plan

- Changing the path UI layout (check after the content lands; only if a snake does not render 100 nodes well).
- Russian-only or other-language courses.
