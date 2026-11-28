document.addEventListener("DOMContentLoaded", () => {
  // 1. Mobile Menu Toggle
  const menuToggle = document.getElementById("menuToggle");
  const mobileMenu = document.getElementById("mobileMenu");
  if (menuToggle && mobileMenu) {
    menuToggle.addEventListener("click", () => {
      const isOpen = !mobileMenu.hasAttribute("hidden");
      if (isOpen) {
        mobileMenu.setAttribute("hidden", "");
        menuToggle.setAttribute("aria-expanded", "false");
      } else {
        mobileMenu.removeAttribute("hidden");
        menuToggle.setAttribute("aria-expanded", "true");
      }
    });

    mobileMenu.querySelectorAll("a").forEach((link) => {
      link.addEventListener("click", () => {
        mobileMenu.setAttribute("hidden", "");
        menuToggle.setAttribute("aria-expanded", "false");
      });
    });
  }

  // 2. Interactive Platform Feature Tabs (Morphe-style)
  const tabBtns = document.querySelectorAll(".tab-btn");
  const tabPanels = document.querySelectorAll(".tab-panel");
  tabBtns.forEach((btn) => {
    btn.addEventListener("click", () => {
      const target = btn.getAttribute("data-tab");
      tabBtns.forEach((b) => {
        const active = b === btn;
        b.classList.toggle("is-active", active);
        b.setAttribute("aria-selected", String(active));
      });
      tabPanels.forEach((panel) => {
        const match = panel.id === `panel-${target}`;
        panel.classList.toggle("is-active", match);
        if (match) panel.removeAttribute("hidden");
        else panel.setAttribute("hidden", "");
      });
    });
  });

  // 3. Scroll Reveal Animations
  const revealEls = document.querySelectorAll(".reveal");
  if ("IntersectionObserver" in window) {
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("is-visible");
            observer.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.1 }
    );
    revealEls.forEach((el) => observer.observe(el));
  } else {
    revealEls.forEach((el) => el.classList.add("is-visible"));
  }

  // 4. FAQ Accordion
  document.querySelectorAll(".faq-trigger").forEach((btn) => {
    btn.addEventListener("click", () => {
      const expanded = btn.getAttribute("aria-expanded") === "true";
      const panel = btn.nextElementSibling;
      btn.setAttribute("aria-expanded", String(!expanded));
      if (panel) {
        if (expanded) panel.setAttribute("hidden", "");
        else panel.removeAttribute("hidden");
      }
    });
  });

  // 5. Screenshot Fallback Handler (never invent fake screenshots)
  document.querySelectorAll(".screenshot-slot .shot-frame img").forEach((img) => {
    const frame = img.closest(".shot-frame");
    const markMissing = () => frame && frame.classList.add("is-missing");
    img.addEventListener("error", markMissing);
    if (img.complete && img.naturalWidth === 0) markMissing();
  });

  // 6. Live GitHub Releases Metadata
  const formatBytes = (bytes) => {
    if (!bytes || bytes <= 0) return "See Release";
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  };

  fetch("https://api.github.com/repos/itsprofessorX/MediaDown/releases/latest")
    .then((res) => (res.ok ? res.json() : null))
    .then((data) => {
      if (!data) return;
      const tag = data.tag_name || "v2.0";
      const title = data.name || `MediaDown ${tag}`;
      const published = data.published_at
        ? new Date(data.published_at).toLocaleDateString(undefined, {
            year: "numeric",
            month: "short",
            day: "numeric",
          })
        : "Latest";
      const apkAsset = Array.isArray(data.assets)
        ? data.assets.find((a) => a.name && a.name.toLowerCase().endsWith(".apk"))
        : null;
      const sizeLabel = apkAsset ? formatBytes(apkAsset.size) : "See Release";

      const heroBadge = document.getElementById("heroVersionBadge");
      const apkSizeText = document.getElementById("apkSizeText");
      const releaseTitle = document.getElementById("releaseTitle");
      const releaseTag = document.getElementById("releaseTag");
      const releaseDate = document.getElementById("releaseDate");
      const releaseSize = document.getElementById("releaseSize");

      if (heroBadge) heroBadge.textContent = `${tag} · Android 10+`;
      if (apkSizeText) apkSizeText.textContent = sizeLabel;
      if (releaseTitle) releaseTitle.textContent = title;
      if (releaseTag) releaseTag.textContent = tag;
      if (releaseDate) releaseDate.textContent = published;
      if (releaseSize) releaseSize.textContent = sizeLabel;
    })
    .catch(() => {});
});

const backTop = document.querySelector(".back-top");
  if (backTop) {
    backTop.addEventListener("click", (e) => {
      e.preventDefault();
      window.scrollTo({ top: 0, behavior: "smooth" });
      document.documentElement.scrollTop = 0;
      document.body.scrollTop = 0;
    });
  }