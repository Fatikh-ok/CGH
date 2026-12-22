# тут получаем и проверяем токен от джавы

import os

import jwt
from fastapi import Header, HTTPException

DEV_MODE = os.getenv("DEV_MODE") == "1"   # чтобы зайти без токена локально
SECRET = os.getenv("JWT_SECRET", "")      # тот же секрет что и в джаве


def get_user_id(authorization: str | None = Header(None)) -> str:
    if DEV_MODE:
        return "dev-user"
    if not SECRET or not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(401, "Нужен вход")
    try:
        data = jwt.decode(authorization[7:], SECRET, algorithms=["HS256"],
                          options={"require": ["sub", "exp"]})
    except jwt.InvalidTokenError:
        raise HTTPException(401, "Неверный или просроченный токен")
    return data["sub"]
