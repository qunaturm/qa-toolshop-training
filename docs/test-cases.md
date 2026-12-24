# Тест-кейсы

## Тесты для эндпоинта /users
### API-AUTH-001 — Smoke: Успешная регистрация, логин, и получение информации из профиля пользователя 

| Поле | Значение |
|---|---|
| ID | `API-AUTH-001` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | Auth `/ POST /users/register → POST /users/login → GET /users/me` |
| Приоритет | Critical|
| Тип | Smoke, API |
| Предусловия | -Публичный API доступен; GET /status возвращает 200<br>-Локальный Docker и локальная БД не требуются        |
|      | -Пользователь не создан заранее: уникальный email и остальные тестовые данные генерируются в шаге 1        |
| Тестовые данные | Уникальный email, все остальные данные пользователя валидны  |
| Постусловия / очистка | -|
| Автоматизация | `UserApiTest#userRegisterSuccessfullyAndGetUserProfile`|
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /users/register` с валидными данными пользователя|HTTP `201 Created`, в ответе есть непустой `id` и `email`, совпадающие с переданными в запросе |
| 2 | Отправить `POST /users/login` с валидными пользовательскими данными для входа|HTTP `200 OK`, в ответе есть непустой `access_token`|
| 3 | Отправить `GET /users/me` с токеном авторизации|HTTP `200 OK`, в ответе есть непустой `first_name`, `email`, совпадающие с переданными в запросе на регистрацию юзера|

___

### API-AUTH-002 — Запрос на получение информации о пользователе без access_token возвращает 401 Unauthorized

| Поле | Значение |
|---|---|
| ID | `API-AUTH-002` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | AUTH / `/users/me`|
| Приоритет | Critical|
| Тип | Negative, API |
| Предусловия | -Публичный API доступен; GET /status возвращает 200<br>-Токен авторизации отсутствует      |
| Тестовые данные | -|
| Постусловия / очистка | -|
| Автоматизация | `UserApiTest#getUserInfoWithoutTokenReturns401`|
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `GET /users/me` без токена авторизации|HTTP `401 Unauthorized`, в теле ответа есть поле `message: Unauthorized` |

---

### API-AUTH-003 — Авторизация существующего пользователя с невалидным паролем возвращает 401 Unauthorized

| Поле | Значение |
|---|---|
| ID | `API-AUTH-003` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | AUTH / `/users/login`|
| Приоритет | Critical|
| Тип | Negative|
| Предусловия | -Публичный API доступен; GET /status возвращает 200<br>-Валидные данные для регистрации подготовлены; пользователь создаётся в шаге 1        |
| Тестовые данные | Уникальный email, все данные пользователя, кроме пароля, валидны|
| Постусловия / очистка | -|
| Автоматизация | `UserApiTest#loginWithWrongPasswordReturns401`|
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /users/register` с валидными данными пользователя| HTTP `201 Created`, в ответе есть непустой `id` и `email`, совпадающие с переданными в запросе |
| 2 | Отправить `POST /users/login` с валидной почтой из шага 1 и невалидным паролем| HTTP `401 Unauthorized`, в теле ответа есть поле `error: Unauthorized`|

---

### API-AUTH-004 — Успешная авторизация при использовании логина в отличном регистре

| Поле | Значение |
|---|---|
| ID | `API-AUTH-004` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | AUTH / `/users/login`|
| Приоритет | Major|
| Тип | Positive|
| Предусловия | -Публичный API доступен; GET /status возвращает 200<br>-Валидные данные для регистрации подготовлены; пользователь создаётся в шаге 1 |
| Тестовые данные | Уникальный email, все остальные данные пользователя валидны  |
| Постусловия / очистка | -|
| Автоматизация | `UserApiTest#loginWithUppercaseEmailReturns200`|
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /users/register` с валидными данными пользователя| HTTP `201 Created`, в ответе есть непустой `id` и `email`, совпадающие с переданными в запросе|
| 2 | Отправить `POST /users/login` с email в обратном регистре и валидным паролем| HTTP `200 OK`, в ответе есть непустой `access_token`|

---

### API-AUTH-005 — Регистрация пользователя с невалидным возрастом возвращает 422 Unprocessable Entity

| Поле | Значение |
|---|---|
| ID | `API-AUTH-005` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | AUTH / `/users/register`|
| Приоритет | Critical|
| Тип | Negative|
| Предусловия | -Публичный API доступен; GET /status возвращает 200|
| Тестовые данные | Уникальный email, все данные пользователя, кроме возраста, валидны. Возраст 17 лет  |
| Постусловия / очистка | -|
| Автоматизация | `UserApiTest#registrationWithForbiddenAgeYounger18Returns422`|
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /users/register` с валидными данными пользователя, кроме возраста| HTTP `422 Unprocessable Entity`|

---

### API-AUTH-006 — Авторизация пользователя с несуществующим логином возвращает 401 Unauthorized

| Поле | Значение |
|---|---|
| ID | `API-AUTH-006` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | AUTH / `/users/login`|
| Приоритет | Critical|
| Тип | Negative|
| Предусловия | -Публичный API доступен; GET /status возвращает 200|
| Тестовые данные | Пользователь с тестовым email не существует |
| Постусловия / очистка | -|
| Автоматизация | `UserApiTest#loginWithUnknownEmailReturns401`|
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /users/login` с невалидными данными| HTTP `401 Unauthorized`, в теле ответа есть поле `error: Unauthorized`|

---

### API-AUTH-007 — Регистрация с пустым телом возвращает 422 Unprocessable Entity

| Поле | Значение |
|---|---|
| ID | `API-AUTH-007` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | AUTH / `/users/register`|
| Приоритет | Critical|
| Тип | Negative|
| Предусловия | -Публичный API доступен; GET /status возвращает 200|
| Тестовые данные | - |
| Постусловия / очистка | -|
| Автоматизация | `UserApiTest#registrationWithEmptyBodyReturn422`|
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /users/register` с пустым телом запроса| HTTP `422 Unprocessable Entity`|

---

### API-AUTH-008 — Логин с пустым телом возвращает 401 Unauthorized

| Поле | Значение |
|---|---|
| ID | `API-AUTH-008` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | AUTH / `/users/login`|
| Приоритет | Critical|
| Тип | Negative|
| Предусловия | -Публичный API доступен; GET /status возвращает 200|
| Тестовые данные | - |
| Постусловия / очистка | -|
| Автоматизация | `UserApiTest#loginWithEmptyBodyReturn401`|
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /users/login` с пустым телом запроса| HTTP `401 Unauthorized`, в теле ответа есть поле `error: Unauthorized`|

---

## Тесты для эндпоинта /carts

---

### API-CART-001 — Успешное создание пустой корзины

| Поле | Значение |
|---|---|
| ID | `API-CART-001` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `/carts`|
| Приоритет | Critical|
| Тип | Positive|
| Предусловия | -Публичный API доступен; GET /status возвращает 200|
| Тестовые данные | - |
| Постусловия / очистка | Созданная корзина удалена после теста|
| Автоматизация | `CartApiTest#createCart`|
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /carts`| HTTP `201 Created`, в теле ответа есть непустой `id`|

---

### API-CART-002 — Успешное добавление товара в корзину

| Поле | Значение |
|---|---|
| ID | `API-CART-002` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `/carts/{id}`|
| Приоритет | Critical|
| Тип | Positive|
| Предусловия | -Публичный API доступен; GET /status возвращает 200<br>Получен id любого товара из каталога|
| Тестовые данные | `product_id` любого товара; `quantity = 3`|
| Постусловия / очистка | Созданная корзина удалена после теста|
| Автоматизация | `CartApiTest#addItemToCart`|
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /carts` для создания новой корзины| HTTP `201 Created`, в теле ответа есть непустой `id`|
| 2 | Отправить `POST /carts/{id}`, где `{id}` — id корзины, созданной в шаге 1. В теле запроса указать `product_id` и `quantity`| HTTP `200 OK`, в теле ответа есть поле `result: "item added or updated"` |
| 3 | Отправить `GET /carts/{cartId}`, где `cartId` — id корзины       | HTTP `200 OK`, тело ответа не пустое. Список `cart_items` имеет размер 1;<br/>`cart_items[0].product_id` соответствует `product_id` из шага 2;<br>`cart_items[0].quantity` соответствует `quantuty` |

---

### API-CART-003 — Последовательное добавление одного и того же товара в корзину увеличивает его количество в корзине

| Поле | Значение |
|---|---|
| ID | `API-CART-003` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `/carts/{id}`|
| Приоритет | Critical|
| Тип | Positive|
| Предусловия | -Публичный API доступен; GET /status возвращает 200|
| Тестовые данные | `product_id` любого товара; `quantity = 1`|
| Постусловия / очистка | Созданная корзина удалена после теста|
| Автоматизация | `CartApiTest#addSameItemToCartIncreasesItsQuantity`|
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Последовательно n раз отправить `POST /carts/{id}`, где `{id}` — id корзины из предусловия. В теле запроса указать `product_id` — id товара из каталога — и `quantity` | HTTP `200 OK`, в теле ответа есть поле `result: "item added or updated"` |
| 2 | Отправить `GET /carts/{cartId}`, где `cartId` — id корзины из предусловия | HTTP `200 OK`, тело ответа не пустое. Список `cart_items` имеет размер 1;<br/>`cart_items[0].product_id` соответствует `product_id` из шага 1;<br>`cart_items[0].quantity` соответствует количеству добавленных в корзину товаров в шаге 1 (n единиц) |

---

### API-CART-004 — Успешное изменение количества товара в корзине

| Поле | Значение |
|---|---|
| ID | `API-CART-004` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `PUT /carts/{cartId}/product/quantity` |
| Приоритет | Critical |
| Тип | Positive |
| Предусловия | Публичный API доступен; `GET /status` возвращает 200 |
| Тестовые данные | `product_id` существующего товара; начальное `quantity = 3`; новое `quantity = 5` |
| Постусловия / очистка | Созданная корзина удалена после теста |
| Автоматизация | `CartApiTest#changeItemQuantityInCart` |
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /carts` | HTTP `201 Created`, в теле есть непустой `id` |
| 2 | Отправить `POST /carts/{id}` с `product_id` и `quantity = 3` | HTTP `200 OK`, `result: "item added or updated"` |
| 3 | Отправить `PUT /carts/{cartId}/product/quantity` с `product_id` и `quantity = 5` | HTTP `200 OK`, `result: "item added or updated"` |
| 4 | Отправить `GET /carts/{cartId}` | HTTP `200 OK`; `cart_items` содержит 1 элемент; `product_id` совпадает; `quantity = 5` |

---

### API-CART-005 — Успешное удаление товара из корзины

| Поле | Значение |
|---|---|
| ID | `API-CART-005` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `DELETE /carts/{cartId}/product/{productId}` |
| Приоритет | Critical |
| Тип | Positive |
| Предусловия | Публичный API доступен; `GET /status` возвращает 200 |
| Тестовые данные | `product_id` существующего товара; `quantity = 2` |
| Постусловия / очистка | Созданная корзина удалена после теста |
| Автоматизация | `CartApiTest#deleteItemFromCart` |
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /carts` | HTTP `201 Created`, в теле есть непустой `id` |
| 2 | Отправить `POST /carts/{id}` с `product_id` и `quantity = 2` | HTTP `200 OK`, `result: "item added or updated"` |
| 3 | Отправить `DELETE /carts/{cartId}/product/{productId}` | HTTP `204 No Content` |
| 4 | Отправить `GET /carts/{cartId}` | HTTP `200 OK`; корзина существует; `cart_items` пустой |



---

## Негативные тест-кейсы для /carts

### API-CART-006 — Добавление товара с quantity = 0 возвращает 422

| Поле | Значение |
|---|---|
| ID | `API-CART-006` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `POST /carts/{id}` |
| Приоритет | Major |
| Тип | Negative, Boundary |
| Предусловия | Публичный API доступен; `GET /status` возвращает 200. Создана пустая корзина |
| Тестовые данные | `product_id` существующего товара; `quantity = 0` |
| Постусловия / очистка | Созданная корзина удалена после теста |
| Автоматизация | `CartApiTest#addItemToCartWithZeroQuantityReturns422`  |
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /carts/{cartId}` с `product_id` и `quantity = 0` | HTTP `422 Unprocessable Entity`; ошибка валидации по полю `quantity` |
| 2 | Отправить `GET /carts/{cartId}` | HTTP `200 OK`; `cart_items` пустой — товар не добавлен |

---

### API-CART-007 — Добавление товара с quantity = 100 возвращает 422

| Поле | Значение |
|---|---|
| ID | `API-CART-007` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `POST /carts/{id}` |
| Приоритет | Major |
| Тип | Negative, Boundary |
| Предусловия | Публичный API доступен; `GET /status` возвращает 200. Создана пустая корзина |
| Тестовые данные | `product_id` существующего товара; `quantity = 100` |
| Постусловия / очистка | Созданная корзина удалена после теста |
| Автоматизация | `CartApiTest#addItemToCartWithQuantity100Returns422`  |
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /carts/{cartId}` с `product_id` и `quantity = 100` | HTTP `422 Unprocessable Entity`; ошибка валидации по полю `quantity` |
| 2 | Отправить `GET /carts/{cartId}` | HTTP `200 OK`; `cart_items` пустой — товар не добавлен |

---

### API-CART-008 — Добавление товара без product_id возвращает 422

| Поле | Значение |
|---|---|
| ID | `API-CART-008` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `POST /carts/{id}` |
| Приоритет | Major |
| Тип | Negative |
| Предусловия | Публичный API доступен; `GET /status` возвращает 200. Создана пустая корзина |
| Тестовые данные | В теле запроса только `quantity = 1`, `product_id` отсутствует |
| Постусловия / очистка | Созданная корзина удалена после теста |
| Автоматизация | `CartApiTest#addProductWithoutProductIdReturns422`  |
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /carts/{cartId}` без `product_id`, с `quantity = 1` | HTTP `422 Unprocessable Entity`; ошибка валидации по полю `product_id` |
| 2 | Отправить `GET /carts/{cartId}` | HTTP `200 OK`; `cart_items` пустой |

---

### API-CART-009 — Добавление товара с несуществующим product_id возвращает 422

| Поле | Значение |
|---|---|
| ID | `API-CART-009` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `POST /carts/{id}` |
| Приоритет | Major |
| Тип | Negative |
| Предусловия | Публичный API доступен; `GET /status` возвращает 200. Создана пустая корзина |
| Тестовые данные | `product_id - несуществующий в каталоге id товара`; `quantity = 1` |
| Постусловия / очистка | Созданная корзина удалена после теста |
| Автоматизация | `CartApiTest#addItemWithInvalidIdReturns422`  |
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /carts/{cartId}` с несуществующим `product_id` и `quantity = 1` | HTTP `422 Unprocessable Entity`; ошибка валидации по полю `product_id` |
| 2 | Отправить `GET /carts/{cartId}` | HTTP `200 OK`; `cart_items` пустой |

---

### API-CART-010 — Добавление товара без quantity возвращает 422

| Поле | Значение |
|---|---|
| ID | `API-CART-010` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `POST /carts/{id}` |
| Приоритет | Major |
| Тип | Negative |
| Предусловия | Публичный API доступен; `GET /status` возвращает 200. Создана пустая корзина |
| Тестовые данные | `product_id` существующего товара; `quantity` отсутствует |
| Постусловия / очистка | Созданная корзина удалена после теста |
| Автоматизация | `CartApiTest#addProductWithoutQuantityReturns422`  |
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /carts/{cartId}` с `product_id`, но без `quantity` | HTTP `422 Unprocessable Entity`; ошибка валидации по полю `quantity` |
| 2 | Отправить `GET /carts/{cartId}` | HTTP `200 OK`; `cart_items` пустой |

---

### API-CART-011 — Добавление товара в несуществующую корзину возвращает 404

| Поле | Значение |
|---|---|
| ID | `API-CART-011` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `POST /carts/{id}` |
| Приоритет | Major |
| Тип | Negative |
| Предусловия | Публичный API доступен; `GET /status` возвращает 200. Корзины с указанным `cartId` не существует |
| Тестовые данные | Несуществующий `cartId`; существующий `product_id`; `quantity = 1` |
| Постусловия / очистка | — |
| Автоматизация | `CartApiTest#addItemToInvalidCart`  |
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /carts/{cartId}` с валидными `product_id` и `quantity` | HTTP `404 Not Found`; сообщение о том, что корзина не найдена |

---

### API-CART-012 — Добавление товара с нецелочисленным quantity возвращает 422

| Поле | Значение |
|---|---|
| ID | `API-CART-012` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `POST /carts/{id}` |
| Приоритет | Major |
| Тип | Negative |
| Предусловия | Публичный API доступен; `GET /status` возвращает 200. Создана пустая корзина |
| Тестовые данные | `product_id` существующего товара; `quantity = "abc"` |
| Постусловия / очистка | Созданная корзина удалена после теста |
| Автоматизация | `CartApiTest#addItemWithInvalidQuantity`  |
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `POST /carts/{cartId}` с `product_id` и `quantity = "abc"` | HTTP `422 Unprocessable Entity`; ошибка валидации по полю `quantity` |
| 2 | Отправить `GET /carts/{cartId}` | HTTP `200 OK`; `cart_items` пустой |

---

### API-CART-013 — Изменение quantity на 0 возвращает 422 и не меняет корзину

| Поле | Значение |
|---|---|
| ID | `API-CART-013` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `PUT /carts/{cartId}/product/quantity` |
| Приоритет | Major |
| Тип | Negative, Boundary |
| Предусловия | Публичный API доступен; `GET /status` возвращает 200. Создана корзина с товаром `product_id` в количестве 2 |
| Тестовые данные | Существующие `cartId` и `product_id`; новое `quantity = 0` |
| Постусловия / очистка | Созданная корзина удалена после теста |
| Автоматизация | `CartApiTest#changeItemQuantityToZeroReturns422`  |
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `PUT /carts/{cartId}/product/quantity` с `product_id` и `quantity = 0` | HTTP `422 Unprocessable Entity`; ошибка валидации по полю `quantity` |
| 2 | Отправить `GET /carts/{cartId}` | HTTP `200 OK`; у товара осталось `quantity = 2` |

---

### API-CART-014 — Изменение quantity в несуществующей корзине возвращает 404

| Поле | Значение |
|---|---|
| ID | `API-CART-014` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `PUT /carts/{cartId}/product/quantity` |
| Приоритет | Major |
| Тип | Negative |
| Предусловия | Публичный API доступен; `GET /status` возвращает 200. Корзины с `cartId` не существует |
| Тестовые данные | Несуществующий `cartId`; существующий `product_id`; `quantity = 2` |
| Постусловия / очистка | — |
| Автоматизация | `CartApiTest#changeItemQuantityInUnexistedCartReturns404`  |
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `PUT /carts/{cartId}/product/quantity` с `product_id` и `quantity = 2` | HTTP `404 Not Found`; сообщение о том, что корзина не существует |

---

### API-CART-015 — Получение несуществующей корзины возвращает 404

| Поле | Значение |
|---|---|
| ID | `API-CART-015` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `GET /carts/{cartId}` |
| Приоритет | Major |
| Тип | Negative |
| Предусловия | Публичный API доступен; `GET /status` возвращает 200. Корзины с указанным `cartId` не существует |
| Тестовые данные | Несуществующий `cartId` |
| Постусловия / очистка | — |
| Автоматизация | `CartApiTest#getUnexistedCartReturns404`  |
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `GET /carts/{cartId}` | HTTP `404 Not Found` |

---

### API-CART-016 — Удаление несуществующей корзины возвращает 404

| Поле | Значение |
|---|---|
| ID | `API-CART-016` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `DELETE /carts/{cartId}` |
| Приоритет | Major |
| Тип | Negative |
| Предусловия | Публичный API доступен; `GET /status` возвращает 200. Корзины с указанным `cartId` не существует |
| Тестовые данные | Несуществующий `cartId` |
| Постусловия / очистка | — |
| Автоматизация | `CartApiTest#deleteUnexistedCartReturns404`  |
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `DELETE /carts/{cartId}` | HTTP `404 Not Found` |

---

### API-CART-017 — Удаление товара из несуществующей корзины возвращает 404

| Поле | Значение |
|---|---|
| ID | `API-CART-017` |
| Окружение | Публичный API: `https://api.practicesoftwaretesting.com` |
| Модуль / эндпоинт | CART / `DELETE /carts/{cartId}/product/{productId}` |
| Приоритет | Major |
| Тип | Negative |
| Предусловия | Публичный API доступен; `GET /status` возвращает 200. Корзины с `cartId` не существует; известен `product_id` существующего товара |
| Тестовые данные | Несуществующий `cartId`; существующий `product_id` |
| Постусловия / очистка | — |
| Автоматизация | `CartApiTest#deleteItemFromUnexistedCartReturns404ы`  |
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | Отправить `DELETE /carts/{cartId}/product/{productId}` | HTTP `404 Not Found`; сообщение о том, что корзина не существует |



## Шаблон

### <ID> — <Название тест-кейса>

| Поле | Значение |
|---|---|
| ID | `API-XXX-000` |
| Окружение | |
| Модуль / эндпоинт | |
| Приоритет | Critical / Major / Minor |
| Тип | Positive / Negative / Boundary / Smoke |
| Предусловия | |
| Тестовые данные | |
| Постусловия / очистка | |
| Автоматизация | |
| Трассировка | |

**Шаги:**

| № | Действие | Ожидаемый результат |
|---|---|---|
| 1 | | |
| 2 | | |
| 3 | | |

---
