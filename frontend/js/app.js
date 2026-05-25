const state = {
  authMode: "login",
  apiBase: "http://127.0.0.1:8081",
  token: localStorage.getItem("campusToken") || "",
  notices: [],
  timetable: [],
  lostItems: []
};

const $ = (selector, scope = document) => scope.querySelector(selector);
const $$ = (selector, scope = document) => [...scope.querySelectorAll(selector)];

document.addEventListener("DOMContentLoaded", () => {
  bindNavigation();
  bindAuthForm();
  bindTimetable();
  bindMap();
  bindLostItems();
  if (state.token) {
    unlockApp();
    initData();
  }
});

function bindNavigation() {
  const toggle = $(".nav-toggle");
  const nav = $("#site-nav");

  toggle.addEventListener("click", () => {
    const isOpen = nav.classList.toggle("open");
    document.body.classList.toggle("nav-open", isOpen);
    toggle.setAttribute("aria-expanded", String(isOpen));
  });

  $$("#site-nav a").forEach((link) => {
    link.addEventListener("click", (event) => {
      if (!state.token && link.getAttribute("href") !== "#auth") {
        event.preventDefault();
        location.hash = "#auth";
        return;
      }
      nav.classList.remove("open");
      document.body.classList.remove("nav-open");
      toggle.setAttribute("aria-expanded", "false");
    });
  });
}

async function initData() {
  try {
    state.notices = await requestApi("/api/notice?campus=主校区");
    state.timetable = await requestApi("/api/timetable?studentId=20230101");
    state.lostItems = await requestApi("/api/lost-item");
    renderNotices();
    renderTimetable("20230101", "软件工程 2301");
    renderLostItems();
  } catch (error) {
    showDataError(error);
  }
  $("#refresh-notices").addEventListener("click", async () => {
    try {
      state.notices = await requestApi("/api/notice?campus=主校区");
      renderNotices();
    } catch (error) {
      showDataError(error);
    }
  }, { once: true });
}

function showDataError(error) {
  $("#notice-grid").innerHTML = `<p class="empty-state">数据加载失败：${error.message}</p>`;
  $("#timetable-list").innerHTML = `<p class="empty-state">请稍后重试。</p>`;
  $("#lost-list").innerHTML = `<p class="empty-state">请稍后重试。</p>`;
}

async function requestApi(path, options = {}) {
  const headers = new Headers(options.headers || {});
  if (state.token) {
    headers.set("Authorization", `Bearer ${state.token}`);
  }
  const response = await fetch(`${state.apiBase}${path}`, {
    ...options,
    headers
  });
  if (!response.ok) throw new Error(`HTTP ${response.status}`);
  return response.json();
}

function bindAuthForm() {
  const form = $("#auth-form");
  const submit = $(".auth-form button[type='submit']");

  $$(".segment").forEach((button) => {
    button.addEventListener("click", () => {
      state.authMode = button.dataset.authMode;
      form.classList.toggle("register-mode", state.authMode === "register");
      submit.textContent = state.authMode === "register" ? "注册账号" : "登录";
      $$(".segment").forEach((segment) => {
        const active = segment === button;
        segment.classList.toggle("active", active);
        segment.setAttribute("aria-selected", String(active));
      });
      clearFormErrors(form);
      $(".form-feedback", form).textContent = "";
    });
  });

  form.addEventListener("submit", (event) => {
    event.preventDefault();
    clearFormErrors(form);

    const data = new FormData(form);
    const errors = validateAuth({
      studentId: data.get("studentId").trim(),
      phone: data.get("phone").trim(),
      email: data.get("email").trim(),
      password: data.get("password")
    });

    Object.entries(errors).forEach(([name, message]) => {
      const field = $(`[name="${name}"]`, form).closest(".field");
      field.classList.add("invalid");
      $(".error-message", field).textContent = message;
    });

    const feedback = $(".form-feedback", form);
    if (Object.keys(errors).length === 0) {
      if (state.authMode === "register") {
        feedback.textContent = "注册表单验证通过，请联系管理员完成账号开通。";
        return;
      }

      loginWithBackend(data.get("studentId").trim(), data.get("password"), feedback);
    } else {
      feedback.textContent = "";
    }
  });
}

async function loginWithBackend(studentId, password, feedback) {
  feedback.textContent = "正在登录...";
  try {
    const response = await fetch(`${state.apiBase}/api/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ studentId, password })
    });
    const result = await response.json();
    if (!response.ok) {
      throw new Error(result.message || "登录失败");
    }
    state.token = result.token;
    localStorage.setItem("campusToken", result.token);
    feedback.textContent = `登录成功，当前学号：${result.studentId}`;
    unlockApp();
    await initData();
    location.hash = "#notices";
  } catch (error) {
    feedback.textContent = `登录失败：${error.message}。`;
  }
}

function unlockApp() {
  $$(".app-section").forEach((section) => section.classList.remove("locked"));
  $$(".site-nav a:not(.nav-action)").forEach((link) => link.classList.remove("disabled"));
}

function validateAuth(values) {
  const errors = {};
  if (!/^\d{8,12}$/.test(values.studentId)) {
    errors.studentId = "请输入 8-12 位数字学号。";
  }
  if (values.password.length < 6) {
    errors.password = "密码至少需要 6 位。";
  }
  if (state.authMode === "register") {
    if (!/^1[3-9]\d{9}$/.test(values.phone)) {
      errors.phone = "请输入有效的 11 位手机号。";
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(values.email)) {
      errors.email = "请输入有效邮箱地址。";
    }
  }
  return errors;
}

function clearFormErrors(form) {
  $$(".field", form).forEach((field) => {
    field.classList.remove("invalid");
    const error = $(".error-message", field);
    if (error) error.textContent = "";
  });
}

function renderNotices() {
  const grid = $("#notice-grid");
  const ticker = $("#ticker-track");
  const notices = [...state.notices].sort((a, b) => b.date.localeCompare(a.date));

  grid.innerHTML = notices
    .map(
      (notice) => `
        <article class="notice-card">
          <div class="notice-meta">
            <span class="badge">${notice.category}</span>
            <time datetime="${notice.date}">${notice.date}</time>
          </div>
          <h3>${notice.title}</h3>
          <p>${notice.content}</p>
        </article>
      `
    )
    .join("");

  const tickerText = notices.map((notice) => `${notice.category}：${notice.title}`).join("  |  ");
  ticker.textContent = `${tickerText}  |  ${tickerText}`;
}

function bindTimetable() {
  $("#timetable-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    const studentId = data.get("studentId").trim();
    const className = data.get("className");
    const query = studentId
      ? `/api/timetable?studentId=${encodeURIComponent(studentId)}`
      : `/api/timetable?className=${encodeURIComponent(className)}`;
    state.timetable = await requestApi(query);
    renderTimetable(studentId || "按班级查询", className);
  });
}

function renderTimetable(studentId, className) {
  const list = $("#timetable-list");
  list.innerHTML = state.timetable
    .map(
      (item) => `
        <article class="course-card">
          <div class="course-meta">
            <span class="badge">${item.day}</span>
            <span class="course-time">${item.time}</span>
          </div>
          <h3>${item.course}</h3>
          <p>${item.room} · ${item.teacher}</p>
          <p>查询对象：${studentId} / ${className}</p>
        </article>
      `
    )
    .join("");
}

function bindMap() {
  const route = $("#route-card");
  const buttons = $$(".place-button");
  const pins = $$(".pin");

  const activatePlace = (button) => {
    const place = button.dataset.place;
    route.textContent = `${place}路线：${button.dataset.route}`;
    buttons.forEach((item) => item.classList.toggle("active", item === button));
    pins.forEach((pin) => pin.classList.toggle("active", pin.dataset.place === place));
  };

  buttons.forEach((button) => {
    button.addEventListener("click", () => activatePlace(button));
  });

  activatePlace(buttons[0]);
}

function bindLostItems() {
  const form = $("#lost-form");
  const fileInput = $("#item-image");
  const preview = $("#image-preview");

  fileInput.addEventListener("change", () => {
    const file = fileInput.files[0];
    if (!file) {
      preview.textContent = "图片预览区域";
      return;
    }

    const reader = new FileReader();
    reader.addEventListener("load", () => {
      preview.innerHTML = `<img src="${reader.result}" alt="上传图片预览" />`;
    });
    reader.readAsDataURL(file);
  });

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const data = new FormData(form);
    const title = data.get("title").trim();
    const location = data.get("location").trim();
    const description = data.get("description").trim() || "暂无补充说明。";
    const image = $("img", preview)?.src || "";

    if (!title || !location) return;

    const created = await submitLostItem(data);
    state.lostItems.unshift(created);
    renderLostItems();
    form.reset();
    preview.textContent = "图片预览区域";
  });
}

async function submitLostItem(formData) {
  const result = await requestApi("/api/lost-item", {
    method: "POST",
    body: formData
  });
  if (result.imageUrl && result.imageUrl.startsWith("/")) {
    return { ...result, image: `${state.apiBase}${result.imageUrl}` };
  }
  return result;
}

function renderLostItems() {
  const list = $("#lost-list");
  list.innerHTML = state.lostItems
    .map((item) => {
      const imageSource = item.image || (item.imageUrl && item.imageUrl.startsWith("/") ? `${state.apiBase}${item.imageUrl}` : item.imageUrl);
      const image = imageSource
        ? `<img src="${imageSource}" alt="${item.title}" />`
        : `<div class="image-preview">暂无图片</div>`;
      return `
        <article class="lost-card">
          ${image}
          <div class="lost-body">
            <div class="lost-meta">
              <span class="badge">待认领</span>
              <span>${item.location}</span>
            </div>
            <h3>${item.title}</h3>
            <p>${item.description}</p>
          </div>
        </article>
      `;
    })
    .join("");
}
