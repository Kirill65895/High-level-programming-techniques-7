# Access Control CLI — лабораторные №2–7

Консольное Kotlin-приложение контроля доступа к ресурсам. Текущая версия использует Spring Boot только как IoC/DI-контейнер и Maven для сборки. Web/MVC/REST не используются.

## Требования
- JDK 17 или новее
- Maven 3.9.11 (или Maven Wrapper `mvnw` / `mvnw.cmd`)
- Доступ к Maven Central при первой сборке для загрузки зависимостей.

## Сборка и тестирование

```bash
./mvnw clean test
./mvnw package
```

## База данных

```bash
./scripts/init-db.sh
```

H2 file database хранится локально в `data/accessdb`. Начальные SQL-скрипты находятся в `scripts/init.sql` и `scripts/fill.sql`.

## Запуск

```bash
./scripts/run.sh --login alice --password qwerty --action read --resource A.B.C --volume 10
echo $?
```

Формат аргументов и коды возврата 0–10 сохранены. При `--help` выводится справка. Прочие логи пишутся только в `logs/application.log`.

## Полезные команды

```bash
./scripts/test.sh
./scripts/build.sh
./scripts/e2e-test.sh
```

Подробности миграции: [doc/lab7/migration-plan.md](doc/lab7/migration-plan.md).
SQL-модель лабораторной №6: [doc/lab6/sql-plan.md](doc/lab6/sql-plan.md).
