# Сервис сравнения геокодеров

## Требования:
*   Docker и Docker Compose установлены и работают.
*   [Получены API-ключи](https://developer.tech.yandex.ru/services/) от Yandex Maps и [от Dadata](https://dadata.ru/api/clean/).
*   Java 17+ и Maven установлены локально.
*   Git установлен.

## 1. Клонируйте репозиторий
    git clone https://github.com/dkochanovskiy/address-distance-service.git && cd address-distance-service/

## 2. Создайте файл .env
В корне проекта создайте файл .env и добавьте ваши токены:
* YANDEX_TOKEN=ваш_токен_яндекса_из_pom.xml_или_переменной_среды_сервера_здесь_не_нужен_если_в_pom.xml_есть_свойство_yandex-token_
* DADATA_TOKEN=ваш_токен_dadata_из_pom.xml_или_переменной_среды_сервера_здесь_не_нужен_если_в_pom.xml_есть_свойство_dadata-token_

## 3. Соберите проект
    mvn clean package -DskipTests=true # Собирает .jar файл в папке target/

## 4. Запустите приложение с помощью Docker Compose
Эта команда соберет Docker-образ вашего приложения и запустит его вместе с MySQL:

    docker compose up --build -d # Флаг --build пересоберет образ приложения из Dockerfile.

## 5. Проверьте работу API
Отправьте POST-запрос на эндпоинт сравнения адресов:

    curl -X POST http://localhost:8080/api/v1/geo/compare \
    -H "Content-Type: application/json" \
    -d '{"address": "Москва, Красная площадь"}'

## 6. Остановка
Когда закончите работу, остановите контейнеры:

    docker compose down -v # Флаг -v удалит данные базы данных MySQL. Без него данные сохранятся.