#!/bin/bash
set -e

lein deps
lein uberjar

# Leiningen обычно кладёт standalone jar в target/uberjar/.
# Копируем его также в target/, чтобы команда запуска совпадала с ТЗ.
cp target/uberjar/url-shortener-0.1.0-standalone.jar target/url-shortener-0.1.0-standalone.jar

echo "Сборка завершена!"
echo ""
echo "Запуск сервера: java -jar target/url-shortener-0.1.0-standalone.jar 8080"
echo "Запуск клиента: java -jar target/url-shortener-0.1.0-standalone.jar"
