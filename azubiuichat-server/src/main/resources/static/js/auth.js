const tabLogin = document.getElementById('tab-login');
const tabRegister = document.getElementById('tab-register');
const form = document.getElementById('auth-form');
const submitBtn = document.getElementById('submit');
const messageEl = document.getElementById('message');

let mode = 'login';

function showMessage(text, isOk = false) {
  messageEl.textContent = text;
  messageEl.classList.toggle('ok', isOk);
}

function setMode(newMode) {
  mode = newMode;
  tabLogin.classList.toggle('active', mode === 'login');
  tabRegister.classList.toggle('active', mode === 'register');
  submitBtn.textContent = mode === 'login' ? 'Anmelden' : 'Registrieren';
  showMessage('');
}

function post(path, body) {
  return fetch(path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
}

tabLogin.addEventListener('click', () => setMode('login'));
tabRegister.addEventListener('click', () => setMode('register'));

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  const username = document.getElementById('username').value.trim();
  const password = document.getElementById('password').value;

  try {
    if (mode === 'register') {
      const res = await post('/register', { username, password });
      if (res.status === 201) {
        setMode('login');
        showMessage('Registrierung erfolgreich. Bitte jetzt anmelden.', true);
      } else if (res.status === 403) {
        showMessage('Dieser Benutzername ist bereits vergeben.');
      } else if (res.status === 400) {
        showMessage('Bitte Benutzername und Passwort ausfüllen.');
      } else {
        showMessage('Fehler bei der Registrierung (' + res.status + ').');
      }
    } else {
      const res = await post('/login', { username, password });
      if (res.ok) {
        const data = await res.json();
        localStorage.setItem('token', data.token);
        localStorage.setItem('username', username);
        window.location.href = 'chat.html';
      } else if (res.status === 401) {
        showMessage('Benutzername oder Passwort falsch.');
      } else if (res.status === 400) {
        showMessage('Bitte Benutzername und Passwort ausfüllen.');
      } else {
        showMessage('Fehler bei der Anmeldung (' + res.status + ').');
      }
    }
  } catch (e) {
    showMessage('Server nicht erreichbar.');
  }
});
