<!-- File: /var/home/yacine/Projects/Zed/ProjAppDist/coachhub/src/main/webapp/WEB-INF/views/trainee/dashboard.jsp -->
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
      <h1>Tableau de bord trainee</h1>
      <p>Bienvenue, <c:out value="${loggedInUser.firstName}"/>.</p>
      <div class="dashboard-cards">
        <section class="dashboard-card">
          <p class="eyebrow">Entrainement</p>
          <h2><c:out value="${workoutCount}"/> seances enregistrees</h2>
          <p>Consultez, ajoutez, modifiez ou supprimez vos seances.</p>
          <a class="button-link" href="<c:url value='/trainee/workouts'/>">Gerer mes seances</a>
        </section>
        <section class="dashboard-card">
          <p class="eyebrow">Nutrition</p>
          <h2><c:out value="${mealCount}"/> repas enregistres</h2>
          <p>Suivez vos repas et leurs informations nutritionnelles.</p>
          <a class="button-link" href="<c:url value='/trainee/meals'/>">Gerer mes repas</a>
        </section>
      </div>
    </section>
  </main>
</body>
</html>
