# Блэкджек (FastAPI)

    python -m venv .venv
    source .venv/bin/activate          # Windows: .venv\Scripts\activate
    pip install -r requirements.txt
    pytest
    DEV_MODE=1 uvicorn app.main:app --reload
    # PowerShell: $env:DEV_MODE="1"; uvicorn app.main:app --reload

Игра: http://localhost:8000/blackjack/  
API: http://localhost:8000/docs

## Что согласовать с Java
- JWT с алгоритмом HS256, поля `sub` (id пользователя, строка) и `exp`.
- Общий секрет не короче 32 байт в переменной `JWT_SECRET`.
- Страница логина кладёт токен в `localStorage` под ключом `token`.
- Оба сервиса на одном домене: `/api/blackjack/` и `/blackjack/` идут в Python.

`DEV_MODE=1` отключает вход. На настоящем сервере его не включать.

## Результат сессии
По кнопке «Закончить сессию» Python отправляет POST на `JAVA_URL` с заголовком
`X-Service-Key` (переменная `SERVICE_KEY`, такая же в Java):

    {"userId": "42", "game": "blackjack", "wins": 3}

Java проверяет ключ и отвечает кодом 2xx. Без `JAVA_URL` победы печатаются в консоль.
