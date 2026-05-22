# KBTU Research University System (v2)

## Build & Run
```bash
chmod +x build.sh && ./build.sh
```

## Архитектура
```
src/university/
├── Main.java                     # Демо, разбито на demoXxx() методы
├── enums/                        # 11 енумов
├── exceptions/                   # 4 кастомных исключения
│   ├── LowHIndexException
│   ├── NotAResearcherException
│   ├── CreditLimitExceededException     [NEW]
│   └── MaxFailuresReachedException      [NEW]
├── interfaces/                   # Researcher, Subscribable, Reportable
├── models/                       # Все доменные классы
└── patterns/
    ├── Database.java             # Singleton + сериализация
    ├── UserFactory.java          # Factory
    └── Localization.java         # [NEW] EN/RU/KZ переводы
```

## Паттерны (4)
1. **Singleton** — `Database` (с `readResolve()` для безопасной сериализации)
2. **Factory** — `UserFactory`
3. **Observer** — `UniversityJournal` + интерфейс `Subscribable`; новые журналы появляются в runtime
4. **Mixin (Decorator-light)** — `ResearcherMixin` (Teacher/Student опционально приобретают Researcher capability)

## Что улучшено по сравнению с v1
| # | Проблема v1 | Исправление v2 |
|---|---|---|
| 1 | `topCitedResearcherBySchool` для Teacher всегда возвращал true — фильтр по школе не работал | Добавлено поле `Faculty` в Teacher и ResearcherEmployee, фильтр работает корректно |
| 2 | `switchLanguage` менял только поле, никакого реального i18n | Добавлен `Localization.t(key, lang)` с таблицей переводов EN/RU/KZ; transcript локализуется |
| 3 | Превышение 21 кредита — просто println | `CreditLimitExceededException`, бросается из `registerToCourse` |
| 4 | 3+ фейла — просто println | `MaxFailuresReachedException` |
| 5 | Admin actionLog в Main был пустой — `db.addUser` напрямую | Main теперь использует `admin.createTeacher/Manager/Student` — лог наполняется |
| 6 | "from time to time new journals appear" — не было в демо | Создаётся второй журнал ("Oil & Gas Quarterly") в runtime |
| 7 | `Mark.convertToGPA` возвращал String → парсинг в double | Возвращает double напрямую |
| 8 | Мёртвый код в `ResearchProject.addParticipant` | Упрощено |
| 9 | Утечка внутренней реализации: публичный `getResearchMixin()` | Удалён; клиенты используют интерфейс `Researcher` |
| 10 | Линейный Main на 240 строк | Разбит на demoXxx() методы — проще на защите |
| 11 | Геттеры возвращали ссылки на внутренние коллекции | `Collections.unmodifiableList(...)` |

## Покрытие требований ТЗ
- ✅ Все 16 обязательных классов, абстрактные классы (User, Employee), 3 интерфейса, 11 енумов, 4 исключения
- ✅ Аутентификация, смена пароля
- ✅ Реальная локализация EN/RU/KZ
- ✅ Course registration с проверкой 21 кредит и 3 фейлов (через exceptions)
- ✅ Mark = 1AT(30) + 2AT(30) + final(40)
- ✅ Lessons LECTURE + PRACTICE с разными преподами на одном курсе
- ✅ Major/Minor/FreeElective; OilGas курс для FIT-студента как FE
- ✅ Researcher: Professor/Master/PhD всегда; Teacher/Student опционально; ResearcherEmployee — без teacher/student роли
- ✅ calculateHIndex(), printPapers(Comparator), getCitation(PLAIN_TEXT|BIBTEX)
- ✅ LowHIndexException при h<3; NotAResearcherException
- ✅ News с пиннингом "Research"; авто-новости при публикации и top cited
- ✅ Top cited researcher по школе и году (фикс)
- ✅ UniversityJournal: подписка любых юзеров + runtime создание новых
- ✅ TechSupport workflow NEW → VIEWED → ACCEPTED/REJECTED → DONE
- ✅ StudentOrganization (member/head)
- ✅ Сериализация
- ✅ Admin actionLog реально наполняется

## Возможные расширения (бонусные)
- Schedule generation (room load, conflict detection)
- Attendance tracking
- Builder pattern для ResearchPaper (как 5-й паттерн)
- Advanced regex search
- Recommendation letters
