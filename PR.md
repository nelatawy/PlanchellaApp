# PR: Architecture overhaul + frontend restyle (Paper & Forest)

**Branch:** `feat/planchella-archirecture-rework-restyling` → `dev`
**Base:** `ca50d8f` · **Commits:** 30 (`ca50d8f..HEAD`)
**Diff summary:** 347 files, +9,553 / −8,575 overall
· Backend (`Backend/src`): 124 files, +2,649 / −3,688 (net deletion)
· Frontend (`FrontEnd/planchella-app/src`): 215 files, +6,820 / −4,877

---

## Summary

This branch does three things, in order:

1. **Backend architecture refactor** — steroids-to-JPA persistence, MapStruct DTOs, per-feature/per-layer packages, API versioning, a leaner JWT filter, and the first real test suite.
2. **Frontend architecture refactor** — feature-based structure, pages-as-orchestrators, two app layouts, shared-component extraction, real route guards + a central auth interceptor.
3. **Full frontend restyle + UX polish** — a tokenized Paper & Forest design system replacing the purple era, and responsive account/feed layouts.

---

## 1. Backend refactor

| Step | Commit | What changed | Purpose |
|---|---|---|---|
| JPA repositories | `fbc0166` | Hand-rolled JDBC repositories replaced with Spring Data JPA repos | Simpler CRUD, less boilerplate, easier maintenance |
| MapStruct mappers | `92f9e47` | Manual mappers swapped for MapStruct (`@Mapper(componentModel="spring")`) | Compile-time mapping, less clutter |
| Routes → Controllers | `2b73e8f` | `*Routes` renamed to `*Controller`; packages reorganized per-feature → per-layer (`community/{controller,dto,entity,mapper,repository,service}`, same for event/user/membership/attachment/auth/search); global exception handler added | Scalable structure; controllers/services stop hand-rolling error responses |
| API versioning | `ab709d4` | All endpoints under `/api/v1/...`; `SecurityConfig` updated | Room to evolve the API without breaking clients |
| `Requires` helper + N+1 fix | `3bdf493` | Shared `Requires` util for user/community/membership lookups; event personalization (stars/votes) changed from per-event queries to two batch fetches mapped in memory | Cleaner services; **performance:** eliminates the N+1 on every personalized event feed |
| Config externalization | `b0ae6dd` | `env.example` + `application.properties` cleanup; hard-coded values moved to properties; dead code removed; Google verification checks moved into a dedicated service; `pom.xml` aligned to new deps | Controllers leaner; secrets/config out of code |
| JWT filter optimization | `f2135d4` | Removed redundant DB lookups from `JWTFilter` (principal built from the token + auth manager instead), cached the `JwtParser` instead of rebuilding per request, switched controllers to `@AuthenticationPrincipal` | **Performance/security:** ~zero DB hits per authenticated request; parser reuse |
| DTO contracts | `ee9a6b6` | Dedicated DTOs for controllers instead of generic `Map` responses; register endpoint no longer returns confidential fields | Typed API contracts; fixes a data-leak on registration |
| Entity relations | `ce67f5e` | Removed unnecessary `@OneToMany` mappings that deviated from schema; kept only on join tables with real FKs | Schema-faithful mappings, fewer surprise cascades |
| Test suite | `4d10b96`, `774533d` | JUnit/Mockito tests for services/controllers, JaCoCo wired into Maven | First regression safety net for the refactor |
| Endpoint alignment | `615b364` | Frontend endpoints updated to the new backend paths | Keeps client in sync with versioned API |
| CORS fix | `4301161` (shared with FE) | `SecurityConfig` CORS corrected during the restructure | Browser clients can actually call the API |

Resulting backend shape (`Backend/src/main/java/com/planchella/`):
`attachment/`, `auth/` (incl. `security/`), `community/`, `event/`, `membership/`, `search/`, `shared/` (config, dto, exception, util incl. `Requires`), `user/` — each feature split `controller/dto/entity/mapper/repository/service` (plus `enums/` where needed).

---

## 2. Frontend architecture refactor

| Step | Commit | What changed | Purpose |
|---|---|---|---|
| Feature-based restructure | `f0830c5` | Codebase reorganized into feature packages (`features/event`, `features/community`, `features/account`, `features/auth`, `features/search`) with layer split inside; shared components extracted to `shared/` | Mirrors the backend structure; features own their components/services/models |
| Pages as orchestrators + layouts | `4301161` | Pages fetch data and pass it down; child components become reusable/sized by parents (`dynamic resize`); two layouts (`MainLayout` with top bar, `AuthLayout` with dotted-grid background) wrap route groups | One layout system for all new pages; components stop fetching for themselves where the page owns the data |
| Real auth plumbing | `1e2375f` | All manual `localStorage` auth-token reads removed from services → central `AuthInterceptor` adds the header; mock route guard replaced with real guards | One place owns auth headers; protected routes actually protect |
| Sidebar service to shared | `5c262d4` | `SidebarService` moved to `shared/`, upward imports removed, search service temporarily dropped from top bar | Shared layering respected (no shared → feature deps) |
| Shared form components | `f7e878d` | Password inputs and form inputs extracted into shared components (`app-form-input` CVA, `app-password-input`) instead of inline copies; search bar restyled | Single source for input styling/behavior; dedupe |
| Community card extraction | `8ce4811` | Community card became its own reusable component; selector restyled to the new system | Reuse + consistent cards |
| Event page orchestration | `e0a6ef0` | Event page refactored to orchestrate (fetch + pass `displayData`), smaller components made resizable by parents, event cards matched to theme | Same component now powers page, dialog, and cards at any size |

---

## 3. Design system: from purple to Paper & Forest

The branch’s visual thread, in order:

1. **Forest Lime dark theme** (`f35ca21` auth pages, `639fd93` top bar) — deep pine surfaces + acid-lime accent, Chakra Petch display / Barlow body, sharp “minimal techy” radii (`--radius-xs/sm/md` only), `--ease-snappy` + `--press-scale` motion tokens.
2. **Darker pine** — canvas/surface/input/elevated stepped down one notch for a deeper, more premium dark.
3. **Dotted-grid everywhere** (`d82edae`) — the animated canvas dot-grid (pointer-reactive glow, runs outside Angular via rAF, static frame under reduced motion) moved from auth-only to the app root, so all pages share it; page-level opaque canvas backgrounds made transparent so dots show through, panels stay opaque.
4. **Paper & Forest (final)** (`0274b8a` + follow-ups) — warm paper canvas `#EDE8DC`, white-sheet surfaces `#FAF7F0`, ink text `#1C2321`, deep forest accent `#166534`/`#14532D`. Light-theme retunes: error reds darkened for contrast on white, two-layer soft `--surface-shadow`, borders = ink at 14%/28%. Token names renamed to match (`--color-paper-*`, `--color-marker-*`).
5. **Cards get depth**: event/community cards gained `box-shadow: var(--surface-shadow)` (previously border-only), and the event-card header strip (`.event-bar`) became solid forest with paper-ink text.

Leftover purple artifacts hunted down along the way: gradient-clipped billboard title, purple FAB gradient + pulsing glow, white event-details container, shared-stylesheet gradient `::before` on empty states (now hidden per-component).

---

## 4. Component work (extractions & new shared pieces)

| Component | Where | Purpose |
|---|---|---|
| `app-profile-pic` (existing, adopted widely) | `shared/components/profile-pic` | One avatar-with-fallback used by top bar, event cards, event page |
| `app-form-input` (+ `multiline`) | `shared/components/form-input` | CVA input/textarea used by auth pages, settings, event builder |
| `app-datetime-picker` | `shared/components/datetime-picker` | New: calendar popup in system style (month nav, today/selected states, time field, Clear/Done, Escape/outside-close), emits `YYYY-MM-DDTHH:mm` like `datetime-local`; used for event Starts/Ends |
| `app-map` | `shared/components/map` | New: wraps `MapService`/Leaflet once (unique container ids, cleanup on destroy). Modes: interactive pick-and-emit (builder) and **read-only** (pan/zoom disabled, event display) |
| `appTilt` directive | `shared/directives/tilt.ts` | New: pointer-tracked perspective tilt (`--tilt-x/--tilt-y`, ≤5°, reduced-motion aware); used by event + community cards. Graceful 350ms return via `:not(:hover)` transition split |
| `app-new-event-button` | `community/components/new-event-button` | Extracted FAB: squared, expands on hover/focus with rolling-char “New Event” label (staggered per-char rise), press feedback |
| `app-event-details-dialog` | `event/components/event-details-dialog` | Extracted from main-page inline markup; `[eventId]`/`[isOpen]`/`(closed)`, Escape to close |
| `app-top-search` | `search/components/top-search` | Search bar + debounced results dropdown (communities/events), optional `communityId` scoping |
| `SearchService` → shared | `shared/services/search.service.ts` | Moved out of the search feature so shared top-bar/billboard can use it without upward deps; consumers updated |

Layout/scroll architecture that came with these:
- **Sticky billboard header**: permanent slim bar (surface bg = “thicker top bar”) containing the search; at rest the search spans full width and the big hero title sits below it; on scroll the title track grows from 0 (grid-template-columns transition, scroll-linked via a `--p` progress variable set from the billboard’s existing scroll listener) while the header height never changes — no flicker, no jump.
- **Bounded page hosts**: `app-main-page` and `app-account-page` got `flex: 1; min-height: 0` hosts so internal scrollers (billboard, right-side) actually scroll instead of the whole shell — same fix class in both places.
- **Top bar left slot is contextual**: “Communities” toggle (with `aria-expanded`) on `/main`, “Back” elsewhere — the old hamburger only worked on main and was dead UI everywhere else.

---

## 5. Optimizations

- **Backend**: JWT filter no longer hits the DB per request and caches its parser; event personalization is 2 batch queries instead of N+1.
- **Frontend**: auth interceptor centralizes headers (services stopped duplicating token logic); dot-grid canvas runs outside Angular with a single rAF loop and pauses when hidden; search is debounced (250ms) with stale-response guarding; shared spinner/loading styles replaced four local copies; scroll morph writes one CSS custom property per frame instead of triggering Angular CD.

---

## 6. Responsive & accessibility

- Account page ≤768px: column layout (profile header row on top, tabs below), type steps down, logout full-width.
- Tabs collapse to icon-only at ≤768px with `aria-label`s; all interactive targets ≥44px (nav tabs, logout, event-card actions, retry/explore).
- Global `:focus-visible` ring token; dialog Escape handling; `prefers-reduced-motion` respected in tilt, spinners, header morph, dialog, and dot-grid (static frame).

---

## Screenshots

Fresh captures from the running dev server (paper theme), in `pr-screenshots/`:

### 01 — Sign-in
![Sign-in on paper background with dotted grid](pr-screenshots/01-signin.jpg)

### 02 — Main feed (rest state)
Full-width community-scoped search directly under the top bar, hero community title below it, forest event-card headers.
![Main feed at rest](pr-screenshots/02-main-feed.jpg)

### 03 — Main feed (scrolled, stuck header)
Mini title left + search right pinned under the top bar; hero scrolled away.
![Main feed scrolled](pr-screenshots/03-main-feed-scrolled.jpg)

### 04 — Event dialog
Quick-view dialog over the blurred feed.
![Event details dialog](pr-screenshots/04-event-dialog.jpg)

### 05 — Event page (`/event/:id`)
Full-page event view with Back affordances.
![Event page](pr-screenshots/05-event-page.jpg)

### 06 — Event builder dialog
Compact 640px tokenized builder with shared inputs and custom checkboxes.
![Event builder](pr-screenshots/06-event-builder.jpg)

### 07 — Datetime picker popup
System-styled calendar with today outlined; opened from the builder’s “Starts” field.
![Datetime picker](pr-screenshots/07-datetime-picker.jpg)

### 08 — Account page (phone width)
Column layout: profile header on top, icon tabs, full-width logout; measured at 746px viewport during verification.
![Account page responsive](pr-screenshots/08-account-page.jpg)

---

## Verification performed

- `ng build` green after every change set (strict templates caught several wiring issues en route — all fixed in-branch).
- Impeccable design detector clean on all touched UI files.
- Live browser verification (shared dev server + running backend) for: feed morph at 3 scroll positions, tilt transform at real hover, dialog open/close, datetime pick → trigger text update, scoped search results, name-URL direct load + Back/Forward, account phone layout metrics (44px targets, icon-only tabs).
- Backend persistence proven end-to-end for map coordinates via the real API (create → DB row → GET → delete test event).
- Backend: existing JUnit/Mockito suite from `4d10b96` was **not** re-run in this session; backend changes were verified against the running instance.
