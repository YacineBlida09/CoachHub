<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Tableau de bord - CoachHub</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/app.css?v=a212d0d58ed4'/>">
</head>
<body>
  <main class="app-shell">
    <jsp:include page="/WEB-INF/views/shared/nav.jsp"/>
    <section class="dashboard-content">
      <header class="welcome-panel">
        <div>
          <p class="eyebrow"><c:out value="${currentDate}"/></p>
          <h1>Bonjour, <c:out value="${loggedInUser.firstName}"/>.</h1>
          <p><c:out value="${motivation}"/></p>
        </div>
        <a class="button-link" href="<c:url value='/trainee/workouts'/>">Commencer une seance</a>
      </header>

      <section class="metric-grid" aria-label="Resume de l'activite">
        <article class="metric-card">
          <span class="metric-icon metric-icon-workout" aria-hidden="true">S</span>
          <div>
            <p>Seances</p>
            <strong><c:out value="${dashboard.totalWorkoutSessions}"/></strong>
            <span>au total</span>
          </div>
        </article>
        <article class="metric-card">
          <span class="metric-icon metric-icon-set" aria-hidden="true">#</span>
          <div>
            <p>Series</p>
            <strong><c:out value="${dashboard.totalWorkoutSets}"/></strong>
            <span>enregistrees</span>
          </div>
        </article>
        <article class="metric-card">
          <span class="metric-icon metric-icon-meal" aria-hidden="true">R</span>
          <div>
            <p>Repas</p>
            <strong><c:out value="${dashboard.totalMeals}"/></strong>
            <span>enregistres</span>
          </div>
        </article>
        <article class="metric-card">
          <span class="metric-icon metric-icon-week" aria-hidden="true">7</span>
          <div>
            <p>Cette semaine</p>
            <strong><c:out value="${dashboard.currentWeekWorkoutSessions}"/></strong>
            <span>seances</span>
          </div>
        </article>
      </section>

      <div class="dashboard-grid">
        <section class="dashboard-panel workout-panel">
          <div class="panel-heading">
            <div>
              <p class="eyebrow">Entrainement</p>
              <h2>Votre progression</h2>
            </div>
            <a href="<c:url value='/trainee/workouts'/>">Voir l'historique</a>
          </div>

          <h3>Activite des 8 dernieres semaines</h3>
          <c:choose>
            <c:when test="${dashboard.totalWorkoutSessions == 0}">
              <p class="empty-state">Aucune activite d'entrainement disponible.</p>
            </c:when>
            <c:otherwise>
              <div class="activity-chart" aria-label="Frequence des seances par semaine">
                <c:forEach var="week" items="${dashboard.weeklyActivity}">
                  <div class="chart-column" title="${week.sessionCount} seance(s)">
                    <div class="chart-value"><c:out value="${week.sessionCount}"/></div>
                    <div class="chart-bar" style="height: ${week.sessionCount * 18 + 8}px"></div>
                    <div class="chart-label"><c:out value="${week.weekLabel}"/></div>
                  </div>
                </c:forEach>
              </div>
            </c:otherwise>
          </c:choose>

          <div class="workout-details">
            <div>
              <h3>Seances recentes</h3>
              <c:choose>
                <c:when test="${empty dashboard.recentSessions}">
                  <p class="empty-state">Aucune seance recente.</p>
                </c:when>
                <c:otherwise>
                  <ul class="compact-list">
                    <c:forEach var="session" items="${dashboard.recentSessions}">
                      <li>
                        <strong><c:out value="${session.performedOn}"/></strong>
                        <span><c:out value="${session.setCount}"/> serie(s) - <c:out value="${session.exercises}"/></span>
                      </li>
                    </c:forEach>
                  </ul>
                </c:otherwise>
              </c:choose>
            </div>
            <div>
              <h3>Exercices frequents</h3>
              <c:choose>
                <c:when test="${empty dashboard.exerciseFrequencies}">
                  <p class="empty-state">Aucun exercice enregistre.</p>
                </c:when>
                <c:otherwise>
                  <ul class="compact-list">
                    <c:forEach var="exercise" items="${dashboard.exerciseFrequencies}">
                      <li>
                        <strong><c:out value="${exercise.exerciseName}"/></strong>
                        <span><c:out value="${exercise.setCount}"/> serie(s)</span>
                      </li>
                    </c:forEach>
                  </ul>
                </c:otherwise>
              </c:choose>
            </div>
          </div>
        </section>

        <aside class="dashboard-column">
          <section class="dashboard-panel nutrition-panel">
            <div class="panel-heading">
              <div>
                <p class="eyebrow">Nutrition aujourd'hui</p>
                <h2><c:out value="${dashboard.todayNutrition.calories}"/> kcal</h2>
              </div>
              <a href="<c:url value='/trainee/meals'/>">Gerer</a>
            </div>

            <c:choose>
              <c:when test="${dashboard.todayNutrition.mealCount == 0}">
                <p class="empty-state">Aucun repas enregistre aujourd'hui.</p>
              </c:when>
              <c:otherwise>
                <div class="macro-list">
                  <div class="macro-row">
                    <span>Proteines</span>
                    <strong><c:out value="${dashboard.todayNutrition.proteinG}"/> g</strong>
                    <div class="macro-track"><span class="macro-protein" style="width: ${dashboard.todayNutrition.proteinPercent}%"></span></div>
                  </div>
                  <div class="macro-row">
                    <span>Glucides</span>
                    <strong><c:out value="${dashboard.todayNutrition.carbsG}"/> g</strong>
                    <div class="macro-track"><span class="macro-carbs" style="width: ${dashboard.todayNutrition.carbsPercent}%"></span></div>
                  </div>
                  <div class="macro-row">
                    <span>Lipides</span>
                    <strong><c:out value="${dashboard.todayNutrition.fatG}"/> g</strong>
                    <div class="macro-track"><span class="macro-fat" style="width: ${dashboard.todayNutrition.fatPercent}%"></span></div>
                  </div>
                </div>
              </c:otherwise>
            </c:choose>
          </section>

          <section class="dashboard-panel quick-actions">
            <p class="eyebrow">Actions rapides</p>
            <h2>Que voulez-vous faire ?</h2>
            <div class="quick-action-grid">
              <a href="<c:url value='/trainee/workouts'/>"><span>+</span> Ajouter une seance</a>
              <a href="<c:url value='/trainee/meals'/>"><span>+</span> Ajouter un repas</a>
              <a href="<c:url value='/trainee/workouts'/>"><span>&#8594;</span> Historique seances</a>
              <a href="<c:url value='/trainee/meals'/>"><span>&#8594;</span> Historique repas</a>
            </div>
          </section>
        </aside>
      </div>

      <section class="dashboard-panel recent-activity">
        <div class="panel-heading">
          <div>
            <p class="eyebrow">Activite recente</p>
            <h2>Derniers mouvements</h2>
          </div>
        </div>
        <c:choose>
          <c:when test="${empty dashboard.recentActivities}">
            <p class="empty-state">Enregistrez une seance ou un repas pour commencer votre historique.</p>
          </c:when>
          <c:otherwise>
            <ul class="activity-list">
              <c:forEach var="activity" items="${dashboard.recentActivities}">
                <li>
                  <span class="activity-badge ${activity.type == 'WORKOUT' ? 'activity-workout' : 'activity-meal'}">
                    <c:out value="${activity.type == 'WORKOUT' ? 'S' : 'R'}"/>
                  </span>
                  <div>
                    <strong><c:out value="${activity.title}"/></strong>
                    <p><c:out value="${activity.detail}"/></p>
                  </div>
                  <time><c:out value="${activity.occurredAt}"/></time>
                </li>
              </c:forEach>
            </ul>
          </c:otherwise>
        </c:choose>
      </section>
    </section>
  </main>
</body>
</html>
