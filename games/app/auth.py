import os

import jwt
from fastapi import Header, HTTPException

DEV_MODE = os.getenv("DEV_MODE") == "1"       # только для локальной разработки
DEV_USER_ID = os.getenv("DEV_USER_ID", "1")   # под кем играть в DEV_MODE
SECRET = os.getenv("JWT_SECRET", "")          # тот же секрет, что и в Java


def get_user_id(authorization: str | None = Header(None)) -> str:
    if DEV_MODE:
        return DEV_USER_ID
    if not SECRET or not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(401, "Нужен вход")
    try:
        data = jwt.decode(authorization[7:], SECRET, algorithms=["HS256"],
                          options={"require": ["sub", "exp"]})
    except jwt.InvalidTokenError:
        raise HTTPException(401, "Неверный или просроченный токен")
    if not data["sub"].isdecimal():  # Java ждёт числовой userId
        raise HTTPException(401, "Неверный или просроченный токен")
    return data["sub"]
