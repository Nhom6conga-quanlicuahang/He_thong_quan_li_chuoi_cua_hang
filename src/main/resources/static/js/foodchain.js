document.addEventListener("DOMContentLoaded", () => {
    const button = document.querySelector(".fc-menu-toggle");
    const shell = document.querySelector(".fc-shell");

    if (!button || !shell) return;

    button.addEventListener("click", () => {
        const isOpen = shell.classList.toggle("fc-menu-open");
        button.setAttribute("aria-expanded", String(isOpen));
    });
});
