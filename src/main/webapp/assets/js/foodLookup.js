(function () {
    var input = document.getElementById("foodLookup");
    var results = document.getElementById("foodResults");
    var button = document.getElementById("foodLookupButton");
    var portion = document.getElementById("foodPortion");
    if (!input || !results || !button || !portion) {
        return;
    }
    var base = document.querySelector("meta[name='coachhub-context']");
    var context = base ? base.content : "";
    var selectedFood = null;

    function setField(name, value) {
        var field = document.querySelector("[name='" + name + "']");
        if (field) {
            field.value = value === null || value === undefined ? "" : value;
        }
    }

    function scaledValue(value, grams, decimals) {
        if (value === null || value === undefined || !Number.isFinite(Number(value))) {
            return "";
        }
        var amount = Number(value) * grams / 100;
        return decimals === 0 ? Math.round(amount) : amount.toFixed(decimals);
    }

    function applySelectedFood() {
        if (!selectedFood) {
            return;
        }
        var grams = Number(portion.value);
        if (!Number.isFinite(grams) || grams <= 0) {
            setField("calories", "");
            setField("proteinG", "");
            setField("carbsG", "");
            setField("fatG", "");
            return;
        }
        setField("calories", scaledValue(selectedFood.caloriesPer100g, grams, 0));
        setField("proteinG", scaledValue(selectedFood.proteinPer100g, grams, 2));
        setField("carbsG", scaledValue(selectedFood.carbsPer100g, grams, 2));
        setField("fatG", scaledValue(selectedFood.fatPer100g, grams, 2));
    }

    function showMessage(message) {
        var status = document.createElement("p");
        status.className = "form-help";
        status.setAttribute("role", "status");
        status.textContent = message;
        results.replaceChildren(status);
    }

    function nutritionSummary(item) {
        var values = [];
        if (item.caloriesPer100g !== null && item.caloriesPer100g !== undefined) {
            values.push("Calories : " + item.caloriesPer100g + " kcal");
        }
        if (item.proteinPer100g !== null && item.proteinPer100g !== undefined) {
            values.push("Proteines : " + item.proteinPer100g + " g");
        }
        if (item.carbsPer100g !== null && item.carbsPer100g !== undefined) {
            values.push("Glucides : " + item.carbsPer100g + " g");
        }
        if (item.fatPer100g !== null && item.fatPer100g !== undefined) {
            values.push("Lipides : " + item.fatPer100g + " g");
        }
        return values.length ? "Pour 100 g - " + values.join(" - ")
                : "Valeurs nutritionnelles indisponibles";
    }

    function renderFood(item) {
        var option = document.createElement("button");
        option.type = "button";
        option.className = "food-result";

        var name = document.createElement("strong");
        name.className = "food-result-name";
        name.textContent = item.name;
        option.appendChild(name);

        var nutrition = document.createElement("span");
        nutrition.className = "food-result-nutrition";
        nutrition.textContent = nutritionSummary(item);
        option.appendChild(nutrition);

        option.addEventListener("click", function () {
            selectedFood = item;
            setField("description", item.name);
            applySelectedFood();
        });
        results.appendChild(option);
    }

    function searchFoods() {
        selectedFood = null;
        var query = input.value.trim();
        if (query.length < 2) {
            showMessage("Saisissez au moins deux caracteres pour rechercher.");
            return;
        }
        showMessage("Recherche en cours...");
        button.disabled = true;
        fetch(context + "api/lookup/foods?q=" + encodeURIComponent(query), {
            headers: { "Accept": "application/json" }
        }).then(function (response) {
            return response.json().catch(function () {
                throw new Error("Reponse invalide du service alimentaire.");
            }).then(function (body) {
                if (!response.ok) {
                    throw new Error(body.error || "Recherche indisponible.");
                }
                return body;
            });
        }).then(function (body) {
            var data = Array.isArray(body.data) ? body.data : [];
            results.replaceChildren();
            data.forEach(function (item) {
                if (item && typeof item.name === "string" && item.name.trim()) {
                    renderFood(item);
                }
            });
            if (results.childElementCount === 0) {
                showMessage("Aucun produit trouve.");
            }
        }).catch(function (error) {
            showMessage(error.message || "Recherche indisponible pour le moment.");
        }).finally(function () {
            button.disabled = false;
        });
    }

    button.addEventListener("click", searchFoods);
    input.addEventListener("keydown", function (event) {
        if (event.key === "Enter") {
            event.preventDefault();
            searchFoods();
        }
    });
    portion.addEventListener("input", applySelectedFood);
})();
