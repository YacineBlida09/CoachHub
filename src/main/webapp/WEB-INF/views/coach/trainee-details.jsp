<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="coachhub-context" content="<c:url value='/'/>">
  <title>Suivi trainee - CoachHub</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/app.css?v=coach-details-1'/>">
</head>
<body>
  <main class="app-shell">
    <jsp:include page="/WEB-INF/views/shared/nav.jsp"/>
    <section class="content coach-trainee-details">
      <p><a href="<c:url value='/coach/dashboard'/>">Retour au tableau de bord</a></p>
      <header class="coach-welcome">
        <div>
          <p class="eyebrow">Trainee suivi</p>
          <h1><c:out value="${traineeDetails.trainee.firstName}"/> <c:out value="${traineeDetails.trainee.lastName}"/></h1>
          <p><a href="mailto:<c:out value='${traineeDetails.trainee.email}'/>"><c:out value="${traineeDetails.trainee.email}"/></a></p>
        </div>
      </header>

      <section class="detail-grid">
        <article class="dashboard-panel profile-card">
          <p class="eyebrow">Profil</p>
          <h2>Informations disponibles</h2>
          <dl>
            <div><dt>Telephone</dt><dd><c:out value="${empty traineeDetails.trainee.phone ? 'Non renseigne' : traineeDetails.trainee.phone}"/></dd></div>
            <div><dt>Date de naissance</dt><dd><c:out value="${empty traineeDetails.trainee.birthDate ? 'Non renseignee' : traineeDetails.trainee.birthDate}"/></dd></div>
            <div><dt>Taille</dt><dd><c:choose><c:when test="${traineeDetails.trainee.heightCm > 0}"><c:out value="${traineeDetails.trainee.heightCm}"/> cm</c:when><c:otherwise>Non renseignee</c:otherwise></c:choose></dd></div>
          </dl>
        </article>
        <article class="dashboard-panel">
          <p class="eyebrow">Exercices</p>
          <h2>Activite par exercice</h2>
          <c:choose>
            <c:when test="${empty traineeDetails.exerciseFrequencies}">
              <p class="empty-state">Aucun exercice enregistre.</p>
            </c:when>
            <c:otherwise>
              <ul class="compact-list">
                <c:forEach var="exercise" items="${traineeDetails.exerciseFrequencies}">
                  <li><strong><c:out value="${exercise.exerciseName}"/></strong><span><c:out value="${exercise.setCount}"/> serie(s)</span></li>
                </c:forEach>
              </ul>
            </c:otherwise>
          </c:choose>
        </article>
      </section>

      <section class="dashboard-panel detail-panel">
        <p class="eyebrow">Activite combinee</p>
        <h2>Activite recente</h2>
        <c:choose>
          <c:when test="${empty traineeDetails.recentActivities}">
            <p class="empty-state">Aucune activite enregistree pour le moment.</p>
          </c:when>
          <c:otherwise>
            <ul class="activity-list">
              <c:forEach var="activity" items="${traineeDetails.recentActivities}">
                <li>
                  <span class="activity-badge ${activity.type == 'WORKOUT' ? 'activity-workout' : 'activity-meal'}"><c:out value="${activity.type == 'WORKOUT' ? 'S' : 'R'}"/></span>
                  <div><strong><c:out value="${activity.title}"/></strong><p><c:out value="${activity.detail}"/></p></div>
                  <time><c:out value="${activity.occurredAt}"/></time>
                </li>
              </c:forEach>
            </ul>
          </c:otherwise>
        </c:choose>
      </section>

      <section class="dashboard-panel detail-panel">
        <p class="eyebrow">Entrainement</p>
        <h2>Historique des series</h2>
        <c:choose>
          <c:when test="${empty traineeDetails.workouts}">
            <p class="empty-state">Aucune serie enregistree.</p>
          </c:when>
          <c:otherwise>
            <div class="table-wrap">
              <table>
                <thead><tr><th>Date</th><th>Exercice</th><th>Charge</th><th>Repetitions</th><th>RIR</th><th>Notes</th></tr></thead>
                <tbody>
                  <c:forEach var="workout" items="${traineeDetails.workouts}">
                    <tr>
                      <td><c:out value="${workout.performedOn}"/></td>
                      <td><c:out value="${workout.exerciseName}"/></td>
                      <td><c:out value="${workout.weightKg}"/> kg</td>
                      <td><c:out value="${workout.reps}"/></td>
                      <td><c:out value="${workout.rir == null ? '-' : workout.rir}"/></td>
                      <td><c:out value="${workout.notes}"/></td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>
          </c:otherwise>
        </c:choose>
      </section>

      <section class="dashboard-panel detail-panel">
        <p class="eyebrow">Nutrition</p>
        <h2>Historique des repas</h2>
        <c:choose>
          <c:when test="${empty traineeDetails.meals}">
            <p class="empty-state">Aucun repas enregistre.</p>
          </c:when>
          <c:otherwise>
            <div class="table-wrap">
              <table>
                <thead><tr><th>Date</th><th>Repas</th><th>Type</th><th>Calories</th><th>Proteines</th><th>Glucides</th><th>Lipides</th></tr></thead>
                <tbody>
                  <c:forEach var="meal" items="${traineeDetails.meals}">
                    <tr>
                      <td><c:out value="${meal.eatenAt}"/></td>
                      <td><c:out value="${meal.description}"/></td>
                      <td><c:out value="${meal.mealType}"/></td>
                      <td><c:out value="${meal.calories}"/> kcal</td>
                      <td><c:out value="${meal.proteinG}"/> g</td>
                      <td><c:out value="${meal.carbsG}"/> g</td>
                      <td><c:out value="${meal.fatG}"/> g</td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>
          </c:otherwise>
        </c:choose>
      </section>

      <c:if test="${not empty chatLinkId}">
        <jsp:include page="/WEB-INF/views/shared/chat-panel.jsp"/>
      </c:if>
    </section>
  </main>
</body>
</html>
