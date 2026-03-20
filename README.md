# Консольное приложение библиотеки (Java, PostgreSQL)

## Запуск приложения

1. Создать базу данных:

```bash
psql -U postgres -c "CREATE DATABASE book_library_db;"
psql -U postgres -d library_db -c "CREATE EXTENSION IF NOT EXISTS pg_trgm;"
psql -U postgres -d library_db -f sql/schema.sql
```
2. Собрать приложение:

```bash
./gradlew jar
```

3. Запустить приложение:

```bash
java -jar build/libs/book-library.jar
```

## Выполненные требования
- Язык программирования: __Java__
- Работа с __базой данных__ (PostgreSQL) через __JDBC__
- Приложение работает через __консольное меню__
- Данные хранятся в __реляционной базе данных__ PostgreSQL

## Даталогическая схема базы данных
![schema.png](image/schema.png)