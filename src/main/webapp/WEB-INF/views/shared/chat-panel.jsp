<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<section class="chat-panel"
         data-chat-link-id="<c:out value='${chatLinkId}'/>"
         data-chat-current-user-id="<c:out value='${loggedInUser.id}'/>"
         data-chat-other-name="<c:out value='${chatOtherName}'/>">
  <div class="chat-heading">
    <div>
      <p class="eyebrow">Conversation</p>
      <h2>Avec <c:out value="${chatOtherName}"/></h2>
    </div>
    <span class="chat-live-label">Echange prive</span>
  </div>
  <div class="chat-messages" aria-live="polite">
    <p class="chat-status" role="status">Chargement des messages...</p>
  </div>
  <p class="chat-error" role="status" hidden></p>
  <form class="chat-form">
    <input class="chat-csrf" type="hidden" value="<c:out value='${sessionScope.csrfToken}'/>">
    <label for="chat-message-input">Votre message
      <textarea id="chat-message-input" name="body" rows="3" maxlength="2000"
                placeholder="Ecrivez votre message..." required></textarea>
    </label>
    <button type="submit">Envoyer</button>
  </form>
</section>
<script src="<c:url value='/assets/js/chat.js?v=1'/>" defer></script>
