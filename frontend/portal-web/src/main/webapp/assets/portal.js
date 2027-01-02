/* ==========================================================================
   BankCore Banque Privée — Interactions UI (100% CSP 'self', Vanilla JS)
   ========================================================================== */
(function () {
    "use strict";

    var THEME_KEY = "bankcore_theme";
    var PRIVACY_KEY = "bankcore_hide_amounts";

    function applyTheme(theme) {
        document.documentElement.setAttribute("data-theme", theme);
        document.querySelectorAll("[data-theme-toggle]").forEach(function (btn) {
            btn.setAttribute("aria-pressed", theme === "dark" ? "true" : "false");
        });
    }

    function initTheme() {
        var saved = localStorage.getItem(THEME_KEY);
        if (!saved && window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches) {
            saved = "dark";
        }
        applyTheme(saved === "dark" ? "dark" : "light");

        document.querySelectorAll("[data-theme-toggle]").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var next = document.documentElement.getAttribute("data-theme") === "dark" ? "light" : "dark";
                localStorage.setItem(THEME_KEY, next);
                applyTheme(next);
            });
        });
    }

    function applyPrivacy(hidden) {
        document.body.classList.toggle("amounts-hidden", hidden);
        var btn = document.getElementById("bc-privacy-toggle");
        if (btn) {
            btn.setAttribute("aria-pressed", hidden ? "true" : "false");
        }
    }

    function initPrivacy() {
        var btn = document.getElementById("bc-privacy-toggle");
        if (!btn) {
            return;
        }
        var hidden = localStorage.getItem(PRIVACY_KEY) === "1";
        applyPrivacy(hidden);

        btn.addEventListener("click", function () {
            var next = !document.body.classList.contains("amounts-hidden");
            localStorage.setItem(PRIVACY_KEY, next ? "1" : "0");
            applyPrivacy(next);
        });
    }

    function initPasswordToggle() {
        document.querySelectorAll("[data-password-toggle]").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var targetId = btn.getAttribute("data-password-toggle");
                var input = document.getElementById(targetId);
                if (!input) {
                    return;
                }
                var isPassword = input.type === "password";
                input.type = isPassword ? "text" : "password";
                btn.setAttribute("aria-pressed", isPassword ? "true" : "false");
                var eyeOpen = btn.querySelector("[data-eye-open]");
                var eyeClosed = btn.querySelector("[data-eye-closed]");
                if (eyeOpen && eyeClosed) {
                    eyeOpen.classList.toggle("is-hidden", isPassword);
                    eyeClosed.classList.toggle("is-hidden", !isPassword);
                }
            });
        });
    }

    function initModals() {
        document.querySelectorAll("[data-modal-open]").forEach(function (trigger) {
            trigger.addEventListener("click", function () {
                var modal = document.getElementById(trigger.getAttribute("data-modal-open"));
                if (modal) {
                    modal.classList.remove("is-hidden");
                    var closeBtn = modal.querySelector("[data-modal-close]");
                    if (closeBtn) closeBtn.focus();
                }
            });
        });

        document.querySelectorAll("[data-modal-close]").forEach(function (closer) {
            closer.addEventListener("click", function () {
                var backdrop = closer.closest(".modal-backdrop");
                if (backdrop) backdrop.classList.add("is-hidden");
            });
        });

        document.addEventListener("keydown", function (e) {
            if (e.key === "Escape") {
                document.querySelectorAll(".modal-backdrop:not(.is-hidden)").forEach(function (m) {
                    m.classList.add("is-hidden");
                });
            }
        });
    }

    function initTableFilters() {
        var searchInput = document.getElementById("bc-tx-search");
        var filterButtons = document.querySelectorAll("[data-tx-filter]");
        var rows = document.querySelectorAll("[data-tx-row]");
        var emptyState = document.getElementById("bc-tx-empty");
        if (!rows.length) {
            return;
        }

        var activeType = "ALL";
        function refresh() {
            var q = searchInput ? searchInput.value.trim().toLowerCase() : "";
            var visible = 0;
            rows.forEach(function (row) {
                var type = row.getAttribute("data-tx-type") || "";
                var text = (row.textContent || "").toLowerCase();
                var show = (activeType === "ALL" || type === activeType) && (!q || text.indexOf(q) !== -1);
                row.classList.toggle("is-hidden", !show);
                if (show) visible++;
            });
            if (emptyState) emptyState.classList.toggle("is-hidden", visible > 0);
        }

        if (searchInput) searchInput.addEventListener("input", refresh);
        filterButtons.forEach(function (btn) {
            btn.addEventListener("click", function () {
                activeType = btn.getAttribute("data-tx-filter") || "ALL";
                filterButtons.forEach(function (b) { b.classList.toggle("is-active", b === btn); });
                refresh();
            });
        });
    }

    function initTransferStepper() {
        var form = document.getElementById("bc-transfer-form");
        if (!form) return;

        var step1 = document.getElementById("bc-transfer-step-1");
        var step2 = document.getElementById("bc-transfer-step-2");
        var nextBtn = document.getElementById("bc-transfer-next");
        var backBtn = document.getElementById("bc-transfer-back");
        var openModalBtn = document.getElementById("bc-transfer-open-modal");
        var modal = document.getElementById("bc-transfer-modal");
        var cancelModalBtn = document.getElementById("bc-modal-cancel");
        var confirmSubmitBtn = document.getElementById("bc-modal-confirm");
        var ind1 = document.getElementById("bc-step-ind-1");
        var ind2 = document.getElementById("bc-step-ind-2");

        function showStep(n) {
            if (!step1 || !step2) return;
            step1.classList.toggle("is-hidden", n !== 1);
            step2.classList.toggle("is-hidden", n !== 2);
            if (ind1 && ind2) {
                ind1.classList.toggle("is-active", n === 1);
                ind1.classList.toggle("is-done", n === 2);
                ind2.classList.toggle("is-active", n === 2);
            }
        }

        if (nextBtn) {
            nextBtn.addEventListener("click", function () {
                if (!form.reportValidity()) return;
                var beneficiary = form.querySelector("[name='beneficiary']").value;
                var amount = form.querySelector("[name='amount']").value;
                ["bc-summary-beneficiary", "bc-modal-beneficiary"].forEach(function (id) {
                    var el = document.getElementById(id);
                    if (el) el.textContent = beneficiary;
                });
                ["bc-summary-amount", "bc-modal-amount"].forEach(function (id) {
                    var el = document.getElementById(id);
                    if (el) el.textContent = amount + " MAD";
                });
                showStep(2);
            });
        }
        if (backBtn) backBtn.addEventListener("click", function () { showStep(1); });
        if (openModalBtn && modal) {
            openModalBtn.addEventListener("click", function () {
                modal.classList.remove("is-hidden");
                if (confirmSubmitBtn) confirmSubmitBtn.focus();
            });
        }
        if (cancelModalBtn && modal) {
            cancelModalBtn.addEventListener("click", function () { modal.classList.add("is-hidden"); });
        }
        if (confirmSubmitBtn) {
            confirmSubmitBtn.addEventListener("click", function () {
                confirmSubmitBtn.classList.add("is-loading");
                form.submit();
            });
        }
    }

    function initLoadingButtons() {
        document.querySelectorAll("form[data-loading-form]").forEach(function (form) {
            form.addEventListener("submit", function () {
                var btn = form.querySelector("button[type='submit']");
                if (btn) {
                    btn.classList.add("is-loading");
                    btn.setAttribute("aria-busy", "true");
                    btn.setAttribute("disabled", "disabled");
                }
            });
        });
    }

    function initPasswordHelper() {
        var pwd = document.getElementById("login-password");
        var helper = document.getElementById("bc-pwd-helper");
        if (!pwd || !helper) return;

        function update(showErrorIfShort) {
            var len = pwd.value.length;
            if (len === 0) {
                helper.classList.remove("is-valid", "is-invalid");
                pwd.classList.remove("has-error");
                return;
            }
            var ok = len >= 12;
            helper.classList.toggle("is-valid", ok);
            helper.classList.toggle("is-invalid", !ok && showErrorIfShort);
            pwd.classList.toggle("has-error", !ok && showErrorIfShort);
        }

        pwd.addEventListener("input", function () { update(false); });
        pwd.addEventListener("blur", function () { update(true); });
    }

    function initApiJsonRenderer() {
        var notice = document.querySelector(".notice-info");
        if (!notice) return;
        var span = notice.querySelector("span");
        if (!span) return;
        var text = span.textContent || "";
        var match = text.match(/^API\s+([^\s]+)\s+\(HTTP\s+(\d+)\)\s*:\s*([\s\S]+)$/);
        if (!match) return;

        var endpoint = match[1];
        var statusCode = match[2];
        var rawJson = match[3].trim();
        var data;
        try {
            data = JSON.parse(rawJson);
        } catch (e) {
            return;
        }

        var items = Array.isArray(data) ? data : [data];
        var title = endpoint.indexOf("audit") !== -1
                ? "Journal d'audit immuable"
                : (endpoint.indexOf("agencies") !== -1 ? "Référentiel des agences" : "Résultat " + endpoint);

        var card = document.createElement("section");
        card.className = "card stack-2";

        var header = document.createElement("div");
        header.className = "card-header";
        var h2 = document.createElement("h2");
        h2.textContent = title;
        var badge = document.createElement("span");
        badge.className = statusCode === "200" || statusCode === "201" ? "badge badge-credit" : "badge badge-debit";
        badge.textContent = items.length + (items.length > 1 ? " entrées" : " entrée");
        header.appendChild(h2);
        header.appendChild(badge);
        card.appendChild(header);

        if (!items.length || typeof items[0] !== "object" || items[0] === null) {
            var empty = document.createElement("div");
            empty.className = "empty-state";
            var p = document.createElement("p");
            p.textContent = "Aucune donnée retournée.";
            empty.appendChild(p);
            card.appendChild(empty);
        } else {
            var labels = {
                id: "ID", action: "Action", actor: "Utilisateur", actorRole: "Rôle",
                entityType: "Entité", entityId: "Réf.", ipAddress: "Adresse IP",
                occurredAt: "Date & heure", details: "Détails",
                code: "Code", name: "Nom", city: "Ville",
                monthlyInstallment: "Mensualité (MAD)", totalInterest: "Intérêts (MAD)",
                totalRepayment: "Coût total (MAD)", annualRatePercent: "Taux (%)"
            };
            var preferred = endpoint.indexOf("audit") !== -1
                    ? ["occurredAt", "actor", "actorRole", "action", "entityType", "ipAddress", "details"]
                    : Object.keys(items[0]);
            var cols = preferred.filter(function (k) { return Object.prototype.hasOwnProperty.call(items[0], k); });
            if (!cols.length) cols = Object.keys(items[0]);

            var wrap = document.createElement("div");
            wrap.className = "table-wrap";
            var table = document.createElement("table");
            table.className = "table";

            var thead = document.createElement("thead");
            var headRow = document.createElement("tr");
            cols.forEach(function (col) {
                var th = document.createElement("th");
                th.textContent = labels[col] || col;
                headRow.appendChild(th);
            });
            thead.appendChild(headRow);
            table.appendChild(thead);

            var tbody = document.createElement("tbody");
            items.forEach(function (row) {
                var tr = document.createElement("tr");
                cols.forEach(function (col) {
                    var td = document.createElement("td");
                    var val = row[col];
                    if (val === null || val === undefined) {
                        td.textContent = "—";
                    } else if (col === "occurredAt" && typeof val === "string") {
                        var d = new Date(val);
                        td.className = "text-muted";
                        td.textContent = isNaN(d.getTime()) ? val : d.toLocaleString("fr-FR");
                    } else if (col === "action" || col === "actorRole") {
                        var b = document.createElement("span");
                        var str = String(val);
                        b.className = str.indexOf("BLOCKED") !== -1 || str.indexOf("DENIED") !== -1
                                ? "badge badge-debit"
                                : "badge badge-neutral";
                        b.textContent = str;
                        td.appendChild(b);
                    } else if (typeof val === "object") {
                        td.textContent = JSON.stringify(val);
                    } else {
                        td.textContent = String(val);
                    }
                    tr.appendChild(td);
                });
                tbody.appendChild(tr);
            });
            table.appendChild(tbody);
            wrap.appendChild(table);
            card.appendChild(wrap);
        }

        notice.replaceWith(card);
    }

    document.addEventListener("DOMContentLoaded", function () {
        initTheme();
        initPrivacy();
        initPasswordToggle();
        initPasswordHelper();
        initApiJsonRenderer();
        initModals();
        initTableFilters();
        initTransferStepper();
        initLoadingButtons();
    });
})();
