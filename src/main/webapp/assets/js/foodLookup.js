(function () {
    var input = document.getElementById("foodLookup");
    var results = document.getElementById("foodResults");
    var button = document.getElementById("foodLookupButton");
    if (!input || !results || !button) {
        return;
    }
    var base = document.querySelector("meta[name='coachhub-context']");
    var context = base ? base.content : "";

    function setField(name, value) {
        var field = document.querySelector("[name='" + name + "']");
        if (field && value !== null && value !== undefined) {
            field.value = value;
        }
    }

    button.addEventListener("click", function () {
        var query = input.value.trim();
        if (query.length < 2) {
            return;
        }
        results.replaceChildren();
        fetch(context + "api/lookup/foods?q=" + encodeURIComponent(query), {
            headers: { "Accept": "application/json" }
        }).then(function (response) {
            if (!response.ok) {
                return response.json().then(function (body) {
                    throw new Error(body.error || "Recherche indisponible.");
                });
            }
            return response.json();
        }).then(function (body) {
            var data = body.data || [];
            data.forEach(function (item) {
                var option = document.createElement("button");
                option.type = "button";
                option.className = "button-link";
                option.textContent = item.name;
                option.addEventListener("click", function () {
                    setField("description", item.name);
                    setField("calories", item.caloriesPer100g);
                    setField("proteinG", item.proteinPer100g);
                    setField("carbsG", item.carbsPer100g);
                    setField("fatG", item.fatPer100g);
                });
                results.appendChild(option);
            });
            if (data.length === 0) {
                var empty = document.createElement("p");
                empty.textContent = "Aucun produit trouve.";
                results.appendChild(empty);
            }
        }).catch(function (error) {
            var empty = document.createElement("p");
            empty.textContent = error.message || "Recherche indisponible pour le moment.";
            results.replaceChildren(empty);
        });
    });
})();
