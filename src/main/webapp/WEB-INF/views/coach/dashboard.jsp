<!-- File: /var/home/yacine/Projects/Zed/ProjAppDist/coachhub/src/main/webapp/WEB-INF/views/coach/dashboard.jsp -->
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Tableau de bord - CoachHub</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/app.css'/>">
</head>
<body>
  <main class="app-shell">
    <jsp:include page="/WEB-INF/views/shared/nav.jsp"/>
    <section class="content">
      <h1>Tableau de bord coach</h1>
      <p>Bienvenue, <c:out value="${loggedInUser.firstName}"/>.</p>
    </section>
  </main>
</body>
</html>
