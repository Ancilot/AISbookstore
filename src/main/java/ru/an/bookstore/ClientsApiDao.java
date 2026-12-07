package ru.an.bookstore;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class ClientsApiDao implements Dao<Clients, Long> {

    private static final Logger log = LoggerFactory.getLogger(ClientsApiDao.class);
    private static final String BASE_URL =
            "http://127.0.0.1:8080/v1/clients";

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Clients findById(Long id) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/" + id))
                    .timeout(Duration.ofSeconds(10))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.error("Ошибка! Получен код {}", response.statusCode());
                return null;
            }
            log.debug("Клиент id={} получен с сервера", id);
            return mapper.readValue(response.body(), Clients.class);
        } catch (IOException | InterruptedException e) {
            log.error("Ошибка получения клиента id={}", id, e);
            return null;
        }
    }

//    @Override
//    public Collection<Clients> findAll() {
//        try {
//            HttpRequest request = HttpRequest.newBuilder()
//                    .uri(URI.create(BASE_URL))
//                    .timeout(Duration.ofSeconds(10))
//                    .header("Accept", "application/json")
//                    .GET()
//                    .build();
//
//            HttpResponse<String> response =
//                    client.send(request, HttpResponse.BodyHandlers.ofString());
//
//            if (response.statusCode() != 200) {
//                log.error("Ошибка! Получен код {}", response.statusCode());
//                return List.of();
//            }
//            // TypeReference обязателен — иначе потеряется информация о типе элементов!
//            ArrayList<Clients> clients = (ArrayList<Clients>) mapper.readValue(
//                    response.body(),
//                    new TypeReference<List<Clients>>() {});
//            return clients;
//        } catch (IOException | InterruptedException e) {
//            log.error("Ошибка получения списка клиентов", e);
//            return List.of();
//        }
//    }


    @Override
    public Collection<Clients> findAll() {
        System.out.println("========== findAll() ==========");
        System.out.println("Отправляем GET-запрос: " + BASE_URL);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL))
                    .timeout(Duration.ofSeconds(10))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            System.out.println("HTTP-запрос создан. Отправляем на сервер...");

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("Ответ от сервера получен!");
            System.out.println("HTTP Status: " + response.statusCode());
            System.out.println("Заголовки ответа: " + response.headers());

            System.out.println("Куда перенаправляет: "
                    + response.headers()
                    .firstValue("location")
                    .orElse("Адрес не указан"));

            System.out.println("Тело ответа:");
            System.out.println(response.body());

            if (response.statusCode() != 200) {
                System.out.println("ОШИБКА: сервер вернул код "
                        + response.statusCode());
                return List.of();
            }

            System.out.println("Преобразуем JSON в список Clients...");

            List<Clients> clients = mapper.readValue(
                    response.body(),
                    new TypeReference<List<Clients>>() {}
            );

            System.out.println("Количество полученных клиентов: "
                    + clients.size());

            for (Clients c : clients) {
                System.out.println(
                        "ID: " + c.getIdClient()
                                + " | Фамилия: " + c.getSurname()
                                + " | Имя: " + c.getNameClient()
                                + " | Отчество: " + c.getPatrontmic()
                                + " | Телефон: " + c.getNumberClient()
                                + " | Email: " + c.getEmail()
                );
            }

            System.out.println("========== findAll() завершён ==========");

            return clients;

        } catch (IOException e) {
            System.out.println("ОШИБКА IOException: " + e.getMessage());
            e.printStackTrace();
            return List.of();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("ОШИБКА: HTTP-запрос был прерван");
            e.printStackTrace();
            return List.of();
        }
    }


    public Collection<Clients> findBySurname(String text) {
        try {
            String encoded = URLEncoder.encode(
                    text, StandardCharsets.UTF_8);

            URI uri = URI.create(
                    BASE_URL + "?surname=" + encoded
            );
            log.debug("Запрос: {}", uri);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(10))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) return List.of();

            return mapper.readValue(
                    response.body(),
                    new TypeReference<List<Clients>>() {});
        } catch (Exception e) {
            log.error("Ошибка поиска клиентов '{}'", text, e);
            return List.of();
        }
    }

    @Override
    public Clients save(Clients entity) {
        try {
            String json = mapper.writeValueAsString(entity); // object -> JSON-строка
            log.debug("Отправка POST: {}", json);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200 && response.statusCode() != 201) {
                log.error("Ошибка создания! Код {}", response.statusCode());
                return entity;
            }
            // сервер вернул созданный объект (с id)
            return mapper.readValue(response.body(), Clients.class);
        } catch (IOException | InterruptedException e) {
            log.error("Ошибка создания клиента", e);
            return entity;
        }
    }

    @Override
    public Clients update(Clients entity) {
        try {
            String json = mapper.writeValueAsString(entity);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/" + entity.getIdClient()))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());
            log.debug("PUT id={}, код {}", entity.getIdClient(), response.statusCode());

            if (response.statusCode() == 200 && !response.body().isBlank()) {
                return mapper.readValue(response.body(), Clients.class);
            }
            return entity;
        } catch (IOException | InterruptedException e) {
            log.error("Ошибка обновления клиента id={}", entity.getIdClient(), e);
            return entity;
        }
    }

    @Override
    public void delete(Clients entity) { deleteById(entity.getIdClient()); }

    @Override
    public void deleteById(Long id) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/" + id))
                    .timeout(Duration.ofSeconds(10))
                    .DELETE()
                    .build();
            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());
            log.info("DELETE id={}, код {}", id, response.statusCode());
        } catch (IOException | InterruptedException e) {
            log.error("Ошибка удаления клиента id={}", id, e);
        }
    }

    public int deleteClientToArchive(Long clientId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/" + clientId))
                    .timeout(Duration.ofSeconds(10))
                    .DELETE()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            log.info("DELETE (архивация) id={}, код {}", clientId, response.statusCode());
            return 1; // Возвращаем 1, чтобы в контроллере сработало уведомление об архивации
        } catch (Exception e) {
            log.error("Ошибка архивации/удаления клиента id={}", clientId, e);
            return 0;
        }
    }

    public List<Clients> search(String searchText) {
        return (List<Clients>) findBySurname(searchText);
    }
}