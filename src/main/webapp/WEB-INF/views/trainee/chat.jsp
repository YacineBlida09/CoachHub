<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="coachhub-context" content="<c:url value='/'/>">
  <title>Messages - CoachHub</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/app.css?v=coach-details-1'/>">
</head>
<body>
  <main class="app-shell">
    <jsp:include page="/WEB-INF/views/shared/nav.jsp"/>
    <section class="content coach-trainee-details">
      <p><a href="<c:url value='/trainee/dashboard'/>">Retour au tableau de bord</a></p>
      <p class="eyebrow">Espace trainee</p>
      <h1>Messages avec vos coachs</h1>
      <c:choose>
        <c:when test="${empty chatPage.conversations}">
          <p class="empty-state">Aucune conversation active. Les messages sont disponibles lorsqu'un coach vous suit.</p>
        </c:when>
        <c:otherwise>
          <section class="conversation-list" aria-label="Conversations actives">
            <c:forEach var="conversation" items="${chatPage.conversations}">
              <c:url var="conversationUrl" value="/trainee/chat">
                <c:param name="link" value="${conversation.linkId}"/>
              </c:url>
              <a class="conversation-link ${chatPage.selectedLinkId == conversation.linkId ? 'is-selected' : ''}" href="${conversationUrl}">
                <c:out value="${conversation.participantName}"/>
              </a>
            </c:forEach>
          </section>
          <c:choose>
            <c:when test="${chatPage.selectedLinkId > 0}">
              <jsp:include page="/WEB-INF/views/shared/chat-panel.jsp"/>
            </c:when>
            <c:otherwise>
              <p class="empty-state">Selectionnez un coach pour ouvrir la conversation.</p>
            </c:otherwise>
          </c:choose>
        </c:otherwise>
      </c:choose>
    </section>
  </main>
</body>
</html>
