# Игры Карточного хаба (FastAPI)

Главный проект — хаб (Java). Здесь игры, все они равны между собой:

| Игра     | code        | Страница      | API               |
|----------|-------------|---------------|-------------------|
| Блэкджек | `blackjack` | `/blackjack/` | `/api/blackjack/` |
| Дурак    | `durak`     | `/durak/`     | `/api/durak/`     |

## Локальный запуск

    python -m venv .venv
    source .venv/bin/activate          # Windows: .venv\Scripts\activate
    pip install -r requirements.txt
    pytest
    DEV_MODE=1 uvicorn app.main:app --reload
    # PowerShell: $env:DEV_MODE="1"; uvicorn app.main:app --reload

Без `JAVA_URL` победы печатаются в консоль. API: http://localhost:8000/docs

## Подключение к хабу

1. Один раз зарегистрировать игры и перезапустить Java:
   `psql -d cardgamehub -f db/games.sql`
2. Запустить Python с переменными:
   - `JWT_SECRET` — такой же, как в Java (не короче 32 байт);
   - `SERVICE_KEY` — такой же, как в Java;
   - `JAVA_URL` — например `http://localhost:8080/api/game-results`.
3. Хаб и игры должны быть на одном домене: прокси отправляет адреса из таблицы
   выше в Python, остальное — в Java и фронт.
4. Страница входа хаба после `POST /api/users/login` сохраняет токен:
   `localStorage.setItem("token", data.token)`.
5. Ссылки на главной странице хаба ведут на `/blackjack/` и `/durak/`.

`DEV_MODE=1` отключает вход, на настоящем сервере его не включать.
С `JAVA_URL` в этом режиме победы получает пользователь `DEV_USER_ID` (по умолчанию 1).

## Что получает Java

`POST /api/game-results` с заголовком `X-Service-Key`:

    {"userId": 42, "game": "durak", "sessionId": "<uuid>", "wins": 3}

Отправка происходит по кнопке «Выйти из игры», при закрытии или обновлении
страницы, после 5 минут без ходов и при штатной остановке сервера.

Если Java не приняла результат, он остаётся в очереди и отправляется снова
с тем же `sessionId`, поэтому дважды не засчитывается. Причина видна в консоли:
401 — разные `SERVICE_KEY`, 404 — нет пользователя или игры в базе,
400 — игра выключена или неверные данные.

Очередь и партии хранятся в памяти: запускать одним процессом; при падении
сервера неотправленное пропадёт.

## Новая игра

Папка `app/<code>/` (`logic.py`, `schemas.py`, `service.py`, `router.py`),
страница `static/<code>/index.html`, строка в `GAMES` в `app/main.py`
и строка в `db/games.sql`.
