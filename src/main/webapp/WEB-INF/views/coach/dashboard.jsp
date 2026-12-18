<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Tableau de bord coach - CoachHub</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/app.css?v=coach-details-1'/>">
</head>
<body>
  <main class="app-shell">
    <jsp:include page="/WEB-INF/views/shared/nav.jsp"/>
    <section class="content coach-dashboard">
      <header class="coach-welcome">
        <div>
          <p class="eyebrow">Espace coach</p>
          <h1>Bienvenue, <c:out value="${loggedInUser.firstName}"/> <c:out value="${loggedInUser.lastName}"/>.</h1>
          <p>Voici le suivi de vos trainees actuellement accompagnes.</p>
        </div>
        <a class="button-link" href="<c:url value='/profile'/>">Mon profil</a>
      </header>

      <section class="coach-stat-card" aria-label="Nombre de trainees actifs">
        <p class="eyebrow">Trainees actifs</p>
        <strong><c:out value="${coachDashboard.traineeCount}"/></strong>
        <span>relation(s) de coaching active(s)</span>
      </section>

      <section class="form-panel">
        <h2>Ajouter un trainee</h2>
        <c:if test="${not empty coachLinkSuccess}">
          <p class="success-message" role="status"><c:out value="${coachLinkSuccess}"/></p>
        </c:if>
        <c:if test="${not empty coachLinkError}">
          <p class="field-error" role="alert"><c:out value="${coachLinkError}"/></p>
        </c:if>
        <form method="post" action="<c:url value='/coach/trainees/link'/>">
          <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
          <label for="trainee-email">E-mail du compte trainee</label>
          <input id="trainee-email" type="email" name="email" autocomplete="email" required>
          <button type="submit">Ajouter a mon equipe</button>
        </form>
      </section>

      <section class="list-section coach-panel">
        <div class="coach-section-heading">
          <div>
            <p class="eyebrow">Votre equipe</p>
            <h2>Trainees suivis</h2>
          </div>
          <span><c:out value="${coachDashboard.traineeCount}"/> actif(s)</span>
        </div>
        <c:choose>
          <c:when test="${empty coachDashboard.trainees}">
            <p class="empty-state">Aucun trainee n'est actuellement lie a votre compte.</p>
          </c:when>
          <c:otherwise>
            <div class="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Trainee</th>
                    <th>E-mail</th>
                    <th>Relation</th>
                    <th>Derniere activite</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="trainee" items="${coachDashboard.trainees}">
                    <tr>
                      <td>
                        <c:url var="traineeDetailsUrl" value="/coach/trainee">
                          <c:param name="id" value="${trainee.traineeId}"/>
                        </c:url>
                        <a href="${traineeDetailsUrl}"><strong><c:out value="${trainee.firstName}"/> <c:out value="${trainee.lastName}"/></strong></a>
                      </td>
                      <td><a href="mailto:<c:out value='${trainee.email}'/>"><c:out value="${trainee.email}"/></a></td>
                      <td><span class="coach-status"><c:out value="${trainee.status}"/></span></td>
                      <td>
                        <c:choose>
                          <c:when test="${empty trainee.lastActivityDate}">Aucune seance</c:when>
                          <c:otherwise><c:out value="${trainee.lastActivityDate}"/></c:otherwise>
                        </c:choose>
                      </td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>
          </c:otherwise>
        </c:choose>
      </section>

      <section class="list-section coach-panel">
        <div class="coach-section-heading">
          <div>
            <p class="eyebrow">Entrainement</p>
            <h2>Activite recente</h2>
          </div>
        </div>
        <c:choose>
          <c:when test="${empty coachDashboard.recentActivities}">
            <p class="empty-state">Aucune seance recente de vos trainees actifs.</p>
          </c:when>
          <c:otherwise>
            <ul class="coach-activity-list">
              <c:forEach var="activity" items="${coachDashboard.recentActivities}">
                <li>
                  <span class="coach-activity-mark" aria-hidden="true">S</span>
                  <div>
                    <strong><c:out value="${activity.traineeName}"/></strong>
                    <p><c:out value="${activity.setCount}"/> serie(s)<c:if test="${not empty activity.exercises}"> - <c:out value="${activity.exercises}"/></c:if></p>
                  </div>
                  <time><c:out value="${activity.performedOn}"/></time>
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
