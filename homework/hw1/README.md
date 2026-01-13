# HW1: Performance Metrics - Домашнее задание

Домашнее задание по теме "Метрики производительности: понимание и измерение"

## Описание проекта

Проект для измерения и сравнения производительности традиционных потоков (ThreadPoolExecutor) и виртуальных потоков (Virtual Threads) в Java 21.

## Требования

- Java 21 или выше
- Maven 3.6+
- Docker и Docker Compose (для Prometheus и Grafana)
- Опционально: Apache Bench (ab) для нагрузочного тестирования

## Структура проекта

```
hw1/
├── src/
│   ├── main/
│   │   ├── java/com/performance/
│   │   │   ├── controller/PerformanceController.java
│   │   │   ├── service/PerformanceService.java
│   │   │   └── Hw1PerformanceMetricsApplication.java
│   │   └── resources/application.properties
│   └── test/
│       └── java/com/performance/benchmark/MapBenchmark.java
├── prometheus/
│   └── prometheus.yml
├── grafana/
│   ├── provisioning/
│   │   ├── datasources/prometheus.yml
│   │   └── dashboards/dashboard.yml
│   └── dashboards/performance-dashboard.json
├── scripts/
│   ├── measure-throughput.sh
│   └── load-test.sh
├── docker-compose.yml
└── pom.xml
```

## Установка и запуск

### 1. Запуск приложения

```bash
cd homework/hw1
mvn clean install
mvn spring-boot:run
```

Приложение будет доступно по адресу: `http://localhost:8080`

### 2. Запуск Prometheus и Grafana

```bash
# Запуск через Docker Compose
docker-compose up -d

# Проверка статуса
docker-compose ps
```

Сервисы будут доступны:
- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000` (логин: admin, пароль: admin)

**Важно:** Если приложение запущено не в Docker, нужно обновить `prometheus.yml`:
- Замените `host.docker.internal:8080` на `localhost:8080` в файле `prometheus/prometheus.yml`

### 3. Проверка работы

1. Проверьте метрики Actuator:
   ```bash
   curl http://localhost:8080/actuator/metrics/http.server.requests
   ```

2. Проверьте Prometheus метрики:
   ```bash
   curl http://localhost:8080/actuator/prometheus
   ```

3. Откройте Grafana и проверьте, что дашборд "HW1 Performance Metrics Dashboard" загружен

## Выполнение измерений

### Измерение пропускной способности

#### Вариант 1: Использование скрипта (автоматический)

```bash
# Для традиционных потоков
./scripts/measure-throughput.sh traditional

# Для виртуальных потоков
./scripts/measure-throughput.sh virtual
```

Скрипт:
1. Получает начальное значение метрики `http.server.requests` count
2. Выполняет долгий запрос на эндпоинт
3. Ждет 10 секунд
4. Получает конечное значение метрики
5. Вычисляет пропускную способность (запросов/сек)
6. Сохраняет результаты в `report/measurements.txt`

#### Вариант 2: Ручное измерение

1. Откройте в браузере: `http://localhost:8080/actuator/metrics/http.server.requests?tag=uri:/api/performance/traditional`
2. Запишите значение `count`
3. Выполните запрос:
   ```bash
   curl http://localhost:8080/api/performance/traditional
   ```
4. Подождите 10 секунд
5. Снова откройте метрику и запишите новое значение `count`
6. Вычислите: `(новый_count - старый_count) / 10` = пропускная способность в запросах/сек

### Нагрузочное тестирование

```bash
# Использование скрипта
./scripts/load-test.sh traditional 100 10
# Параметры: тип_потоков количество_запросов параллелизм

# Или используйте Apache Bench напрямую
ab -n 100 -c 10 http://localhost:8080/api/performance/traditional
ab -n 100 -c 10 http://localhost:8080/api/performance/virtual
```

### Сбор скриншотов Grafana

1. Откройте Grafana: `http://localhost:3000`
2. Войдите (admin/admin)
3. Откройте дашборд "HW1 Performance Metrics Dashboard"
4. Выполните нагрузочное тестирование одного из эндпоинтов
5. **Сразу после тестирования** сделайте скриншот дашборда
6. Сохраните скриншот в `report/screenshots/traditional-threads.png` или `virtual-threads.png`
7. Повторите для второго типа потоков

**Важно:** Делайте скриншоты сразу после выполнения измерений, чтобы данные на графиках соответствовали результатам!

## JMH тесты

### Запуск JMH бенчмарков

```bash
# Сборка проекта с JMH
mvn clean package

# Запуск бенчмарков
java -jar target/benchmarks.jar

# Запуск конкретного бенчмарка
java -jar target/benchmarks.jar MapBenchmark

# Сохранение результатов в файл
java -jar target/benchmarks.jar > report/jmh-results.txt
```

### Параметры JMH

Бенчмарк сравнивает:
- `ConcurrentHashMap` vs `Collections.synchronizedMap(new HashMap<>())`
- Операции: `put`, `get`, `containsKey`
- Размеры мапов: 100, 1000, 10000 элементов

## API Endpoints

### Эндпоинты производительности

- `GET /api/performance/traditional` - Тест с традиционными потоками (ThreadPoolExecutor)
- `GET /api/performance/virtual` - Тест с виртуальными потоками (Thread.ofVirtual())

### Actuator Endpoints

- `GET /actuator/health` - Статус здоровья приложения
- `GET /actuator/metrics` - Список всех метрик
- `GET /actuator/metrics/http.server.requests` - Метрика HTTP запросов
- `GET /actuator/prometheus` - Метрики в формате Prometheus

## Метрики

### Основные метрики для анализа

1. **Rate** - Скорость обработки запросов (requests/second)
   - PromQL: `rate(http_server_requests_seconds_count[1m])`

2. **Duration** - Время выполнения запросов
   - PromQL: `histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[1m]))`

3. **Errors** - Количество ошибок
   - PromQL: `rate(http_server_requests_seconds_count{status=~"5.."}[1m])`

## Остановка сервисов

```bash
# Остановка Docker контейнеров
docker-compose down

# Остановка приложения
# Нажмите Ctrl+C в терминале, где запущено приложение
```

## Следующие шаги

После выполнения всех измерений:

1. Убедитесь, что все скриншоты сохранены в `report/screenshots/`
2. Проверьте результаты измерений в `report/measurements.txt`
3. Проверьте результаты JMH тестов в `report/jmh-results.txt`
4. Подготовьте отчет с описанием метрик, инструментов и результатов

## Troubleshooting

### Prometheus не собирает метрики

1. Проверьте, что приложение запущено: `curl http://localhost:8080/actuator/health`
2. Проверьте конфигурацию в `prometheus/prometheus.yml`
3. Если приложение не в Docker, измените `host.docker.internal` на `localhost`

### Grafana не показывает данные

1. Проверьте, что Prometheus работает: `http://localhost:9090`
2. Проверьте источник данных в Grafana: Configuration → Data Sources
3. Убедитесь, что дашборд использует правильный источник данных

### Скрипты не работают

1. Убедитесь, что скрипты исполняемые: `chmod +x scripts/*.sh`
2. Проверьте, что установлены необходимые утилиты: `curl`, `bc` (для вычислений)
3. На macOS установите `bc`: `brew install bc`

## Контакты и помощь

При возникновении проблем проверьте:
- Логи приложения в консоли
- Логи Docker: `docker-compose logs prometheus` или `docker-compose logs grafana`
- Статус контейнеров: `docker-compose ps`
