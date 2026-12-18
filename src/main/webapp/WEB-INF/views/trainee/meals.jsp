<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="coachhub-context" content="<c:url value='/'/>">
  <title>Mes repas - CoachHub</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/app.css?v=eddea4c52e48'/>">
</head>
<body>
  <main class="app-shell">
    <jsp:include page="/WEB-INF/views/shared/nav.jsp"/>
    <section class="content">
      <p><a href="<c:url value='/trainee/dashboard'/>">Retour au tableau de bord</a></p>
      <h1>Mon suivi nutritionnel</h1>

      <section class="form-panel">
        <h2><c:choose><c:when test="${not empty editId}">Modifier un repas</c:when><c:otherwise>Ajouter un repas</c:otherwise></c:choose></h2>
        <div class="food-lookup-controls">
          <label class="full-width">Rechercher un aliment (Open Food Facts)
            <input type="search" id="foodLookup" placeholder="Exemple: poulet riz">
          </label>
          <label for="foodPortion">Portion pour le calcul (g)
            <input type="number" id="foodPortion" min="1" max="10000" step="1" value="100">
          </label>
        </div>
        <p class="form-help">Les valeurs sont calculees depuis les informations disponibles pour 100 g. Ajustez la portion ou les champs avant l'enregistrement; une valeur absente reste vide. La portion sert au calcul et n'est pas enregistree.</p>
        <button type="button" id="foodLookupButton" class="button-link">Rechercher</button>
        <div id="foodResults" class="food-results" aria-live="polite"></div>
        <c:if test="${not empty errors}">
          <div class="error-summary" role="alert">
            <c:forEach var="error" items="${errors}">
              <p><c:out value="${error.value}"/></p>
            </c:forEach>
          </div>
        </c:if>
        <form method="post" action="<c:url value='/trainee/meals'/>">
          <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
          <input type="hidden" name="action" value="save">
          <c:if test="${not empty editId}">
            <input type="hidden" name="id" value="<c:out value='${editId}'/>">
          </c:if>
          <div class="field-grid">
            <label>Date et heure
              <input type="datetime-local" name="eatenAt" step="1" value="<c:out value='${form.eatenAt}'/>" required>
            </label>
            <label>Type de repas
              <select name="mealType" required>
                <option value="">Selectionner</option>
                <option value="BREAKFAST" <c:if test="${form.mealType == 'BREAKFAST'}">selected</c:if>>Petit-dejeuner</option>
                <option value="LUNCH" <c:if test="${form.mealType == 'LUNCH'}">selected</c:if>>Dejeuner</option>
                <option value="DINNER" <c:if test="${form.mealType == 'DINNER'}">selected</c:if>>Diner</option>
                <option value="SNACK" <c:if test="${form.mealType == 'SNACK'}">selected</c:if>>Collation</option>
              </select>
            </label>
            <label>Description
              <input type="text" name="description" maxlength="255" value="<c:out value='${form.description}'/>" required>
            </label>
            <label>Calories (kcal)
              <input type="number" name="calories" min="0" step="1" value="<c:out value='${form.calories}'/>" required>
            </label>
            <label>Proteines (g)
              <input type="number" name="proteinG" min="0" max="999.99" step="0.01" value="<c:out value='${form.proteinG}'/>">
            </label>
            <label>Glucides (g)
              <input type="number" name="carbsG" min="0" max="999.99" step="0.01" value="<c:out value='${form.carbsG}'/>">
            </label>
            <label>Lipides (g)
              <input type="number" name="fatG" min="0" max="999.99" step="0.01" value="<c:out value='${form.fatG}'/>">
            </label>
            <label class="full-width">Notes
              <textarea name="notes" rows="3" maxlength="5000"><c:out value="${form.notes}"/></textarea>
            </label>
          </div>
          <div class="form-actions">
            <button type="submit"><c:choose><c:when test="${not empty editId}">Enregistrer les modifications</c:when><c:otherwise>Ajouter le repas</c:otherwise></c:choose></button>
            <c:if test="${not empty editId}">
              <a class="button-link button-secondary" href="<c:url value='/trainee/meals'/>">Annuler</a>
            </c:if>
          </div>
        </form>
      </section>

      <section class="list-section">
        <h2>Historique des repas</h2>
        <c:choose>
          <c:when test="${empty meals}">
            <p>Aucun repas pour le moment. Ajoutez votre premier repas ci-dessus.</p>
          </c:when>
          <c:otherwise>
            <div class="table-wrap">
              <table>
                <thead>
                  <tr><th>Date et heure</th><th>Type</th><th>Description</th><th>Calories</th><th>Proteines</th><th>Glucides</th><th>Lipides</th><th>Actions</th></tr>
                </thead>
                <tbody>
                  <c:forEach var="meal" items="${meals}">
                    <tr>
                      <td><c:out value="${meal.eatenAt}"/></td>
                      <td><c:out value="${meal.mealType}"/></td>
                      <td><c:out value="${meal.description}"/></td>
                      <td><c:out value="${meal.calories}"/> kcal</td>
                      <td><c:out value="${meal.proteinG}"/> g</td>
                      <td><c:out value="${meal.carbsG}"/> g</td>
                      <td><c:out value="${meal.fatG}"/> g</td>
                      <td>
                        <div class="record-actions">
                          <a href="<c:url value='/trainee/meals'><c:param name='edit' value='${meal.id}'/></c:url>">Modifier</a>
                          <form method="post" action="<c:url value='/trainee/meals'/>" onsubmit="return confirm('Supprimer ce repas ?');">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="<c:out value='${meal.id}'/>">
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
  <script src="<c:url value='/assets/js/foodLookup.js?v=1bfcc65437c5'/>"></script>
</body>
</html>
