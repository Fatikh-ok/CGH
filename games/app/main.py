import asyncio
from contextlib import asynccontextmanager
from pathlib import Path

from fastapi import FastAPI
from fastapi.staticfiles import StaticFiles

from app.blackjack.router import router as blackjack_router
from app.blackjack.service import sessions as blackjack
from app.durak.router import router as durak_router
from app.durak.service import sessions as durak

# Все игры равны. Новая игра добавляется одной строкой сюда.
GAMES = [(blackjack, blackjack_router), (durak, durak_router)]
STATIC = Path(__file__).resolve().parent.parent / "static"
FRONT = Path(__file__).resolve().parents[2] / "front"


def flush_all(everyone: bool = False):
    for sessions, _ in GAMES:
        try:
            sessions.flush(everyone)
        except Exception as e:  # ошибка одной игры не должна мешать остальным
            print(f"[{sessions.code}] ошибка отправки результатов: {e}")


async def flush_loop():
    while True:
        await asyncio.sleep(30)
        await asyncio.to_thread(flush_all)


@asynccontextmanager
async def lifespan(app: FastAPI):
    task = asyncio.create_task(flush_loop())
    yield
    task.cancel()
    await asyncio.to_thread(flush_all, True)  # отправить всё перед остановкой


app = FastAPI(title="Карточный хаб: игры", lifespan=lifespan)
for sessions, router in GAMES:
    app.include_router(router)
    app.mount(f"/{sessions.code}", StaticFiles(directory=STATIC / sessions.code, html=True))

# Главная страница хаба и игры используют один origin, поэтому общий localStorage
# с JWT доступен и фронтенду, и игровым страницам. Этот mount должен быть последним.
app.mount("/", StaticFiles(directory=FRONT, html=True), name="front")
