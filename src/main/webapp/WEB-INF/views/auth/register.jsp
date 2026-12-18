<!-- File: /var/home/yacine/Projects/Zed/ProjAppDist/coachhub/src/main/webapp/WEB-INF/views/auth/register.jsp -->
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Inscription - CoachHub</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/app.css?v=a212d0d58ed4'/>">
</head>
<body>
  <main class="auth-shell">
    <section class="auth-panel wide">
      <p class="eyebrow">CoachHub</p>
      <h1>Inscription</h1>
      <c:if test="${not empty errors}">
        <div class="error-summary" role="alert">
          <c:forEach var="error" items="${errors}">
            <p><c:out value="${error.value}"/></p>
          </c:forEach>
        </div>
      </c:if>
      <form method="post" action="<c:url value='/register'/>">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <div class="field-grid">
          <label>Prenom
            <input type="text" name="firstName" pattern="[\p{L}][\p{L} '-]*" value="<c:out value='${form.firstName}'/>" required>
          </label>
          <label>Nom
            <input type="text" name="lastName" pattern="[\p{L}][\p{L} '-]*" value="<c:out value='${form.lastName}'/>" required>
          </label>
          <label>E-mail
            <input type="email" name="email" value="<c:out value='${form.email}'/>" required>
          </label>
          <label>Telephone
            <input type="tel" name="phone" pattern="[0-9]{8,20}" value="<c:out value='${form.phone}'/>">
          </label>
          <label>Date de naissance
            <input type="date" name="birthDate" max="<c:out value='${today}'/>" value="<c:out value='${form.birthDate}'/>">
          </label>
          <label>Taille (cm)
            <input type="number" name="heightCm" min="50" max="250" step="0.1" value="<c:out value='${form.heightCm}'/>">
          </label>
          <label>Role
            <select name="role" required>
              <option value="">Selectionner</option>
              <option value="TRAINEE" <c:if test="${form.role == 'TRAINEE'}">selected</c:if>>Sportif / sportive</option>
              <option value="COACH" <c:if test="${form.role == 'COACH'}">selected</c:if>>Coach</option>
            </select>
          </label>
          <label>Mot de passe
            <input type="password" name="password" minlength="8" required>
          </label>
          <label>Confirmation
            <input type="password" name="confirmPassword" minlength="8" required>
          </label>
        </div>
        <button type="submit">S'inscrire</button>
      </form>
      <p><a href="<c:url value='/login'/>">Deja inscrit ? Se connecter</a></p>
    </section>
  </main>
</body>
</html>
