const token = localStorage.getItem('token');
const username = localStorage.getItem('username');

if (!token) {
  window.location.href = 'index.html';
}

const messagesEl = document.getElementById('messages');
const statusEl = document.getElementById('connection-status');
const onlineListEl = document.getElementById('online-list');
const loadOlderBtn = document.getElementById('load-older');
const sendForm = document.getElementById('send-form');
const inputEl = document.getElementById('message-input');
const errorEl = document.getElementById('send-error');

document.getElementById('current-user').textContent = username;

const shownIds = new Set();
const onlineUsers = new Set();
let previousPage = null;

function logout() {
  localStorage.removeItem('token');
  localStorage.removeItem('username');
  window.location.href = 'index.html';
}

function authHeaders(extra = {}) {
  return { Authorization: 'Bearer ' + token, ...extra };
}

async function api(path, options = {}) {
  const res = await fetch(path, {
    ...options,
    headers: authHeaders(options.headers || {}),
  });
  if (res.status === 401) {
    logout();
  }
  return res;
}

function setStatus(text, ok) {
  statusEl.textContent = text;
  statusEl.classList.toggle('ok', ok);
}

function createMessageElement(msg) {
  const wrapper = document.createElement('div');
  wrapper.className = 'msg' + (msg.username === username ? ' own' : '');

  const author = document.createElement('div');
  author.className = 'author';
  author.textContent = msg.username + (msg.room ? ' · ' + msg.room : '');

  const text = document.createElement('div');
  text.className = 'text';
  text.textContent = msg.content;

  wrapper.append(author, text);
  return wrapper;
}

function isNearBottom() {
  return messagesEl.scrollHeight - messagesEl.scrollTop - messagesEl.clientHeight < 80;
}

function scrollToBottom() {
  messagesEl.scrollTop = messagesEl.scrollHeight;
}

function appendMessage(msg) {
  if (msg.id != null) {
    if (shownIds.has(msg.id)) return;
    shownIds.add(msg.id);
  }
  const stick = isNearBottom();
  messagesEl.appendChild(createMessageElement(msg));
  if (stick || msg.username === username) scrollToBottom();
}

async function fetchPage(pageId) {
  const res = await api('/messages?pageId=' + pageId);
  if (res.status === 204) return null;
  if (res.status === 403) throw new Error('Keine Leseberechtigung.');
  if (!res.ok) throw new Error('Fehler beim Laden (' + res.status + ').');
  return res.json();
}

async function loadHistory() {
  try {
    let page = await fetchPage(0);
    if (!page) return;
    while (page.nextPage != null) {
      const next = await fetchPage(page.nextPage);
      if (!next) break;
      page = next;
    }
    previousPage = page.previousPage ?? null;
    page.messages.forEach(appendMessage);
    loadOlderBtn.hidden = previousPage == null;
    scrollToBottom();
  } catch (e) {
    errorEl.textContent = e.message;
  }
}

loadOlderBtn.addEventListener('click', async () => {
  if (previousPage == null) return;
  try {
    const page = await fetchPage(previousPage);
    if (!page) return;
    const heightBefore = messagesEl.scrollHeight;
    const fragment = document.createDocumentFragment();
    page.messages.forEach((msg) => {
      if (msg.id != null) {
        if (shownIds.has(msg.id)) return;
        shownIds.add(msg.id);
      }
      fragment.appendChild(createMessageElement(msg));
    });
    loadOlderBtn.after(fragment);
    messagesEl.scrollTop += messagesEl.scrollHeight - heightBefore;
    previousPage = page.previousPage ?? null;
    loadOlderBtn.hidden = previousPage == null;
  } catch (e) {
    errorEl.textContent = e.message;
  }
});

function renderOnline() {
  onlineListEl.replaceChildren();
  [...onlineUsers].sort().forEach((name) => {
    const li = document.createElement('li');
    li.textContent = name;
    onlineListEl.appendChild(li);
  });
}

function connectStream() {
  const url = '/messages/stream?token=' + encodeURIComponent(token) + '&username=' + encodeURIComponent(username);
  const source = new EventSource(url);

  source.onopen = () => setStatus('Verbunden', true);

  source.onerror = async () => {
    setStatus('Verbindung unterbrochen ...', false);
    if (source.readyState === EventSource.CLOSED) {
      const res = await fetch('/messages?pageId=0', { headers: authHeaders() });
      if (res.status === 401) logout();
    }
  };

  source.addEventListener('message', (e) => {
    const data = JSON.parse(e.data);
    appendMessage(data.message);
  });

  source.addEventListener('status-change', (e) => {
    const data = JSON.parse(e.data);
    if (data.status === 'online') onlineUsers.add(data.username);
    else onlineUsers.delete(data.username);
    renderOnline();
  });

  source.addEventListener('ping', () => {});
}

sendForm.addEventListener('submit', async (event) => {
  event.preventDefault();
  const content = inputEl.value.trim();
  if (!content) return;
  errorEl.textContent = '';

  try {
    const res = await api('/messages', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, content }),
    });
    if (res.ok) {
      inputEl.value = '';
    } else if (res.status === 403) {
      errorEl.textContent = 'Du hast keine Schreibberechtigung.';
    } else if (res.status === 400) {
      errorEl.textContent = 'Ungültige Nachricht.';
    } else {
      errorEl.textContent = 'Senden fehlgeschlagen (' + res.status + ').';
    }
  } catch (e) {
    errorEl.textContent = 'Server nicht erreichbar.';
  }
  inputEl.focus();
});

document.getElementById('logout').addEventListener('click', logout);

connectStream();
loadHistory();