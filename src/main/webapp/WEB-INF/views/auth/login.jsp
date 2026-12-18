<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Connexion - CoachHub</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/app.css?v=eddea4c52e48'/>">
</head>
<body>
  <main class="auth-shell">
    <section class="auth-panel">
      <p class="eyebrow">CoachHub</p>
      <h1>Connexion</h1>
      <c:if test="${not empty errors.login}">
        <p class="error"><c:out value="${errors.login}"/></p>
      </c:if>
      <form method="post" action="<c:url value='/login'/>">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <label>E-mail
          <input type="email" name="email" value="<c:out value='${email}'/>" autocomplete="email" required>
        </label>
        <label>Mot de passe
          <input type="password" name="password" autocomplete="current-password" required minlength="8">
        </label>
        <button type="submit">Se connecter</button>
      </form>
      <p><a href="<c:url value='/register'/>">Creer un compte</a></p>
    </section>
  </main>
</body>
</html>
