/* ==========================================================================
   FOODCHAIN ADMIN JS BRIDGE — DÙNG CHUNG LOGIC MAZER VỚI APP.JS
   ========================================================================== */
(function () {
    if (window.FoodChainUI) return;

    const script = document.createElement("script");
    script.src = "/js/app.js";
    script.defer = true;
    document.head.appendChild(script);
})();
