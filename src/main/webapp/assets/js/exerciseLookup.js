(function () {
    var input = document.getElementById("exerciseName");
    var results = document.getElementById("exerciseLookupResults");
    var status = document.getElementById("exerciseLookupStatus");
    var filter = document.getElementById("exerciseMuscleFilter");
    if (!input || !results || !status || !filter) {
        return;
    }

    var base = document.querySelector("meta[name='coachhub-context']");
    var context = base ? base.content : "";
    var timeoutId = null;
    var requestId = 0;
    var exercises = [];

    function showMessage(message) {
        var empty = document.createElement("p");
        empty.className = "empty-state";
        empty.textContent = message;
        results.replaceChildren(empty);
    }

    function listValues(values) {
        return Array.isArray(values)
                ? values.filter(function (value) {
                    return typeof value === "string" && value.trim();
                })
                : [];
    }

    function appendDetails(cardBody, label, values) {
        var items = listValues(values);
        var detail = document.createElement("span");
        detail.className = "exercise-card-detail";
        var title = document.createElement("strong");
        title.textContent = label + ": ";
        detail.appendChild(title);
        var text = document.createElement("span");
        text.textContent = items.length ? items.join(", ") : "Non renseigne";
        detail.appendChild(text);
        cardBody.appendChild(detail);
    }

    function makeCard(exercise) {
        var card = document.createElement("button");
        card.type = "button";
        card.className = "exercise-card";
        card.setAttribute("aria-pressed", "false");

        var imageBox = document.createElement("span");
        imageBox.className = "exercise-card-image";
        imageBox.setAttribute("aria-hidden", "true");
        if (typeof exercise.imageUrl === "string" && exercise.imageUrl) {
            var image = document.createElement("img");
            image.src = exercise.imageUrl;
            image.alt = "";
            image.loading = "lazy";
            image.addEventListener("error", function () {
                var fallback = document.createElement("span");
                fallback.textContent = "Image indisponible";
                imageBox.replaceChildren(fallback);
            });
            imageBox.appendChild(image);
        } else {
            var noImage = document.createElement("span");
            noImage.textContent = "Image indisponible";
            imageBox.appendChild(noImage);
        }
        card.appendChild(imageBox);

        var body = document.createElement("span");
        body.className = "exercise-card-body";
        var name = document.createElement("strong");
        name.className = "exercise-card-name";
        name.textContent = exercise.name;
        body.appendChild(name);
        appendDetails(body, "Muscles", exercise.muscles);
        appendDetails(body, "Materiel", exercise.equipment);
        card.appendChild(body);

        card.addEventListener("click", function () {
            input.value = exercise.name;
            input.focus();
            status.textContent = "Exercice selectionne. Vous pouvez encore modifier le nom.";
            exercises.forEach(function (item) {
                item.card.setAttribute("aria-pressed", item.card === card ? "true" : "false");
            });
        });
        return card;
    }

    function renderExercises() {
        var selectedMuscle = filter.value;
        var visible = exercises.filter(function (exercise) {
            return !selectedMuscle || listValues(exercise.muscles).indexOf(selectedMuscle) !== -1;
        });
        results.replaceChildren();
        if (visible.length === 0) {
            showMessage(selectedMuscle
                    ? "Aucun exercice pour ce groupe musculaire."
                    : "Aucun exercice trouve.");
            return;
        }
        visible.forEach(function (exercise) {
            results.appendChild(exercise.card);
        });
    }

    function updateMuscleFilter() {
        var selected = new Set();
        exercises.forEach(function (exercise) {
            listValues(exercise.muscles).forEach(function (muscle) {
                selected.add(muscle);
            });
        });

        filter.replaceChildren();
        var all = document.createElement("option");
        all.value = "";
        all.textContent = "Tous les muscles";
        filter.appendChild(all);
        Array.from(selected).sort().forEach(function (muscle) {
            var option = document.createElement("option");
            option.value = muscle;
            option.textContent = muscle;
            filter.appendChild(option);
        });
        filter.value = "";
        filter.disabled = selected.size === 0;
    }

    function search(query, id) {
        status.textContent = "Recherche en cours...";
        fetch(context + "api/lookup/exercises?q=" + encodeURIComponent(query), {
            headers: { "Accept": "application/json" }
        }).then(function (response) {
            return response.json().catch(function () {
                return {};
            }).then(function (body) {
                if (!response.ok) {
                    throw new Error(body.error || "Suggestions indisponibles.");
                }
                return body;
            });
        }).then(function (body) {
            if (id !== requestId) {
                return;
            }
            var data = Array.isArray(body.data) ? body.data : [];
            exercises = data.filter(function (item) {
                return item && typeof item.name === "string" && item.name.trim();
            }).map(function (item) {
                return {
                    name: item.name,
                    muscles: listValues(item.muscles),
                    equipment: listValues(item.equipment),
                    imageUrl: item.imageUrl,
                    card: null
                };
            });
            exercises.forEach(function (exercise) {
                exercise.card = makeCard(exercise);
            });
            updateMuscleFilter();
            renderExercises();
            status.textContent = exercises.length
                    ? exercises.length + " exercice(s) trouve(s)."
                    : "Aucun exercice trouve.";
        }).catch(function (error) {
            if (id !== requestId) {
                return;
            }
            exercises = [];
            updateMuscleFilter();
            results.replaceChildren();
            status.textContent = (error.message || "Suggestions indisponibles.")
                    + " Vous pouvez saisir le nom manuellement.";
        });
    }

    input.addEventListener("input", function () {
        window.clearTimeout(timeoutId);
        var id = ++requestId;
        var query = input.value.trim();
        exercises = [];
        updateMuscleFilter();
        if (query.length < 2) {
            status.textContent = "Saisissez au moins deux caracteres pour rechercher.";
            results.replaceChildren();
            return;
        }
        status.textContent = "Recherche en cours...";
        results.replaceChildren();
        timeoutId = window.setTimeout(function () {
            search(query, id);
        }, 300);
    });

    input.addEventListener("keydown", function (event) {
        if (event.key === "Enter") {
            event.preventDefault();
        }
    });

    filter.addEventListener("change", renderExercises);
})();
