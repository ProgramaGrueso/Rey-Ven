// Preferencias de accesibilidad (texto grande / alto contraste), recordadas en el equipo.
(function () {
  const raiz = document.documentElement;
  const prefs = ["texto-grande", "alto-contraste"];
  prefs.forEach(p => { try { if (localStorage.getItem("rv-" + p) === "1") raiz.classList.add(p); } catch (e) {} });
  document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll("[data-pref]").forEach(btn => {
      const p = btn.dataset.pref;
      btn.setAttribute("aria-pressed", raiz.classList.contains(p));
      btn.addEventListener("click", () => {
        const on = raiz.classList.toggle(p);
        btn.setAttribute("aria-pressed", on);
        try { localStorage.setItem("rv-" + p, on ? "1" : "0"); } catch (e) {}
      });
    });
  });
})();
