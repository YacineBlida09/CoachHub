(function () {
    "function" === typeof window && function () {
        var input = document.getElementById("exerciseName");
        var datalist = document.getElementById("exerciseSuggestions");
        var status = document.getElementById("exerciseLookupStatus");
        if (!input || !datalist) {
            return;
        }
        var base = document.querySelector("meta[name='coachhub-context']");
        var context = base ? base.content : "";
        var timeoutId = null;

        input.addEventListener("input", function () {
            window.clearTimeout(timeoutId);
            var query = input.value.trim();
            if (query.length < 2) {
                datalist.replaceChildren();
                if (status) {
                    status.textContent = "";
                }
                return;
            }
            if (status) {
                status.textContent = "";
            }
            timeoutId = window.setTimeout(function () {
                fetch(context + "api/lookup/exercises?q=" + encodeURIComponent(query), {
                    headers: { "Accept": "application/json" }
                }).then(function (response) {
                    if (!response.ok) {
                        return response.json().then(function (body) {
                            throw new Error(body.error || "Suggestions indisponibles.");
                        });
                    }
                    return response.json();
                }).then(function (body) {
                    datalist.replaceChildren();
                    var data = body.data || [];
                    data.forEach(function (item) {
                        var option = document.createElement("option");
                        option.value = item.name;
                        datalist.appendChild(option);
                    });
                }).catch(function (error) {
                    datalist.replaceChildren();
                    if (status) {
                        status.textContent = error.message
                            || "Suggestions indisponibles; vous pouvez saisir le nom manuellement.";
                    }
                });
            }, 300);
        });
    }();
})();
