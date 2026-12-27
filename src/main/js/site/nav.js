/**
 * The navigation of the site. The groups open without this script, it closes them and adds the menu of the small
 * screens.
 */

(function () {
  "use strict";

  const nav = document.querySelector("#site-nav");
  const toggle = document.querySelector("#toggle-nav");
  if (!nav || !toggle) {
    return;
  }
  const groups = nav.querySelectorAll("details");

  toggle.addEventListener("click", function () {
    showMenu(!document.body.classList.contains("show-nav"));
  });

  for (const group of groups) {
    group.addEventListener("toggle", function () {
      if (group.open && !document.body.classList.contains("show-nav")) {
        closeGroups(group);
      }
    });
  }

  document.addEventListener("click", function (event) {
    if (!nav.contains(event.target) && !toggle.contains(event.target)) {
      close();
    }
  });

  document.addEventListener("keydown", function (event) {
    if (event.key !== "Escape") {
      return;
    }
    const group = document.activeElement.closest("#site-nav details[open]");
    const wasMenu = document.body.classList.contains("show-nav");
    close();
    if (wasMenu) {
      toggle.focus();
    } else if (group) {
      group.querySelector("summary").focus();
    }
  });

  // The menu of a small screen shows all the entries
  function showMenu(show) {
    document.body.classList.toggle("show-nav", show);
    toggle.setAttribute("aria-expanded", String(show));
    for (const group of groups) {
      group.open = show;
    }
  }

  function close() {
    if (document.body.classList.contains("show-nav")) {
      showMenu(false);
    } else {
      closeGroups(null);
    }
  }

  function closeGroups(except) {
    for (const group of groups) {
      if (group !== except) {
        group.open = false;
      }
    }
  }
})();
