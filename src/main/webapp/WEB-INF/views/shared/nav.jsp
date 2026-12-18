<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="topbar">
  <a class="brand" href="<c:url value='/'/>">CoachHub</a>
  <div class="nav-actions">
    <c:if test="${not empty loggedInUser}">
      <c:if test="${loggedInUser.role == 'TRAINEE'}">
        <a href="<c:url value='/trainee/workouts'/>">Entrainements</a>
        <a href="<c:url value='/trainee/meals'/>">Repas</a>
        <a href="<c:url value='/trainee/chat'/>">Messages</a>
      </c:if>
      <a href="<c:url value='/profile'/>"><c:out value="${loggedInUser.firstName}"/></a>
      <form method="post" action="<c:url value='/logout'/>">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <button type="submit" class="link-button">Deconnexion</button>
      </form>
    </c:if>
  </div>
</nav>
