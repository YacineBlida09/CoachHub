(() => {
  const panel = document.querySelector(".chat-panel");
  if (!panel) return;

  const linkId = Number(panel.dataset.chatLinkId);
  const currentUserId = Number(panel.dataset.chatCurrentUserId);
  const otherName = panel.dataset.chatOtherName || "Participant";
  const messagesElement = panel.querySelector(".chat-messages");
  const statusElement = panel.querySelector(".chat-error");
  const form = panel.querySelector(".chat-form");
  const input = form.querySelector("textarea[name='body']");
  const sendButton = form.querySelector("button[type='submit']");
  const csrfToken = form.querySelector(".chat-csrf").value;
  let latestMessageId = 0;
  let loading = false;

  function showError(message) {
    statusElement.textContent = message;
    statusElement.hidden = false;
  }

  function addMessage(message) {
    const article = document.createElement("article");
    article.className = `chat-message${message.senderId === currentUserId ? " is-own" : ""}`;

    const header = document.createElement("div");
    header.className = "chat-message-header";
    const sender = document.createElement("strong");
    sender.textContent = message.senderId === currentUserId ? "Vous" : otherName;
    const sentAt = document.createElement("time");
    sentAt.textContent = message.sentAt || "";
    header.append(sender, sentAt);

    const body = document.createElement("p");
    body.textContent = message.body || "";
    article.append(header, body);
    messagesElement.append(article);
    latestMessageId = Math.max(latestMessageId, Number(message.id) || 0);
  }

  async function poll() {
    if (loading || document.hidden) return;
    loading = true;
    try {
      const url = new URL(`${document.querySelector("meta[name='coachhub-context']")?.content || ""}api/chat/messages`, window.location.origin);
      url.searchParams.set("link", String(linkId));
      url.searchParams.set("after", String(latestMessageId));
      const response = await fetch(url, { credentials: "same-origin" });
      const payload = await response.json();
      if (!response.ok) throw new Error(payload.error || "Impossible de charger les messages.");
      const messages = payload.data;
      if (!Array.isArray(messages)) throw new Error("Reponse de conversation invalide.");

      if (latestMessageId === 0 && messages.length === 0) {
        messagesElement.replaceChildren();
        const empty = document.createElement("p");
        empty.className = "chat-status";
        empty.textContent = "Aucun message pour le moment. Envoyez le premier.";
        messagesElement.append(empty);
      } else {
        messagesElement.querySelector(".chat-status")?.remove();
        for (const message of messages) addMessage(message);
      }
      statusElement.hidden = true;
      messagesElement.scrollTop = messagesElement.scrollHeight;
    } catch (error) {
      showError(error.message || "Impossible de charger les messages.");
    } finally {
      loading = false;
    }
  }

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const body = input.value.trim();
    if (!body) return;
    sendButton.disabled = true;
    statusElement.hidden = true;
    try {
      const contextPath = document.querySelector("meta[name='coachhub-context']")?.content || "";
      const response = await fetch(`${contextPath}api/chat/messages`, {
        method: "POST",
        credentials: "same-origin",
        headers: {
          "Content-Type": "application/json",
          "X-CSRF-Token": csrfToken
        },
        body: JSON.stringify({ linkId, body })
      });
      const payload = await response.json();
      if (!response.ok) throw new Error(payload.error || "Impossible d'envoyer le message.");
      input.value = "";
      await poll();
    } catch (error) {
      showError(error.message || "Impossible d'envoyer le message.");
    } finally {
      sendButton.disabled = false;
      input.focus();
    }
  });

  poll();
  window.setInterval(poll, 3000);
})();
