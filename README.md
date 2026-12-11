# Spring Data JPA

> Краткая сводка теории для быстрого повторения и подготовки к собеседованиям.

## Содержание
- [Иерархия технологий](#иерархия-технологий)
- [Зачем JPA](#зачем-jpa)
- [EntityManager и Persistence Context](#entitymanager-и-persistence-context)
- [Сущности и маппинг](#сущности-и-маппинг)
- [Жизненный цикл сущности](#жизненный-цикл-сущности)
- [Связи между сущностями](#связи-между-сущностями)
- [LAZY / EAGER / прокси](#lazy--eager--прокси)
- [Запросы JPQL и альтернативы](#запросы-jpql-и-альтернативы)
- [Spring Data репозитории](#spring-data-репозитории)
- [Транзакции](#транзакции)
- [Ограничения и блокировки](#ограничения-и-блокировки)
- [Схема и миграции](#схема-и-миграции)
- [Тестирование](#тестирование)
- [Топ-10 правил](#топ-10-правил)
- [Частые ошибки](#частые-ошибки)
- 

---

## Иерархия технологий

```
JDBC → JPA (спецификация) → Hibernate (реализация) → Spring Data JPA (надстройка)
```

- **JDBC** — низкоуровневый API, ручной SQL и маппинг.
- **JPA** — спецификация (интерфейсы, правила).
- **Hibernate** — самая популярная реализация JPA.
- **Spring Data JPA** — надстройка, генерирует реализации репозиториев.

---

## Зачем JPA

**Даёт:**
- Абстракцию над SQL, единый API для разных СУБД.
- Меньше boilerplate (маппинг `ResultSet ↔ Object`).
- Persistence Context + dirty checking — автоматический `UPDATE`.
- Unit of Work — отслеживание изменений в рамках транзакции.

**Уместно:** CRUD, бизнес-модели, транзакционные операции.
**Неуместно:** тяжёлые аналитические отчёты, массовые ETL-загрузки.

---

## EntityManager и Persistence Context

- **EntityManager (EM)** — фасад к Persistence Context.
- **Persistence Context** — кэш 1-го уровня + identity map.
- В Spring EM привязан к потоку (ThreadLocal) внутри `@Transactional`.
- Исключения JPA транслируются в `DataAccessException` (Spring).

**Операции EM:**

| Метод | Действие |
|---|---|
| `persist` | INSERT, объект → managed |
| `find` | SELECT или из кэша |
| `merge` | Копия detached → managed |
| `remove` | DELETE при flush |
| `flush` | Синхронизация с БД (SQL сейчас) |
| `clear` | Очистка контекста (все → detached) |
| `refresh` | Перечитать из БД |

---

## Сущности и маппинг

```java
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING) // ВСЕГДА STRING, не ORDINAL
    @Column(nullable = false)
    private Role role;

    @Lob
    private byte[] avatar;
}
```

### @GeneratedValue — стратегии

| Стратегия | Описание |
|---|---|
| `IDENTITY` | Автоинкремент БД. Не батчится. |
| `SEQUENCE` | Последовательность. Лучший для батчинга. |
| `TABLE` | Отдельная таблица-счётчик. Медленно. |
| `UUID` | Генерация UUID (Hibernate 6+). |

### Дополнительно

- **Value objects:** `@Embeddable` + `@Embedded` (например, Address).
- **Кастомные типы:** `@Converter` (например, Money, JSON-строки).
- **Обязателен no-arg конструктор** — Hibernate создаёт объекты через рефлексию.

---

## Жизненный цикл сущности

```
transient → managed → detached → removed
```

| Состояние | В БД | В Persistence Context |
|---|---|---|
| **transient** | нет | нет |
| **managed** | да | да |
| **detached** | да | нет |
| **removed** | будет удалён | да |

### Переходы

```java
@Service
public class UserService {

    @PersistenceContext
    private EntityManager em; // Spring подставит прокси

    @Transactional
    public void doWork() {
        User u = new User();     // transient
        em.persist(u);           // → managed
        em.detach(u);            // → detached
        em.merge(u);             // → managed (возвращает копию!)
        em.remove(u);            // → removed
    }
}
```

### Dirty checking

Managed-объект изменён → при flush Hibernate генерирует `UPDATE`.
`save()` / `update()` **не нужны**.

```java
@Transactional
public void rename(Long id, String name) {
    User u = em.find(User.class, id); // snapshot
    u.setName(name);                  // изменение
    // commit → UPDATE users SET name=? WHERE id=?
}
```

### Flush

**Когда происходит:**
- Перед commit транзакции.
- Перед выполнением JPQL-запроса.
- При явном `em.flush()`.

**FlushMode:** `AUTO` (по умолчанию), `COMMIT`, `MANUAL`.

### merge vs persist

- `persist` — для **новых** сущностей.
- `merge` — для **detached**; делает SELECT, копирует состояние, возвращает **новый** managed-объект.
- ⚠️ `merge` затирает отсутствующие поля `null` — используй DTO.

---

## Связи между сущностями

| Связь | Дефолт fetch | Где хранится FK |
|---|---|---|
| `@ManyToOne` | **EAGER** | На этой стороне |
| `@OneToOne` | **EAGER** | На этой стороне |
| `@OneToMany` | LAZY | На стороне ManyToOne |
| `@ManyToMany` | LAZY | В join-таблице |

### Пример

```java
@Entity
public class Order {
    @Id private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}

@Entity
public class User {
    @Id private Long id;

    @OneToMany(mappedBy = "user",
               cascade = CascadeType.ALL,
               orphanRemoval = true)
    private List<Order> orders = new ArrayList<>();

    // вспомогательный метод — синхронизация обеих сторон
    public void addOrder(Order order) {
        orders.add(order);
        order.setUser(this);
    }
}
```

### Правила

- **Владелец связи** — сторона с FK. Обратная — `mappedBy`.
- **Каскады:** `ALL`, `PERSIST`, `REMOVE`, `MERGE`.
- **`orphanRemoval = true`** — удаление ребёнка при удалении из коллекции.
- ⚠️ `CascadeType.ALL` на `@ManyToMany` — почти всегда плохо.

---

## LAZY / EAGER / прокси

### Правило

> **Всегда явно ставь `LAZY`**, даже там, где EAGER по умолчанию.

### Прокси

Hibernate создаёт подкласс-прокси, который грузит данные при первом обращении к полю.

```java
Order o = em.find(Order.class, 1L);
User u = o.getUser();      // прокси, SQL ещё не пошёл
String n = u.getName();    // здесь SELECT
```

### LazyInitializationException

Возникает при обращении к LAZY-полю **вне транзакции** (EM закрыт).

**Способы избежать:**
1. Доступ к LAZY-полям внутри `@Transactional`.
2. `JOIN FETCH` в JPQL.
3. DTO-проекции (не тащить сущности наружу).
4. `OpenEntityManagerInView` — маскирует проблему, использовать осторожно.

```java
@Query("SELECT o FROM Order o JOIN FETCH o.user WHERE o.id = :id")
Order findWithUser(@Param("id") Long id);
```

---

## Запросы JPQL и альтернативы

**JPQL** — над сущностями (классы, поля).
**Native SQL** — над таблицами.

```java
// JPQL
@Query("SELECT u FROM User u WHERE u.name = :name")
List<User> findByName(@Param("name") String name);

// Native
@Query(value = "SELECT * FROM users WHERE full_name = :name",
       nativeQuery = true)
List<User> findByNameNative(@Param("name") String name);
```

### Пагинация

```java
Query q = em.createQuery("SELECT u FROM User u ORDER BY u.name");
q.setFirstResult(offset);  // OFFSET
q.setMaxResults(limit);    // LIMIT
```

Для подсчёта total нужен отдельный `COUNT`-запрос.

### Derived queries

```
findByName
findByNameAndAge
findByAgeGreaterThan
findByNameContainingIgnoreCase
findByAgeBetween
findByNameIn
findByActiveTrue
findTop10ByOrderByCreatedAtDesc
```

**Ключевые слова:** `And`, `Or`, `Between`, `LessThan`, `GreaterThan`, `Like`, `Containing`, `In`, `Exists`, `True/False`, `OrderBy`, `Top`/`First`.

---

## Spring Data репозитории

### Базовые интерфейсы

| Интерфейс | Что даёт |
|---|---|
| `CrudRepository<T, ID>` | Базовый CRUD |
| `PagingAndSortingRepository<T, ID>` | Пагинация, сортировка |
| `JpaRepository<T, ID>` | + `flush`, batch, `getReferenceById` |

### Проекции

```java
// Интерфейсная
public interface UserNameOnly {
    String getName();
}
List<UserNameOnly> findAllProjectedBy();

// DTO через конструктор
@Query("SELECT new com.example.UserDto(u.id, u.name) FROM User u")
List<UserDto> findAllDtos();
```

### Пагинация и сортировка

```java
Page<User> findByAgeGreaterThan(int age, Pageable pageable);

Page<User> page = repo.findByAgeGreaterThan(
    18,
    PageRequest.of(0, 10, Sort.by("name").ascending())
);

page.getContent();       // List<User>
page.getTotalElements(); // всего
page.getTotalPages();    // страниц
```

> ⚠️ Сортировка должна быть **стабильной** — добавляй уникальное поле (например, `id`), иначе порядок между страницами может «прыгать».

---

## Транзакции

- `@Transactional` ставится на **сервисный слой**.
- `readOnly = true` — для чтения, отключает dirty checking.
- **Rollback:**
    - `RuntimeException` / `Error` — откат (по умолчанию).
    - Checked-исключения — **не откатывают** (можно `rollbackFor`).
- **Не глотать исключения** внутри `@Transactional` — иначе rollback не сработает.
- Изменения видны сразу внутри контекста; другим — только после commit.

```java
@Service
public class UserService {

    @Transactional(readOnly = true)
    public User getUser(Long id) {
        return repo.findById(id).orElseThrow();
    }

    @Transactional
    public void update(Long id, String name) {
        User u = repo.findById(id).orElseThrow();
        u.setName(name);
        // commit при выходе из метода
    }
}
```

---

## Ограничения и блокировки

- **БД — последняя линия обороны:** `PK`, `FK`, `UNIQUE`, `CHECK`.
- **Jakarta Validation:** `@NotBlank`, `@Email`, `@Min`, `@Size` + `@Valid`.

```java
@Entity
public class User {
    @NotBlank @Size(max = 100)
    private String name;

    @Email @NotNull
    private String email;

    @Min(0)
    private int age;
}
```

- **Оптимистическая блокировка** — `@Version`:

```java
@Entity
public class Account {
    @Id private Long id;
    @Version private Long version; // Hibernate управляет сам
    private BigDecimal balance;
}
```

Hibernate добавит `WHERE id = ? AND version = ?`. При параллельном изменении → `OptimisticLockException`.

---

## Схема и миграции

### spring.jpa.hibernate.ddl-auto

| Значение | Когда использовать |
|---|---|
| `none` | Прод (рекомендуется) |
| `validate` | Прод (проверка соответствия) |
| `update` | Только локально (опасно) |
| `create` / `create-drop` | Тесты |

> ❌ **`ddl-auto` в проде использовать нельзя** — можно потерять данные.

### Правильный путь — миграции

**Flyway / Liquibase:**

```sql
-- V1__create_users.sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);
```

Flyway применяет миграции по порядку и ведёт таблицу `flyway_schema_history`.

### Именование

Hibernate по умолчанию переводит `camelCase` → `snake_case`.
Настраивается через `PhysicalNamingStrategy` / `ImplicitNamingStrategy`.

---

## Тестирование

```java
@DataJpaTest
class UserRepositoryTest {

    @Autowired private TestEntityManager em;
    @Autowired private UserRepository repo;

    @Test
    void shouldFindByName() {
        User u = new User();
        u.setName("Bob");
        em.persistAndFlush(u);

        List<User> found = repo.findByName("Bob");
        assertThat(found).hasSize(1);
    }
}
```

- **`@DataJpaTest`** — slice-тест, поднимает только JPA-часть.
- **`TestEntityManager`** — обёртка над EM для тестов.
- Транзакция **откатывается** после каждого теста.

### БД для тестов

| Вариант | Плюсы | Минусы |
|---|---|---|
| **H2** | Быстро | Другая СУБД, поведение отличается |
| **Testcontainers** | Реальная СУБД (PostgreSQL, MySQL) | Медленнее, нужен Docker |

> Рекомендуется **Testcontainers** для интеграционных тестов.

### Фикстуры

- `@Sql("/test-data.sql")` — выполнить SQL перед тестом.
- Фабрики сущностей — методы создания объектов с дефолтными полями.

---

## Топ-10 правил

1. Всегда явно ставь `LAZY` для связей.
2. Не зови `save()` для managed-объекта — dirty checking сам.
3. `merge` возвращает **новый** объект, detached не меняется.
4. `@Enumerated(STRING)`, **не** ORDINAL.
5. `JOIN FETCH` против N+1 и `LazyInitializationException`.
6. `@Transactional` — на сервисе, не на репозитории.
7. Не глотать исключения внутри `@Transactional`.
8. `ddl-auto` в проде = боль. Только миграции (Flyway/Liquibase).
9. Сортировка в пагинации — со стабильным полем (`id`).
10. Тесты — `@DataJpaTest` + Testcontainers для реализма.

---

## Частые ошибки

| Ошибка | Причина | Решение |
|---|---|---|
| `LazyInitializationException` | Доступ к LAZY вне транзакции | `JOIN FETCH`, DTO, держать в `@Transactional` |
| **N+1** | Цикл по сущностям с LAZY-связью | `JOIN FETCH`, `@EntityGraph`, `@BatchSize` |
| `merge` затирает поля `null` | Неполный detached-объект | Использовать DTO, обновлять поля вручную |
| Неожиданный commit | Проглоченное исключение внутри `@Transactional` | Пробрасывать исключение |
| Удаление чужих данных | `CascadeType.ALL` на `@ManyToMany` | Управлять связями вручную |
| Сломанный порядок страниц | Нестабильная сортировка | Добавить `id` в `Sort` |
| Данные теряются в проде | `ddl-auto=update` | Миграции Flyway/Liquibase |

---

## Просмотр базы данных PostgreSQL через командную строку (psql в Docker)

### Подключение

Контейнер с Postgres должен быть запущен (проверка: `docker ps`, статус `Up`).

Подключаемся к psql **внутри контейнера**:

```bash
docker exec -it chapter10-db psql -U app -d chapter10
```

Где:
- `chapter10-db` — имя контейнера;
- `-U app` — пользователь БД;
- `-d chapter10` — имя базы данных.

После подключения появится приглашение вида:

```
chapter10=#
```

### Основные команды psql (метакоманды, начинаются с `\`)

| Команда | Что делает |
|---|---|
| `\dt` | Список всех таблиц |
| `\d имя_таблицы` | Структура таблицы (колонки, типы, PK/FK) |
| `\l` | Список всех баз данных |
| `\x` | Переключить расширенный вывод (удобно для широких таблиц) |
| `\q` | Выход из psql |
| `\?` | Справка по метакомандам |
| `\h` | Справка по SQL-командам |

### SQL-запросы

Любой SQL выполняется прямо в psql, запрос завершается `;`:

```sql
-- все таблицы и количество строк в них
select relname as table, n_live_tup as rows
from pg_stat_user_tables
order by n_live_tup desc;

-- содержимое таблиц
select * from customers;
select * from authors;
select * from books;
select * from orders;
select * from order_lines;
select * from accounts;

-- книги вместе с автором (join по FK)
select b.id, b.title, a.name as author
from books b
join authors a on a.id = b.author_id;

-- строки конкретного заказа
select * from order_lines where order_id = 1;
```

### Пример сессии

```bash
$ docker exec -it chapter10-db psql -U app -d chapter10

chapter10=# \dt
             List of relations
 Schema |    Name     | Type  | Owner
--------+-------------+-------+-------
 public | accounts    | table | app
 public | authors     | table | app
 public | books       | table | app
 public | customers   | table | app
 public | order_lines | table | app
 public | orders      | table | app

chapter10=# select * from customers;
 id |      email      |     name
----+-----------------+---------------
  1 | ksenia@example.com | Ksenia

chapter10=# \q
```

### Полезные приёмы

**Выполнить один запрос, не заходя в psql:**

```bash
docker exec -it chapter10-db psql -U app -d chapter10 -c "select * from customers;"
```

**Красивый вывод широких таблиц (расширенный режим):**

```bash
docker exec -it chapter10-db psql -U app -d chapter10 -c "\x on" -c "select * from orders;"
```

**Сохранить результат запроса в CSV:**

```bash
docker exec -it chapter10-db psql -U app -d chapter10 \
  -c "\copy (select * from customers) to 'customers.csv' with csv header"
```

Файл появится внутри контейнера; скопировать наружу:

```bash
docker cp chapter10-db:customers.csv .
```

### Частые проблемы

| Проблема | Решение |
|---|---|
| `No such container` | Контейнер не запущен или другое имя — проверь `docker ps -a` |
| Контейнер остановлен | `docker start chapter10-db` |
| `FATAL: database "chapter10" does not exist` | Неверное имя БД — посмотри список: `\l` |
| Кириллица кракозябрами (Windows) | `chcp 65001` перед подключением — проблема только отображения |


---

## Полезные ссылки

- [Spring Data JPA — официальная документация](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Hibernate ORM User Guide](https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html)
- [Baeldung — Spring Data JPA](https://www.baeldung.com/the-persistence-layer-with-spring-data-jpa)
- [Vlad Mihalcea — блог о Hibernate](https://vladmihalcea.com/)