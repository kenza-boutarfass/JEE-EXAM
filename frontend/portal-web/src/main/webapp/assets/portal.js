/* ==========================================================================
   BankCore Private Banking — Interactions UI (100% CSP 'self', Vanilla JS)
   ========================================================================== */
(function () {
    "use strict";

    var THEME_KEY = "bankcore_theme";
    var PRIVACY_KEY = "bankcore_hide_amounts";

    function applyTheme(theme) {
        document.documentElement.setAttribute("data-theme", theme);
        var btn = document.getElementById("bc-theme-toggle");
        if (btn) {
            btn.setAttribute("aria-pressed", theme === "dark" ? "true" : "false");
        }
    }

    function initTheme() {
        var saved = localStorage.getItem(THEME_KEY);
        if (!saved && window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches) {
            saved = "dark";
        }
        applyTheme(saved === "dark" ? "dark" : "light");

        var btn = document.getElementById("bc-theme-toggle");
        if (btn) {
            btn.addEventListener("click", function () {
                var next = document.documentElement.getAttribute("data-theme") === "dark" ? "light" : "dark";
                localStorage.setItem(THEME_KEY, next);
                applyTheme(next);
            });
        }
    }

    function applyPrivacy(hidden) {
        document.body.classList.toggle("amounts-hidden", hidden);
        var btn = document.getElementById("bc-privacy-toggle");
        if (btn) {
            btn.setAttribute("aria-pressed", hidden ? "true" : "false");
        }
    }

    function initPrivacy() {
        var hidden = localStorage.getItem(PRIVACY_KEY) === "1";
        applyPrivacy(hidden);

        var btn = document.getElementById("bc-privacy-toggle");
        if (btn) {
            btn.addEventListener("click", function () {
                var next = !document.body.classList.contains("amounts-hidden");
                localStorage.setItem(PRIVACY_KEY, next ? "1" : "0");
                applyPrivacy(next);
            });
        }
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
                var matchesType = activeType === "ALL" || type === activeType;
                var matchesQuery = !q || text.indexOf(q) !== -1;
                var show = matchesType && matchesQuery;
                row.classList.toggle("is-hidden", !show);
                if (show) {
                    visible++;
                }
            });
            if (emptyState) {
                emptyState.classList.toggle("is-hidden", visible > 0);
            }
        }

        if (searchInput) {
            searchInput.addEventListener("input", refresh);
        }
        filterButtons.forEach(function (btn) {
            btn.addEventListener("click", function () {
                activeType = btn.getAttribute("data-tx-filter") || "ALL";
                filterButtons.forEach(function (b) {
                    b.classList.toggle("is-active", b === btn);
                });
                refresh();
            });
        });
    }

    function initTransferStepper() {
        var form = document.getElementById("bc-transfer-form");
        if (!form) {
            return;
        }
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
                if (!form.reportValidity()) {
                    return;
                }
                var beneficiary = form.querySelector("[name='beneficiary']").value;
                var amount = form.querySelector("[name='amount']").value;
                var sumBen = document.getElementById("bc-summary-beneficiary");
                var sumAmt = document.getElementById("bc-summary-amount");
                var modBen = document.getElementById("bc-modal-beneficiary");
                var modAmt = document.getElementById("bc-modal-amount");
                if (sumBen) sumBen.textContent = beneficiary;
                if (sumAmt) sumAmt.textContent = amount + " MAD";
                if (modBen) modBen.textContent = beneficiary;
                if (modAmt) modAmt.textContent = amount + " MAD";
                showStep(2);
            });
        }

        if (backBtn) {
            backBtn.addEventListener("click", function () {
                showStep(1);
            });
        }

        if (openModalBtn && modal) {
            openModalBtn.addEventListener("click", function () {
                modal.classList.remove("is-hidden");
                if (confirmSubmitBtn) confirmSubmitBtn.focus();
            });
        }

        if (cancelModalBtn && modal) {
            cancelModalBtn.addEventListener("click", function () {
                modal.classList.add("is-hidden");
            });
        }

        if (confirmSubmitBtn) {
            confirmSubmitBtn.addEventListener("click", function () {
                confirmSubmitBtn.classList.add("is-loading");
                form.submit();
            });
        }

        document.addEventListener("keydown", function (e) {
            if (e.key === "Escape" && modal && !modal.classList.contains("is-hidden")) {
                modal.classList.add("is-hidden");
            }
        });
    }

    function initLoadingButtons() {
        document.querySelectorAll("form[data-loading-form]").forEach(function (form) {
            form.addEventListener("submit", function () {
                var btn = form.querySelector("button[type='submit']");
                if (btn) {
                    btn.classList.add("is-loading");
                }
            });
        });
    }

    document.addEventListener("DOMContentLoaded", function () {
        initTheme();
        initPrivacy();
        initTableFilters();
        initTransferStepper();
        initLoadingButtons();
    });
})();
