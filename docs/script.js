document.addEventListener("DOMContentLoaded", () => {
  // 1. AMOLED / Light Theme Toggle
  const htmlEl = document.documentElement;
  const themeToggle = document.getElementById("themeToggle");
  const themeIcon = document.getElementById("themeIcon");
  const savedTheme = localStorage.getItem("mediadown_theme") || "amoled";

  const applyTheme = (theme) => {
    htmlEl.setAttribute("data-theme", theme);
    if (themeIcon) themeIcon.textContent = theme === "light" ? "☾" : "☀";
    try {
      localStorage.setItem("mediadown_theme", theme);
    } catch (_) {}
  };
  applyTheme(savedTheme);

  if (themeToggle) {
    themeToggle.addEventListener("click", () => {
      const current = htmlEl.getAttribute("data-theme") || "amoled";
      applyTheme(current === "amoled" ? "light" : "amoled");
    });
  }

  // 2. Mobile Menu Toggle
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

  // 3. Interactive Device Showcase Switcher & Lightbox Zoom
  const screens = [
    { key: "home", label: "Home — One-handed dock & Smart Link Preview" },
    { key: "downloads", label: "Downloads — Queue, speed & ETA" },
    { key: "library", label: "Library — Grid/List & Inbuilt Cinema Player" },
    { key: "settings", label: "Settings — Grouped preferences & Update Checker" }
  ];
  let currentShotIdx = 0;

  const deviceTabs = document.querySelectorAll(".device-tab");
  const phoneImg = document.getElementById("phoneScreenImg");
  const deviceCaption = document.getElementById("deviceCaption");

  deviceTabs.forEach((btn, idx) => {
    btn.addEventListener("click", () => {
      currentShotIdx = idx;
      const screen = btn.getAttribute("data-screen");
      const caption = btn.getAttribute("data-caption");
      deviceTabs.forEach((b) => {
        const active = b === btn;
        b.classList.toggle("is-active", active);
        b.setAttribute("aria-selected", String(active));
      });
      if (phoneImg && screen) {
        phoneImg.classList.add("is-switching");
        setTimeout(() => {
          phoneImg.src = `assets/screenshots/${screen}.png`;
          phoneImg.alt = `MediaDown ${screen} screen`;
          phoneImg.classList.remove("is-switching");
        }, 140);
      }
      if (deviceCaption && caption) {
        deviceCaption.textContent = caption;
      }
    });
  });

  // 4. Interactive Feature Tabs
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

  // 5. FAQ Accordion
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

  // 6. Sticky Mobile Download Bar
  const heroCta = document.getElementById("heroCta");
  const mobileSticky = document.getElementById("mobileStickyDl");
  if (heroCta && mobileSticky && "IntersectionObserver" in window) {
    const obs = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) mobileSticky.setAttribute("hidden", "");
          else mobileSticky.removeAttribute("hidden");
        });
      },
      { threshold: 0 }
    );
    obs.observe(heroCta);
  }

  // 7. Back to Top
  const backTop = document.querySelector(".back-top");
  if (backTop) {
    backTop.addEventListener("click", (e) => {
      e.preventDefault();
      window.scrollTo({ top: 0, behavior: "smooth" });
      document.documentElement.scrollTop = 0;
      document.body.scrollTop = 0;
    });
  }

  // 8. 1-Tap Copy Direct APK Link (with fallback for non-HTTPS / older browsers)
  const copyApkBtn = document.getElementById("copyApkBtn");
  const APK_URL = "https://github.com/itsprofessorX/MediaDown/releases/latest/download/MediaDown.apk";
  if (copyApkBtn) {
    copyApkBtn.addEventListener("click", () => {
      const showCopied = () => {
        copyApkBtn.textContent = "Copied!";
        setTimeout(() => { copyApkBtn.textContent = "Copy APK Link"; }, 2000);
      };
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(APK_URL).then(showCopied).catch(() => {
          fallbackCopy(APK_URL);
          showCopied();
        });
      } else {
        fallbackCopy(APK_URL);
        showCopied();
      }
    });
  }

  function fallbackCopy(text) {
    const ta = document.createElement("textarea");
    ta.value = text;
    ta.style.position = "fixed";
    ta.style.opacity = "0";
    document.body.appendChild(ta);
    ta.select();
    try { document.execCommand("copy"); } catch (_) {}
    document.body.removeChild(ta);
  }



  // 10. Screenshot Lightbox Modal
  const lightboxModal = document.getElementById("lightboxModal");
  const openLightboxBtn = document.getElementById("openLightboxBtn");
  const closeLightboxBtn = document.getElementById("closeLightboxBtn");
  const lightboxImg = document.getElementById("lightboxImg");
  const lightboxCaption = document.getElementById("lightboxCaption");
  const prevShotBtn = document.getElementById("prevShotBtn");
  const nextShotBtn = document.getElementById("nextShotBtn");

  const renderLightbox = () => {
    const s = screens[currentShotIdx];
    if (lightboxImg) lightboxImg.src = `assets/screenshots/${s.key}.png`;
    if (lightboxCaption) lightboxCaption.textContent = s.label;
  };

  if (lightboxModal && openLightboxBtn && closeLightboxBtn) {
    openLightboxBtn.addEventListener("click", () => {
      renderLightbox();
      lightboxModal.removeAttribute("hidden");
    });
    closeLightboxBtn.addEventListener("click", () => lightboxModal.setAttribute("hidden", ""));
    lightboxModal.addEventListener("click", (e) => {
      if (e.target === lightboxModal) lightboxModal.setAttribute("hidden", "");
    });
    if (prevShotBtn) {
      prevShotBtn.addEventListener("click", () => {
        currentShotIdx = (currentShotIdx - 1 + screens.length) % screens.length;
        renderLightbox();
      });
    }
    if (nextShotBtn) {
      nextShotBtn.addEventListener("click", () => {
        currentShotIdx = (currentShotIdx + 1) % screens.length;
        renderLightbox();
      });
    }
  }

  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") {
      if (lightboxModal) lightboxModal.setAttribute("hidden", "");
    }
  });

  // 11. Interactive Link Support Checker
  const checkerForm = document.getElementById("linkCheckerForm");
  const checkerInput = document.getElementById("linkCheckerInput");
  const checkerResult = document.getElementById("linkCheckerResult");
  const checkUrl = (raw) => {
    const u = (raw || "").trim().toLowerCase();
    let platform = null;
    let info = "";
    if (u.includes("instagram.com") || u.includes("instagr.am")) {
      platform = "Instagram";
      info = u.includes("/stories/")
        ? "Stories & Highlights supported (requires optional in-app Instagram login)."
        : "Public Posts, Reels, Carousels & HD Profile Photos supported without login (MP4, JPG, MP3 audio).";
    } else if (u.includes("youtube.com") || u.includes("youtu.be")) {
      platform = "YouTube";
      info = "Videos & Shorts supported in 144p–4K (MP4, WebM) plus MP3 / M4A audio extraction.";
    } else if (u.includes("tiktok.com")) {
      platform = "TikTok";
      info = "Public TikTok videos & audio supported (MP4, MP3).";
    } else if (u.includes("twitter.com") || u.includes("x.com")) {
      platform = "X (Twitter)";
      info = "Public videos & photos supported (MP4, JPG).";
    } else if (u.includes("facebook.com") || u.includes("fb.watch")) {
      platform = "Facebook";
      info = "Public Facebook videos & reels supported.";
    } else if (u.includes("reddit.com")) {
      platform = "Reddit";
      info = "Reddit videos & images supported.";
    } else if (u.includes("pinterest.") || u.includes("pin.it")) {
      platform = "Pinterest";
      info = "Original-resolution pins & videos supported.";
    }
    if (!checkerResult) return;
    checkerResult.removeAttribute("hidden");
    checkerResult.innerHTML = platform
      ? `<strong>Supported: ${platform}</strong> — ${info}`
      : "<strong>General Web Link</strong> — MediaDown will inspect OpenGraph / yt-dlp extractors when you paste this link in the app.";
  };

  if (checkerForm && checkerInput) {
    checkerForm.addEventListener("submit", (e) => {
      e.preventDefault();
      checkUrl(checkerInput.value);
    });
    document.querySelectorAll(".sample-pill").forEach((pill) => {
      pill.addEventListener("click", () => {
        const sample = pill.getAttribute("data-sample") || "";
        checkerInput.value = sample;
        checkUrl(sample);
      });
    });
  }

  // 12. Live GitHub Releases Metadata + Release Notes
  const formatBytes = (bytes) => {
    if (!bytes || bytes <= 0) return "See Release";
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  };

  const escapeHtml = (str) =>
    String(str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");

  const formatInlineMd = (line) =>
    escapeHtml(line)
      .replace(/`([^`]+)`/g, "<code>$1</code>")
      .replace(/\*\*([^*]+)\*\*/g, "<strong>$1</strong>")
      .replace(/\[([^\]]+)\]\((https?:\/\/[^)]+)\)/g, '<a href="$2" target="_blank" rel="noopener noreferrer">$1</a>');

  const renderMarkdownNotes = (raw) => {
    const lines = String(raw || "").replace(/\r\n/g, "\n").split("\n");
    const out = [];
    let inList = false;
    const closeList = () => {
      if (inList) {
        out.push("</ul>");
        inList = false;
      }
    };
    lines.forEach((rawLine) => {
      const line = rawLine.trim();
      if (!line || line === "---") {
        closeList();
        return;
      }
      const hMatch = line.match(/^#{1,4}\s+(.+)$/);
      if (hMatch) {
        closeList();
        out.push(`<h4>${formatInlineMd(hMatch[1])}</h4>`);
        return;
      }
      const liMatch = line.match(/^[-*]\s+(.+)$/);
      if (liMatch) {
        if (!inList) {
          out.push("<ul>");
          inList = true;
        }
        out.push(`<li>${formatInlineMd(liMatch[1])}</li>`);
        return;
      }
      closeList();
      out.push(`<p>${formatInlineMd(line)}</p>`);
    });
    closeList();
    return out.join("");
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
            day: "numeric"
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
      const releaseNotesText = document.getElementById("releaseNotesText");
      const stickyVersion = document.getElementById("stickyVersionText");

      if (heroBadge) heroBadge.textContent = `${tag} · Android 10+`;
      if (apkSizeText) apkSizeText.textContent = sizeLabel;
      if (releaseTitle) releaseTitle.textContent = title;
      if (releaseTag) releaseTag.textContent = tag;
      if (releaseDate) releaseDate.textContent = published;
      if (releaseSize) releaseSize.textContent = sizeLabel;
      if (stickyVersion) stickyVersion.textContent = `${tag} · Free APK`;
      if (releaseNotesText && data.body && data.body.trim().length > 0) {
        releaseNotesText.innerHTML = renderMarkdownNotes(data.body.trim());
      }
    })
    .catch(() => {});

  // 13. Live Version History (Last 5 Releases)
  const historyWrap = document.getElementById("releaseHistoryWrap");
  const historyList = document.getElementById("releaseHistoryList");
  if (historyWrap && historyList) {
    fetch("https://api.github.com/repos/itsprofessorX/MediaDown/releases?per_page=5")
      .then((res) => (res.ok ? res.json() : null))
      .then((list) => {
        if (!Array.isArray(list) || list.length === 0) return;
        historyList.innerHTML = "";
        list.forEach((rel) => {
          const tag = rel.tag_name || rel.name || "Release";
          const date = rel.published_at
            ? new Date(rel.published_at).toLocaleDateString(undefined, { year: "numeric", month: "short", day: "numeric" })
            : "";
          const apk = Array.isArray(rel.assets) ? rel.assets.find((a) => a.name && a.name.toLowerCase().endsWith(".apk")) : null;
          const dlUrl = apk ? apk.browser_download_url : rel.html_url;
          const size = apk ? formatBytes(apk.size) : "";
          const row = document.createElement("div");
          row.className = "release-row";
          const notesHtml = rel.body && rel.body.trim()
            ? `<details class="release-row-details"><summary>View changelog</summary><div class="release-notes-body">${renderMarkdownNotes(rel.body.trim())}</div></details>`
            : "";
          row.innerHTML = `
            <div>
              <strong>${escapeHtml(tag)}</strong>
              <div class="release-row-meta">${escapeHtml([date, size].filter(Boolean).join(" · "))}</div>
            </div>
            <a href="${dlUrl}" target="_blank" rel="noopener noreferrer" class="release-row-dl">${apk ? "Download APK ↓" : "View Release ↗"}</a>
            ${notesHtml}
          `;
          historyList.appendChild(row);
        });
        historyWrap.removeAttribute("hidden");
      })
      .catch(() => {});
  }

  // 14. Scroll Progress Bar
  const scrollProgress = document.getElementById("scrollProgress");
  if (scrollProgress) {
    let ticking = false;
    const updateProgress = () => {
      const doc = document.documentElement;
      const maxScroll = doc.scrollHeight - doc.clientHeight;
      const pct = maxScroll > 0 ? Math.min(100, (window.scrollY / maxScroll) * 100) : 0;
      scrollProgress.style.width = `${pct.toFixed(2)}%`;
      ticking = false;
    };
    window.addEventListener("scroll", () => {
      if (!ticking) {
        window.requestAnimationFrame(updateProgress);
        ticking = true;
      }
    }, { passive: true });
    updateProgress();
  }

  // 15. Scroll-Triggered Reveal Animations
  const revealSelectors = [
    ".section-head",
    ".showcase-info",
    ".phone-wrap",
    ".checker-card",
    ".tabs-shell",
    ".platform-card",
    ".step-card",
    ".faq-item",
    ".version-card",
    ".footer-grid > div"
  ];
  const revealEls = Array.from(document.querySelectorAll(revealSelectors.join(",")));
  revealEls.forEach((el) => el.classList.add("reveal"));

  // Stagger sibling grid items
  document.querySelectorAll(".platforms-grid, .steps-grid, .faq-list, .footer-grid").forEach((grid) => {
    Array.from(grid.children).forEach((child, idx) => {
      if (child.classList.contains("reveal")) {
        child.style.transitionDelay = `${Math.min(idx * 70, 350)}ms`;
      }
    });
  });

  if ("IntersectionObserver" in window) {
    const revealObs = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("is-visible");
            revealObs.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.12, rootMargin: "0px 0px -36px 0px" }
    );
    revealEls.forEach((el) => revealObs.observe(el));
  } else {
    revealEls.forEach((el) => el.classList.add("is-visible"));
  }
});