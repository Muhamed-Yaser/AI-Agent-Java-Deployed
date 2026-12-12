const messagesEl = document.getElementById('messages');
const form = document.getElementById('chat-form');
const input = document.getElementById('message-input');
const sendButton = document.getElementById('send-button');
const statusEl = document.getElementById('status');
const SESSION_KEY = 'store-ai-session-id';
let sessionId = null;

function addMessage(text, role, extraClass = '') {
  document.getElementById('welcome')?.remove();
  const bubble = document.createElement('div');
  bubble.className = `message ${role} ${extraClass}`.trim();
  bubble.textContent = text;
  messagesEl.appendChild(bubble);
  messagesEl.scrollTop = messagesEl.scrollHeight;
  return bubble;
}

async function createSession() {
  const response = await fetch('/agents/session', { method: 'POST' });
  if (!response.ok) throw new Error('Could not create a chat session.');
  const data = await response.json();
  if (!data.sessionId) throw new Error('The server returned an invalid session.');
  sessionId = data.sessionId;
  localStorage.setItem(SESSION_KEY, sessionId);
}

async function loadHistory() {
  const response = await fetch(`/agents/session/${encodeURIComponent(sessionId)}/messages`);
  if (response.status === 404) {
    localStorage.removeItem(SESSION_KEY);
    await createSession();
    return;
  }
  if (!response.ok) throw new Error('Could not load conversation history.');
  const history = await response.json();
  if (history.length) {
    document.getElementById('welcome')?.remove();
    for (const item of history) addMessage(item.content, item.role);
  }
}

async function ensureSession() {
  const saved = localStorage.getItem(SESSION_KEY);
  if (saved) sessionId = saved;
  else await createSession();
  await loadHistory();
}

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  const message = input.value.trim();
  if (!message || sendButton.disabled) return;
  addMessage(message, 'user');
  input.value = '';
  input.style.height = 'auto';
  sendButton.disabled = true;
  statusEl.textContent = 'Assistant is thinking…';
  const pending = addMessage('Thinking…', 'assistant');
  try {
    if (!sessionId) await createSession();
    let response = await fetch('/agents/chat', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ message, sessionId })
    });
    if (response.status === 404) {
      localStorage.removeItem(SESSION_KEY);
      await createSession();
      response = await fetch('/agents/chat', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ message, sessionId })
      });
    }
    const data = await response.json().catch(() => ({}));
    if (!response.ok) throw new Error(data.detail || data.message || `Request failed (${response.status})`);
    pending.textContent = data.reply || 'The assistant returned an empty response.';
  } catch (error) {
    pending.textContent = error.message || 'Something went wrong. Please try again.';
    pending.classList.add('error');
  } finally {
    sendButton.disabled = false;
    statusEl.textContent = '';
    input.focus();
    messagesEl.scrollTop = messagesEl.scrollHeight;
  }
});

document.getElementById('new-chat').addEventListener('click', async () => {
  localStorage.removeItem(SESSION_KEY);
  sessionId = null;
  messagesEl.innerHTML = '';
  messagesEl.innerHTML = '<div class="welcome" id="welcome"><div class="welcome-icon">✦</div><h2>New conversation</h2><p>Your new conversation has a separate session.</p></div>';
  statusEl.textContent = 'Creating a new session…';
  try { await createSession(); statusEl.textContent = ''; }
  catch (error) { statusEl.textContent = error.message; }
});

input.addEventListener('input', () => {
  input.style.height = 'auto';
  input.style.height = `${Math.min(input.scrollHeight, 160)}px`;
});
input.addEventListener('keydown', (event) => {
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault();
    form.requestSubmit();
  }
});

ensureSession().catch((error) => { statusEl.textContent = error.message; });
