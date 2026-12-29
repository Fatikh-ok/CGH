// Авторизация и переходы между хабом и играми.
const API_BASE = "http://localhost:8080/api";
const TOKEN_KEY = "token";
const USER_KEY = "cgh_user";

function readStoredUser() {
  try {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

function tokenIsValid(token) {
  try {
    const parts = token.split(".");
    if (parts.length !== 3) return false;
    const payload = parts[1].replace(/-/g, "+").replace(/_/g, "/");
    const data = JSON.parse(atob(payload));
    return typeof data.exp === "number" && data.exp * 1000 > Date.now();
  } catch {
    return false;
  }
}

function hasSession() {
  const token = localStorage.getItem(TOKEN_KEY);
  if (!token || !tokenIsValid(token)) {
    clearSession();
    return false;
  }
  return true;
}

function clearSession() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

function safeNextPath() {
  const next = new URLSearchParams(window.location.search).get("next");
  return next && /^\/(durak|blackjack)\/?$/.test(next) ? next : "/";
}

function renderAccount() {
  const actions = document.getElementById("auth-actions");
  if (!actions) return;

  if (!hasSession()) return;
  const user = readStoredUser();
  if (!user) {
    clearSession();
    return;
  }

  actions.innerHTML = `
    <span class="account-name">${escapeHtml(user.username || "Игрок")}</span>
    <button class="btn btn-ghost" id="logout-button" type="button">Выйти</button>
  `;
  document.getElementById("logout-button").addEventListener("click", () => {
    clearSession();
    window.location.reload();
  });
}

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, char => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#039;"
  })[char]);
}


function formatAchievementDate(value) {
  if (!value) return "";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "";
  return new Intl.DateTimeFormat("ru-RU", {
    day: "numeric", month: "long", year: "numeric"
  }).format(date);
}

function achievementIcon(name, unlocked) {
  if (unlocked) return "✓";
  const icons = {
    "Карточный мастер": "♦",
    "Грандмастер": "♣",
    "Легенда": "★"
  };
  return icons[name] || "♠";
}

function renderAchievements(achievements) {
  const list = document.getElementById("achievements-list");
  const note = document.getElementById("achievements-note");
  if (!list) return;

  if (!Array.isArray(achievements) || achievements.length === 0) {
    list.innerHTML = '<p class="achievements-message">Пока нет доступных достижений.</p>';
    if (note) note.textContent = "Список достижений пока пуст";
    return;
  }

  const unlockedCount = achievements.filter(item => item.unlocked).length;
  if (note) note.textContent = `Получено: ${unlockedCount} из ${achievements.length}`;

  list.innerHTML = achievements.map(item => {
    const unlocked = item.unlocked === true;
    const date = unlocked ? formatAchievementDate(item.unlockedAt) : "";
    const status = unlocked
      ? `Получено${date ? ` · ${date}` : ""}`
      : "Пока не получено";

    return `
      <article class="ach${unlocked ? " done" : ""}">
        <div class="ach-icon" aria-hidden="true">${achievementIcon(item.name, unlocked)}</div>
        <h3>${escapeHtml(item.name || "Достижение")}</h3>
        <p>${escapeHtml(item.description || "")}</p>
        <small>${status}</small>
      </article>
    `;
  }).join("");
}

async function loadAchievements() {
  const list = document.getElementById("achievements-list");
  const note = document.getElementById("achievements-note");
  if (!list) return;

  if (!hasSession()) {
    if (note) note.textContent = "Войди, чтобы увидеть свои награды";
    list.innerHTML = `
      <p class="achievements-message">
        <a href="login.html">Войди в аккаунт</a>, чтобы посмотреть свои достижения.
      </p>
    `;
    return;
  }

  try {
    const token = localStorage.getItem(TOKEN_KEY);
    const response = await fetch(`${API_BASE}/achievements`, {
      method: "GET",
      headers: { "Authorization": `Bearer ${token}` }
    });
    const achievements = await readResponse(response);
    renderAchievements(achievements);
  } catch (error) {
    if (error.status === 401) {
      clearSession();
      renderAccount();
      if (note) note.textContent = "Войди, чтобы увидеть свои награды";
      list.innerHTML = `
        <p class="achievements-message">
          Сессия закончилась. <a href="login.html">Войди снова</a>, чтобы увидеть достижения.
        </p>
      `;
      return;
    }
    if (note) note.textContent = "Не удалось загрузить достижения";
    list.innerHTML = '<p class="achievements-message">Не удалось загрузить достижения. Обнови страницу и попробуй снова.</p>';
    console.error("Ошибка загрузки достижений:", error);
  }
}

function showStatus(element, message, isError = false) {
  if (!element) return;
  element.textContent = message;
  element.classList.toggle("error", isError);
}

async function readResponse(response) {
  const text = await response.text();
  let data = {};
  if (text) {
    try { data = JSON.parse(text); }
    catch { data = { message: text }; }
  }
  if (!response.ok) {
    const error = new Error(data.message || data.error || `Ошибка сервера (${response.status})`);
    error.status = response.status;
    throw error;
  }
  return data;
}

async function handleAuthSubmit(event) {
  event.preventDefault();
  const form = event.currentTarget;
  const status = form.querySelector(".form-status");
  const button = form.querySelector('button[type="submit"]');
  const isRegister = Boolean(document.getElementById("reg-nick"));

  const email = document.getElementById(isRegister ? "reg-email" : "login-email").value.trim();
  const password = document.getElementById(isRegister ? "reg-password" : "login-password").value;
  const payload = isRegister
    ? { username: document.getElementById("reg-nick").value.trim(), email, password }
    : { email, password };

  if (!form.reportValidity()) return;

  button.disabled = true;
  showStatus(status, isRegister ? "Создаём аккаунт…" : "Входим…");

  try {
    const endpoint = isRegister ? "/users/register" : "/users/login";
    const response = await fetch(`${API_BASE}${endpoint}`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });
    const data = await readResponse(response);

    if (isRegister) {
      showStatus(status, "Аккаунт создан. Сейчас перейдёшь ко входу.");
      const next = new URLSearchParams(window.location.search).get("next");
      const loginUrl = new URL("login.html", window.location.href);
      if (next && /^\/(durak|blackjack)\/?$/.test(next)) loginUrl.searchParams.set("next", next);
      window.setTimeout(() => { window.location.href = loginUrl.toString(); }, 700);
      return;
    }

    if (!data.token || !data.user) {
      throw new Error("Сервер вернул неполный ответ авторизации.");
    }

    localStorage.setItem(TOKEN_KEY, data.token);
    localStorage.setItem(USER_KEY, JSON.stringify(data.user));
    showStatus(status, "Вход выполнен. Перенаправляем…");
    window.setTimeout(() => { window.location.href = safeNextPath(); }, 350);
  } catch (error) {
    showStatus(status, error.message || "Не удалось связаться с сервером.", true);
  } finally {
    button.disabled = false;
  }
}

document.addEventListener("DOMContentLoaded", () => {
  renderAccount();
  loadAchievements();
  const form = document.getElementById("auth-form");
  if (form) form.addEventListener("submit", handleAuthSubmit);

  // Неавторизованного пользователя не пускаем из хаба в игру.
  document.querySelectorAll('a[href="/durak/"], a[href="/blackjack/"]').forEach(link => {
    link.addEventListener("click", event => {
      if (!hasSession()) {
        event.preventDefault();
        const next = link.getAttribute("href");
        window.location.href = `/login.html?next=${encodeURIComponent(next)}`;
      }
    });
  });
});
