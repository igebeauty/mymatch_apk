# My Match

![My Match — Zodiac Partner Compatibility](./img/og-image.jpg)

**My Match** is a modern, dating-inspired zodiac partner compatibility web application. Built as a fast, zero-dependency static web app, it pairs contemporary dating-app UI/UX with curated astrological match insights across all 12 sun signs—featuring the 13th zodiac sign (Ophiuchus) as its signature emblem.

---

## Features

- **Focused Vertical Sign Selector**: Smooth interactive wheel with up/down arrows, drag/touch inertia, mouse-wheel scrolling, and keyboard navigation (`ArrowUp`, `ArrowDown`, `Enter`).
- **Top 3 Partner Matches**: Discover each sign's three strongest romantic pairings with compatibility percentages, visual progress rings, chemistry bars, and concise match summaries.
- **In-Depth Couple Profiles**: Explore full compatibility breakdowns, **Harmony Notes**, partner love archetypes, **5 Positive Traits**, **5 Shadow Traits**, and each partner's own top 3 matches.
- **All-12 Sign Explorer**: Check compatibility between any two zodiac signs on demand.
- **Birthday Sign Finder**: Don't know your sign? Enter your birth month and day in the *"What's Your Sign?"* modal to locate your sun sign immediately.
- **System, Light & Dark Themes**: Defaults to your system preference (or clean Light Mode) with an instant **System / Light / Dark** switcher inside Settings.
- **Responsive Mobile-First Design**: Optimized for one-handed mobile browsing as well as multi-column desktop screens.

---

## Multilingual Support (16 Languages + RTL)

Every UI label, zodiac name, archetype, compatibility reading, harmony note, and trait list is fully translated into **16 languages**, with automatic browser-language detection and full **Right-to-Left (RTL)** layout support for Arabic:

| Code | Language | Code | Language |
| :--- | :--- | :--- | :--- |
| `en` | English | `ja` | 日本語 |
| `zh` | 中文 (简体) | `de` | Deutsch |
| `hi` | हिन्दी | `ko` | 한국어 |
| `es` | Español | `it` | Italiano |
| `fr` | Français | `tr` | Türkçe |
| `ar` | العربية (RTL) | `pl` | Polski |
| `pt` | Português | `nl` | Nederlands |
| `ru` | Русский | `bg` | Български |

---

## Privacy-First by Design

My Match is built with strict user privacy in mind:

- **100% Client-Side Execution**: All sign matching, birthday lookups, and translations run locally in your browser.
- **No Accounts or Personal Data Collection**: No registration, no email collection, and no birthdates are ever transmitted to or stored on a server.
- **No Tracking Cookies or Analytics**: Zero third-party analytics trackers or behavioral profiling scripts.
- **Local Preferences Only**: Only your selected language (`sunsigns_lang`) and theme preference (`sunsigns_theme`) are stored locally in `localStorage`.
- **Sandboxed Ad Slot**: The optional bottom banner slot (`js/ads.js`) loads from `https://ads.ige.beauty/pp/ads.html` with DOM sanitization and sandboxed iframe isolation, and hides itself automatically if unavailable.

---

## Project Structure

```text
.
├── index.html               # Entry point with SEO, OpenGraph, Twitter Card & JSON-LD metadata
├── robots.txt               # Search crawler directives
├── sitemap.xml              # Static sitemap for main app and all 12 sign views
├── css/
│   └── style.css            # Light & Dark theme tokens and responsive dating-app styles
├── img/
│   ├── ophiuchus.png        # 13th zodiac sign emblem (default logo & favicon)
│   ├── og-image.jpg         # OpenGraph / social sharing banner
│   └── *.png                # Original icons for all 12 zodiac signs & footer links
├── js/
│   ├── app.js               # Routing, theme manager, shell & state management
│   ├── carousel.js          # Vertical 3D zodiac selector wheel
│   ├── views.js             # Partner match discovery & detailed profile views
│   ├── modals.js            # Settings (Theme + Language) & Birthday Finder modal
│   ├── ads.js               # Responsive, sanitized external ad banner loader
│   └── nightsky.js          # Lightweight compatibility hook
├── signs/
│   └── zodiac-data.js       # Sign definitions, dates, elements, qualities & pairings
├── translate/
│   ├── ui.js                # UI translations & localized date formatting (16 languages)
│   ├── signs-en.js          # English sign & match copy
│   ├── signs-nl.js          # Dutch sign & match copy
│   ├── signs-eu-west.js     # Western European sign & match copy (FR, ES, DE, IT, PT)
│   ├── signs-eu-east.js     # Eastern European sign & match copy (RU, BG, PL, TR)
│   └── signs-world.js       # Global sign & match copy (ZH, HI, AR, JA, KO)
└── vite.config.ts           # Dev server & static production build bundler
```

---

## Local Development & Build

My Match runs as a static Vite application with zero runtime backend dependencies:

```bash
# Install dev/build tools
npm install

# Start local development server on port 3000
npm run dev

# Build static production output into ./dist
npm run build
```

You can also serve the repository root (or `./dist` after building) directly on any static host such as GitHub Pages, Cloudflare Pages, Netlify, or Vercel.

---

## SEO & Social Sharing

- Complete `<title>`, `<meta name="description">`, `<meta name="keywords">`, `robots.txt`, and `sitemap.xml`
- OpenGraph (`og:title`, `og:description`, `og:image`, `og:url`) and Twitter/X (`summary_large_image`) metadata featuring `img/og-image.jpg`
- Schema.org `WebApplication` JSON-LD structured data listing all 16 supported languages
- Multi-link favicon & Apple Touch Icon using the 13th zodiac sign (`img/ophiuchus.png`)

---

## Links

- Website: [ige.beauty](https://ige.beauty)
- X: [@beauty_ige](https://x.com/beauty_ige)
- Bluesky: [@ige.bsky.social](https://bsky.app/profile/ige.bsky.social)
