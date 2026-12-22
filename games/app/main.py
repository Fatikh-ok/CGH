from fastapi import FastAPI
from fastapi.staticfiles import StaticFiles

from app.blackjack.router import router

app = FastAPI(title="Card games")
app.include_router(router)
app.mount("/blackjack", StaticFiles(directory="static", html=True))
