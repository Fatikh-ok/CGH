# Блэкджек (FastAPI)

    python -m venv .venv
    source .venv/bin/activate          # Windows: .venv\Scripts\activate
    pip install -r requirements.txt
    pytest
    set DEV_MODE=1 
    uvicorn app.main:app --reload
    # PowerShell: $env:DEV_MODE="1"; uvicorn app.main:app --reload

Игра: http://localhost:8000/blackjack/  
API: http://localhost:8000/docs

## Что согласовать с Java
- JWT с алгоритмом HS256, поля `sub` (id пользователя, строка) и `exp`.
- Общий секрет не короче 32 байт в переменной `JWT_SECRET`.
- Страница логина кладёт токен в `localStorage` под ключом `token`.
- Оба сервиса на одном домене: `/api/blackjack/` и `/blackjack/` идут в Python.

`DEV_MODE=1` отключает вход. На настоящем сервере его не включать.

# Общая структура в играх
games/
  app/
    main.py              # создаёт приложение, подключает роутеры игр
    auth.py              # общая проверка токена (согласовать с джавой)
    common/
      cards.py           # Card, колода, перемешивание
      storage.py         # хранение партий и блокировка
    blackjack/
      logic.py
      schemas.py
      service.py
      router.py
    war/                 # допустим это еще 4 игры
    video_poker/
    high_low/
    solitaire/
  static/
    common/
      cards.css          # вид карт
      api.js             # fetch с токеном
    blackjack/index.html
    war/index.html
    video_poker/index.html
    high_low/index.html
    solitaire/index.html
  tests/                 # для тестирования логики игр
    test_cards.py        # примеры файлов для тестирования игр
    test_blackjack.py
    test_war.py
    test_video_poker.py
    test_high_low.py
    test_solitaire.py
  requirements.txt
  README.md

# Комменты
В static просто тестовый фронт, потом заменить