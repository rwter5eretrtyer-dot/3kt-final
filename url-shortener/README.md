# URL Shortener

Небольшой учебный проект на Clojure: сервер сокращает URL, а клиент работает через меню в терминале.

## Что используется

- Clojure
- Leiningen
- Ring
- Korma
- SQLite
- clj-http

## Сборка

```bash
chmod +x build.sh
./build.sh
```

## Запуск сервера

```bash
java -jar target/url-shortener-0.1.0-standalone.jar 8080
```

После запуска рядом с проектом создаётся файл базы данных `url_shortener.db`.

## Запуск клиента

В другом терминале:

```bash
java -jar target/url-shortener-0.1.0-standalone.jar
```

## Меню клиента

```text
1. Создать
2. Показать
3. Изменить
4. Удалить
5. Выйти
```

## Формат API

```text
POST /normal-url
GET /short-url
PUT /short-url/normal-url
DELETE /short-url
```

Обычный URL перед отправкой кодируется, потому что в нём могут быть символы `/`, `?`, `&` и другие символы, которые мешают передавать его прямо в path.

## Пример

```text
Выберите действие: 1
Введите обычный URL для сокращения:
  > https://www.example.com/very/long/url/path

Отправка запроса...
Ответ: aB12cd34
```
