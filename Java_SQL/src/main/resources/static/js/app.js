/* PostBoard — small progressive enhancements only.
   Nothing here is required for the app to work: forms and links are plain HTML. */
(() => {
    "use strict";

    /* --- theme: light / dark, remembered in localStorage --- */
    const themeButton = document.querySelector("[data-theme-toggle]");
    if (themeButton) {
        const syncLabel = () => {
            const dark = document.documentElement.dataset.theme === "dark";
            themeButton.setAttribute("aria-label", dark ? "Switch to light mode" : "Switch to dark mode");
        };
        syncLabel();
        themeButton.addEventListener("click", () => {
            const next = document.documentElement.dataset.theme === "dark" ? "light" : "dark";
            document.documentElement.dataset.theme = next;
            try {
                localStorage.setItem("theme", next);
            } catch (e) {
                /* private mode: the theme just will not stick */
            }
            syncLabel();
        });
    }

    /* --- likes: POST to /api/posts/{id}/like and update the counter --- */
    // Spring Security wants the CSRF token on writes; the page renders it in meta tags.
    const csrfToken = document.querySelector('meta[name="csrf"]');
    const csrfHeader = document.querySelector('meta[name="csrf-header"]');

    document.addEventListener("click", (event) => {
        const button = event.target.closest("[data-like]");
        if (!button) {
            return;
        }

        button.disabled = true;
        const headers = { Accept: "application/json" };
        if (csrfToken && csrfHeader && csrfToken.content) {
            headers[csrfHeader.content] = csrfToken.content;
        }

        fetch(`/api/posts/${button.dataset.like}/like`, {
            method: "POST",
            headers
        })
            .then((response) => {
                if (!response.ok) {
                    throw new Error(`HTTP ${response.status}`);
                }
                return response.json();
            })
            .then((data) => {
                const counter = button.querySelector(".like-count");
                if (counter) {
                    counter.textContent = data.likes;
                }
                button.classList.add("has-likes");
                button.classList.add("pop");
                window.setTimeout(() => button.classList.remove("pop"), 400);
            })
            .catch(() => showToast("Could not save that like. Reload the page and try again."))
            .finally(() => {
                button.disabled = false;
            });
    });

    /* --- dialog used for delete confirmation --- */
    document.addEventListener("click", (event) => {
        const opener = event.target.closest("[data-open-dialog]");
        if (opener) {
            const dialog = document.getElementById(opener.dataset.openDialog);
            if (dialog && typeof dialog.showModal === "function") {
                dialog.showModal();
            }
            return;
        }

        const closer = event.target.closest("[data-close-dialog]");
        if (closer) {
            const dialog = closer.closest("dialog");
            if (dialog) {
                dialog.close();
            }
        }
    });

    /* --- character counters on the form --- */
    document.querySelectorAll("[data-counter]").forEach((field) => {
        const output = document.querySelector(`[data-count-for="${field.dataset.counter}"]`);
        if (!output) {
            return;
        }
        const update = () => {
            output.textContent = String(field.value.length);
        };
        field.addEventListener("input", update);
        update();
    });

    /* --- Ctrl / Cmd + Enter saves the post form --- */
    const postForm = document.querySelector("form[data-post-form]");
    if (postForm) {
        postForm.addEventListener("keydown", (event) => {
            if ((event.metaKey || event.ctrlKey) && event.key === "Enter") {
                event.preventDefault();
                postForm.requestSubmit();
            }
        });
    }

    /* --- flash toast: slide away after a few seconds --- */
    const toast = document.querySelector(".toast");
    if (toast) {
        window.setTimeout(() => {
            toast.classList.add("is-leaving");
            window.setTimeout(() => toast.remove(), 320);
        }, 3200);
    }

    function showToast(message) {
        const existing = document.querySelector(".toast");
        if (existing) {
            existing.remove();
        }
        const toastElement = document.createElement("div");
        toastElement.className = "toast";
        toastElement.setAttribute("role", "status");
        toastElement.textContent = message;
        document.body.appendChild(toastElement);
        window.setTimeout(() => toastElement.remove(), 3200);
    }
})();
