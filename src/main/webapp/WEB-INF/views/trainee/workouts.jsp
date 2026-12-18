<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="coachhub-context" content="<c:url value='/'/>">
  <title>Mes entrainements - CoachHub</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/app.css?v=eddea4c52e48'/>">
</head>
<body>
  <main class="app-shell">
    <jsp:include page="/WEB-INF/views/shared/nav.jsp"/>
    <section class="content">
      <p><a href="<c:url value='/trainee/dashboard'/>">Retour au tableau de bord</a></p>
      <h1>Mes seances d'entrainement</h1>

      <section class="form-panel">
        <h2><c:choose><c:when test="${not empty editId}">Modifier une seance</c:when><c:otherwise>Ajouter une seance</c:otherwise></c:choose></h2>
        <c:if test="${not empty errors}">
          <div class="error-summary" role="alert">
            <c:forEach var="error" items="${errors}">
              <p><c:out value="${error.value}"/></p>
            </c:forEach>
          </div>
        </c:if>
        <form method="post" action="<c:url value='/trainee/workouts'/>">
          <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
          <input type="hidden" name="action" value="save">
          <c:if test="${not empty editId}">
            <input type="hidden" name="id" value="<c:out value='${editId}'/>">
          </c:if>
          <div class="field-grid">
            <label>Date
              <input type="date" name="performedOn" value="<c:out value='${form.performedOn}'/>" required>
            </label>
            <label class="full-width" for="exerciseName">Exercice
              <input type="text" name="exerciseName" id="exerciseName" maxlength="100" value="<c:out value='${form.exerciseName}'/>" autocomplete="off" required>
            </label>
            <label for="exerciseMuscleFilter">Filtrer par groupe musculaire
              <select id="exerciseMuscleFilter" disabled>
                <option value="">Tous les muscles</option>
              </select>
            </label>
            <p id="exerciseLookupStatus" class="form-help full-width" role="status">Saisissez au moins deux caracteres pour rechercher. La saisie manuelle reste disponible.</p>
            <div id="exerciseLookupResults" class="exercise-results full-width" aria-live="polite"></div>
            <label>Poids (kg)
              <input type="number" name="weightKg" min="0" max="999.99" step="0.01" value="<c:out value='${form.weightKg}'/>" required>
            </label>
            <label>Repetitions
              <input type="number" name="reps" min="1" max="999" step="1" value="<c:out value='${form.reps}'/>" required>
            </label>
            <label>RIR
              <select name="rir">
                <option value="">Non renseigne</option>
                <c:forEach var="value" begin="0" end="5">
                  <option value="${value}" <c:if test="${form.rir == value}">selected</c:if>><c:out value="${value}"/></option>
                </c:forEach>
              </select>
            </label>
            <label class="checkbox-label">
              <input type="checkbox" name="unilateral" value="true" <c:if test="${form.unilateral == 'true'}">checked</c:if>>
              Exercice unilateral
            </label>
            <label class="full-width">Notes
              <textarea name="notes" rows="3" maxlength="5000"><c:out value="${form.notes}"/></textarea>
            </label>
          </div>
          <div class="form-actions">
            <button type="submit"><c:choose><c:when test="${not empty editId}">Enregistrer les modifications</c:when><c:otherwise>Ajouter la seance</c:otherwise></c:choose></button>
            <c:if test="${not empty editId}">
              <a class="button-link button-secondary" href="<c:url value='/trainee/workouts'/>">Annuler</a>
            </c:if>
          </div>
        </form>
      </section>

      <section class="list-section">
        <h2>Historique</h2>
        <c:choose>
          <c:when test="${empty workouts}">
            <p>Aucune seance pour le moment. Ajoutez votre premiere seance ci-dessus.</p>
          </c:when>
          <c:otherwise>
            <div class="table-wrap">
              <table>
                <thead>
                  <tr><th>Date</th><th>Exercice</th><th>Charge</th><th>Repetitions</th><th>RIR</th><th>Unilateral</th><th>Notes</th><th>Actions</th></tr>
                </thead>
                <tbody>
                  <c:forEach var="workout" items="${workouts}">
                    <tr>
                      <td><c:out value="${workout.performedOn}"/></td>
                      <td><c:out value="${workout.exerciseName}"/></td>
                      <td><c:out value="${workout.weightKg}"/> kg</td>
                      <td><c:out value="${workout.reps}"/></td>
                      <td><c:out value="${workout.rir == null ? '-' : workout.rir}"/></td>
                      <td><c:out value="${workout.unilateral ? 'Oui' : 'Non'}"/></td>
                      <td><c:out value="${workout.notes}"/></td>
                      <td>
                        <div class="record-actions">
                          <a href="<c:url value='/trainee/workouts'><c:param name='edit' value='${workout.id}'/></c:url>">Modifier</a>
                          <form method="post" action="<c:url value='/trainee/workouts'/>" onsubmit="return confirm('Supprimer cette seance ?');">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="<c:out value='${workout.id}'/>">
                            <button class="danger-button" type="submit">Supprimer</button>
                          </form>
                        </div>
                      </td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>
          </c:otherwise>
        </c:choose>
      </section>
    </section>
  </main>
  <script src="<c:url value='/assets/js/exerciseLookup.js?v=c7e01d6e3f5e'/>"></script>
</body>
</html>
