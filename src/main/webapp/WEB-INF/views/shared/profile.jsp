<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Mon profil - CoachHub</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/app.css?v=5420d8d11dc6'/>">
</head>
<body>
  <main class="app-shell">
    <jsp:include page="/WEB-INF/views/shared/nav.jsp"/>
    <section class="content">
      <h1>Mon profil</h1>
      <c:if test="${not empty errors}">
        <div class="error-summary" role="alert">
          <c:forEach var="error" items="${errors}">
            <p><c:out value="${error.value}"/></p>
          </c:forEach>
        </div>
      </c:if>
      <form method="post" action="<c:url value='/profile'/>">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <div class="field-grid">
          <label>Prenom<input type="text" name="firstName" value="<c:out value='${empty form ? profile.firstName : form.firstName}'/>" required></label>
          <label>Nom<input type="text" name="lastName" value="<c:out value='${empty form ? profile.lastName : form.lastName}'/>" required></label>
          <label>E-mail<input type="email" name="email" value="<c:out value='${empty form ? profile.email : form.email}'/>" required></label>
          <label>Telephone<input type="tel" name="phone" value="<c:out value='${empty form ? profile.phone : form.phone}'/>" pattern="[0-9]{8,20}"></label>
          <label>Date de naissance<input type="date" name="birthDate" value="<c:out value='${empty form ? profile.birthDate : form.birthDate}'/>"></label>
          <label>Taille (cm)<input type="number" name="heightCm" min="50" max="250" step="0.1" value="<c:out value='${empty form ? profile.heightCm : form.heightCm}'/>"></label>
          <label>Nouveau mot de passe<input type="password" name="password" minlength="8"></label>
          <label>Confirmation<input type="password" name="confirmPassword" minlength="8"></label>
        </div>
        <button type="submit">Enregistrer</button>
      </form>
    </section>
  </main>
</body>
</html>
