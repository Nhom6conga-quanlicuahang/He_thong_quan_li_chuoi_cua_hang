/* ==========================================================================
   FOODCHAIN SHARED JS — MAZER INTERACTIONS (SIDEBAR, THEME, TOASTS)
   ========================================================================== */
(function () {
    const THEME_KEY = "foodchain-theme";

    function getSavedTheme() {
        try {
            const saved = localStorage.getItem(THEME_KEY);
            if (saved === "dark" || saved === "light") return saved;
        } catch (e) {
            // Ignore storage access errors
        }
        return window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches
            ? "dark"
            : "light";
    }

    function applyTheme(theme) {
        const normalized = theme === "dark" ? "dark" : "light";
        document.documentElement.setAttribute("data-bs-theme", normalized);

        const sidebarToggle = document.getElementById("toggle-dark");
        if (sidebarToggle) {
            sidebarToggle.checked = normalized === "dark";
        }

        document.querySelectorAll("[data-theme-icon]").forEach((icon) => {
            icon.className = normalized === "dark"
                ? "bi bi-sun-fill"
                : "bi bi-moon-stars-fill";
        });

        try {
            localStorage.setItem(THEME_KEY, normalized);
        } catch (e) {
            // Ignore storage access errors
        }

        document.dispatchEvent(new CustomEvent("foodchain:themechange", { detail: { theme: normalized } }));
    }

    // Áp dụng theme sớm nhất có thể để tránh nháy màu
    applyTheme(getSavedTheme());

    function initSidebar() {
        const shell = document.querySelector(".fc-shell") || document.querySelector(".app-container");
        const sidebar = document.querySelector(".fc-sidebar") || document.querySelector(".sidebar-wrapper") || document.querySelector("aside.sidebar");
        let backdrop = document.getElementById("sidebarBackdrop");
        if (!backdrop && sidebar) {
            backdrop = document.createElement("div");
            backdrop.id = "sidebarBackdrop";
            backdrop.className = "sidebar-backdrop";
            sidebar.insertAdjacentElement("afterend", backdrop);
        }
        const openButtons = document.querySelectorAll(".fc-menu-toggle, .burger-btn");
        const closeButtons = document.querySelectorAll(".sidebar-toggler-close");

        function setOpen(open) {
            if (shell) shell.classList.toggle("fc-menu-open", open);
            if (sidebar) sidebar.classList.toggle("active", open);
            if (backdrop) backdrop.classList.toggle("show", open);
            openButtons.forEach((btn) => btn.setAttribute("aria-expanded", String(open)));
        }

        openButtons.forEach((btn) => {
            btn.addEventListener("click", () => {
                const isOpen = (shell && shell.classList.contains("fc-menu-open")) ||
                    (sidebar && sidebar.classList.contains("active"));
                setOpen(!isOpen);
            });
        });

        closeButtons.forEach((btn) => btn.addEventListener("click", () => setOpen(false)));
        if (backdrop) backdrop.addEventListener("click", () => setOpen(false));

        document.addEventListener("keydown", (event) => {
            if (event.key === "Escape") setOpen(false);
        });

        window.addEventListener("resize", () => {
            if (window.innerWidth >= 1200) setOpen(false);
        });
    }

    function initSubmenusAndActiveLink() {
        const currentPath = window.location.pathname;

        document.querySelectorAll(".sidebar-item.has-sub > .sidebar-link").forEach((link) => {
            link.addEventListener("click", (event) => {
                event.preventDefault();
                const parent = link.closest(".sidebar-item");
                if (parent) parent.classList.toggle("open");
            });
        });

        // Tự động đánh dấu active theo URL hiện tại nếu template chưa gán class active
        let bestMatch = null;
        document.querySelectorAll(".fc-sidebar a[href]").forEach((anchor) => {
            const href = anchor.getAttribute("href");
            if (!href || href === "#" || href.startsWith("javascript:")) return;
            const cleanHref = href.split("?")[0];
            if (currentPath === cleanHref || (cleanHref !== "/" && currentPath.startsWith(cleanHref + "/"))) {
                if (!bestMatch || cleanHref.length > bestMatch.cleanHref.length) {
                    bestMatch = { anchor, cleanHref };
                }
            }
        });

        if (bestMatch) {
            const a = bestMatch.anchor;
            const submenuItem = a.closest(".submenu-item");
            const sidebarItem = a.closest(".sidebar-item");
            if (submenuItem) {
                submenuItem.classList.add("active");
                const parentSub = submenuItem.closest(".sidebar-item.has-sub");
                if (parentSub) parentSub.classList.add("open", "active");
            } else if (sidebarItem) {
                sidebarItem.classList.add("active");
            } else {
                a.classList.add("active");
            }
        }
    }

    function initThemeControls() {
        applyTheme(getSavedTheme());

        const sidebarToggle = document.getElementById("toggle-dark");
        if (sidebarToggle) {
            sidebarToggle.addEventListener("change", () => {
                applyTheme(sidebarToggle.checked ? "dark" : "light");
            });
        }

        document.querySelectorAll("[data-theme-toggle]").forEach((btn) => {
            btn.addEventListener("click", () => {
                const current = document.documentElement.getAttribute("data-bs-theme");
                applyTheme(current === "dark" ? "light" : "dark");
            });
        });
    }

    function showToast(message, type) {
        let stack = document.getElementById("fcToastStack");
        if (!stack) {
            stack = document.createElement("div");
            stack.id = "fcToastStack";
            stack.className = "fc-toast-stack";
            document.body.appendChild(stack);
        }

        const colorMap = {
            success: "var(--fc-green)",
            danger: "var(--fc-red)",
            warning: "var(--fc-orange)",
            info: "var(--fc-blue)"
        };

        const toast = document.createElement("div");
        toast.className = "fc-toast";
        toast.style.borderLeftColor = colorMap[type] || "var(--fc-primary)";
        toast.textContent = message;
        stack.appendChild(toast);

        setTimeout(() => {
            toast.style.opacity = "0";
            toast.style.transition = "opacity 0.25s ease";
            setTimeout(() => toast.remove(), 250);
        }, 3200);
    }

    window.FoodChainUI = {
        setTheme: applyTheme,
        getTheme: () => document.documentElement.getAttribute("data-bs-theme") || "light",
        showToast
    };
    window.showToast = showToast;

    function initNumericGuards() {
        document.querySelectorAll('input[type="number"]').forEach((input) => {
            const minAttr = input.getAttribute("min");
              if (minAttr === null || minAttr === "") input.setAttribute("min", "0");
            const minVal = minAttr !== null && minAttr !== "" ? parseFloat(minAttr) : 0;
            if (!Number.isNaN(minVal) && minVal >= 0) {
                input.addEventListener("keydown", (event) => {
                    if (event.key === "-" || event.key === "e" || event.key === "E") {
                        event.preventDefault();
                    }
                });
                input.addEventListener("input", () => {
                    if (input.value === "") return;
                    const val = parseFloat(input.value);
                    if (Number.isNaN(val) || val < minVal) {
                        input.value = String(minVal);
                    }
                });
            }
        });
    }

    function bootstrapUI() {
        initThemeControls();
        initSidebar();
        initSubmenusAndActiveLink();
        initNumericGuards();
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", bootstrapUI);
    } else {
        bootstrapUI();
    }
})();
