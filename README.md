## Цель работы
Изучить способы работы с REST API из сторонних приложений: научиться получать JSON-данные от сервера, десериализовать их в объекты сущностей с помощью библиотеки Jackson, а также отправлять JSON на сервер (POST/PUT/DELETE) и отображать полученные данные в компоненте TableView JavaFX-приложения.

## Архитектура проекта
- **Стек:**Spring Boot 3, REST API, JavaFX
- **СУБД:** PostgreSQL
- **Основные слои:** 
  - Controller (endpoints)
  - Service (бизнес-логика над клиентами)
  - Repository (методы для получения данных)
  - DAO в JavaFX (ClientsApiDao — HTTP-клиент к серверу)
  - Entity (JPA-сущность Client)
- **Ключевые аннотации:**  
    - @RestController,
    - @RequestMapping,
    - @GetMapping,
    - @PostMapping,
    - @PutMapping,
    - @DeleteMapping,
    - @PathVariable,
    - @RequestParam,
    - @RequestBody,
    - @Entity,
    - @Id,
    - @GeneratedValue,
    - @ManyToOne,
    - @Column
- **Описание моделей данных и DT в Spring**
    -  Clients — клиент книжного магазина (idClient, surname, nameClient, patrontmic, numberClient, email).
    -  ClientDTO — данные для создания/изменения клиента.
- **Описание моделей данных и DTO в JavaFX приложении**
    - Clients — POJO-модель на клиенте, полностью повторяет структуру JSON-ответа сервера: поля idClient, surname, nameClient, patrontmic, numberClient, email + геттеры/сеттеры и пустой конструктор
- **Какие Dao из JavaFX приложения были изменены для работы с внешним сервисом**
    - ClientsDAO заменён на ClientsApiDao implements Dao<Clients, Long> — HTTP-клиент к внешнему REST API http://127.0.0.1:8080/v1/clients. 

## Алгоритм работы
   - Сущность Clients (@Entity, @Table(name = "clients")) маппится на таблицу clients.
   - ClientsRepository (JpaRepository<Clients, Long>) содержит findBySurnameContainingIgnoreCase(...) для поиска по фамилии.
   - ClientsService (@Service) реализует CRUD и поиск: findById, findAll, searchBySurname, save, update, deleteById.
   - ClientsRestController (@RestController, @RequestMapping("/v1/clients")) отдаёт endpoints:
     - GET /v1/clients/{id} — клиент по ID (200 / 404);
     - GET /v1/clients — список клиентов;
     - POST /v1/clients — создание (201 + объект с idClient);
     - PUT /v1/clients/{id} — изменение (200 / 404);
     - DELETE /v1/clients/{id} — удаление (204 / 404).
    - На клиенте (JavaFX) ClientController переключён с локального ClientsDAO на ClientsApiDao, который обращается к этим endpoints через HttpClient, а JSON <-> Clients преобразует ObjectMapper (Jackson).
    - Данные отображаются в TableView<Clients>; findAll() заполняет ObservableList.
    - Записи сохраняются в PostgreSQL, клиент корректно получает/создаёт/изменяет/удаляет данные через API.

## Скриншоты результатов тестирования
  
  ### Добавление клиента
  ![Добавление клиента](Screenshots/Добавление.png)
  
  ### Список после добавления
  ![Список после добавления](<Screenshots/После добавления.png>)
  
  ### Редактирование клиента
  ![Редактирование клиента](Screenshots/Редактирование.png)
  
  ### Список после редактирование клиента
  ![Список после редактирование клиента](<Screenshots/После редактирования.png>)
  
  ### Список после удаления клиента
  ![ Список после удаления клиента](<Screenshots/После удаления.png>)
