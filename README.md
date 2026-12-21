<div align="center">

<img src="docs/assets/brand/logo.png" alt="Google Photos Morphe V2 Logo" width="80" height="80" />

# Google Photos Morphe V2

**Stock Google Photos by default — unlimited Pixel backup out of the box, 22 modular Morphe patches (<code>8.0.0–8.4.0</code>), Full-Speed Background Network v2, Storage Rescue, Library Power, and >52% leaner code verified end-to-end on real APKs.**

<p>
  <a href="https://github.com/likhsout/google-photos-morphe-v2/releases/latest"><img src="https://img.shields.io/github/v/release/likhsout/google-photos-morphe-v2?style=for-the-badge&label=release&color=38BDF8" alt="Latest Release" /></a>
  <a href="https://github.com/likhsout/google-photos-morphe-v2/releases"><img src="https://img.shields.io/github/downloads/likhsout/google-photos-morphe-v2/total?style=for-the-badge&color=22C55E&label=downloads" alt="Total Downloads" /></a>
  <a href="https://github.com/likhsout/google-photos-morphe-v2/releases/latest"><img src="https://img.shields.io/github/downloads/likhsout/google-photos-morphe-v2/latest/total?style=for-the-badge&color=10B981&label=latest%20downloads" alt="Latest Release Downloads" /></a>
  <a href="https://github.com/likhsout/google-photos-morphe-v2/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/likhsout/google-photos-morphe-v2/ci.yml?branch=main&style=for-the-badge&label=CI" alt="CI Status" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-818CF8?style=for-the-badge" alt="GPL-3.0" /></a>
  <a href="https://github.com/likhsout/google-photos-morphe-v2/stargazers"><img src="https://img.shields.io/github/stars/likhsout/google-photos-morphe-v2?style=for-the-badge&color=FBBF24&label=Stars" alt="GitHub Stars" /></a>
  <a href="https://github.com/likhsout/google-photos-morphe-v2/network/members"><img src="https://img.shields.io/github/forks/likhsout/google-photos-morphe-v2?style=for-the-badge&color=38BDF8&label=Forks" alt="GitHub Forks" /></a>
  <a href="#all-22-patches"><img src="https://img.shields.io/badge/Google%20Photos-8.0.0%20%E2%80%93%208.4.0-2DD4BF?style=for-the-badge" alt="Google Photos 8.0.0 - 8.4.0" /></a>
  <a href="#verified-live-on-android-10"><img src="https://img.shields.io/badge/Live%20E2E-48%2F48%20Verified-8B5CF6?style=for-the-badge" alt="48/48 Live E2E Verified" /></a>
</p>

<p>
  <a href="https://morphe.software/add-source?github=likhsout/google-photos-morphe-v2&name=Google%20Photos%20Morphe%20V2">
    <img src=".github/assets/add-to-morphe.svg" alt="Add Google Photos Morphe V2 to Morphe Manager" height="52" />
  </a>
</p>

<p>
  <a href="https://likhsout.github.io/google-photos-morphe-v2/"><img src="https://img.shields.io/badge/Interactive%20Site-0F172A?style=for-the-badge&logo=githubpages&logoColor=2DD4BF" alt="Interactive Product Site" /></a>
  <a href="https://github.com/likhsout/google-photos-morphe-v2/issues"><img src="https://img.shields.io/badge/Report%20a%20Bug-EF4444?style=for-the-badge&logo=github&logoColor=white" alt="Report a Bug" /></a>
</p>

<p>
  <a href="https://likhsout.github.io/google-photos-morphe-v2/">🌐 Showcase &amp; Simulator</a> &nbsp;&middot;&nbsp;
  <a href="#one-click-install">⚡ 1-Click Install</a> &nbsp;&middot;&nbsp;
  <a href="#why-gphotos-ultimate">🏆 Comparison</a> &nbsp;&middot;&nbsp;
  <a href="#ultimate-engines">⚡ 6 Ultimate Engines</a> &nbsp;&middot;&nbsp;
  <a href="#extreme-optimization-proof">📉 &gt;50% Code Reduction</a> &nbsp;&middot;&nbsp;
  <a href="#all-22-patches">🧩 22 Patches</a> &nbsp;&middot;&nbsp;
  <a href="#verified-live-on-android-10">📱 48/48 E2E</a> &nbsp;&middot;&nbsp;
  <a href="ARCHITECTURE.md">📐 Architecture</a>
</p>

</div>

> **Source &amp; Patch Bundle Only:** Google Photos Morphe V2 ships auditable GPL-3.0 source code and signed `.mpp` Morphe patch bundles — never pre-patched APKs. Derivative of [`Akash-Sriram/morphe-google-photos`](https://github.com/Akash-Sriram/morphe-google-photos) (`v1.20.0`) and [`RookieEnough/De-Vanced`](https://github.com/RookieEnough/De-Vanced) for the [Morphe](https://morphe.software) engine.

> **Unofficial project.** Google Photos Morphe V2 is an independent, modified patch bundle maintained by [`likhsout`](https://github.com/likhsout). It is **not** affiliated with or endorsed by Google, the Morphe project, Morphe Google Photos (MGP), or GPhotos Ultimate. The names "Google Photos" and "Morphe" are used only to say which app it patches and which patcher it targets.
>
> **Where the code comes from.** This repository continues [`mjyoke1111/gphotos-ultimate`](https://github.com/mjyoke1111/gphotos-ultimate) (taken at `v1.2.2`), which is itself based on [`Akash-Sriram/morphe-google-photos`](https://github.com/Akash-Sriram/morphe-google-photos) and [`RookieEnough/De-Vanced`](https://github.com/RookieEnough/De-Vanced). Nearly all of the code and documentation here is their work. Who wrote what, and under which licence, is in [NOTICE.md](NOTICE.md) and [ATTRIBUTION.md](ATTRIBUTION.md).
>
> **Verification status.** The binding, emulator E2E and screenshot evidence quoted on this page was produced by GPhotos Ultimate for its `v1.2.1` release and has **not** been re-run for this repository. Changes made here so far (regrouped Morphe Settings with search and a Storage & Library card, dynamic color switch, custom package name option, timed-boost chip fix) are covered by the offline and JUnit suites only.

---

<a id="one-click-install"></a>
## ⚡ Install in Three Steps (Non-Root &amp; Root)

1. **Add Source to Morphe Manager** — Tap **[Add to Morphe Manager](https://morphe.software/add-source?github=likhsout/google-photos-morphe-v2&name=Google%20Photos%20Morphe%20V2)** (or paste `https://likhsout.github.io/google-photos-morphe-v2/patches-bundle.json` inside **Morphe Manager → Settings → Sources → Add GitHub repo: `likhsout/google-photos-morphe-v2`**).
2. **Select Stock Google Photos &amp; Patches** — Target Google Photos `8.0.0.1011730683` through `8.4.0`. Core backup, GmsCore, toolkit, privacy, and USB scanning defaults stay enabled; toggle any of the **6 opt-in Ultimate patches** (`Full-Speed Background Network`, `Backup Health & Pipeline Ledger`, `Storage Rescue Planner`, `Library Power`, `Comfort & Cleanup`, `Flag Snapshots & Diff`) or install them all cleanly.
3. **Install &amp; Verify Checksums** — Install alongside **[Morphe MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases)** (`7.5.0`, non-root) or disable `GmsCore support` for rooted native Play Services, then open **Google Photos → Settings → Morphe Settings**. Every release ships `SHA256SUMS` and GitHub build provenance:

```bash
gh release download --repo likhsout/google-photos-morphe-v2 --pattern 'patches-*.mpp' --pattern SHA256SUMS
sha256sum -c SHA256SUMS
gh attestation verify patches-*.mpp --repo likhsout/google-photos-morphe-v2
```

---

<a id="why-gphotos-ultimate"></a>
## 🏆 Why Google Photos Morphe V2 Outperforms Every Offering

| Capability | Stock Photos | Legacy ReVanced Forks | Upstream MGP (`v1.20.0`) | **Google Photos Morphe V2** |
|---|:---:|:---:|:---:|:---:|
| **Modular 22-patch bundle (`8.0.0–8.4.0`)** | — | ❌ Monolithic / stale | ✅ 16 patches | ✅ **Full 16 MGP + 6 Ultimate patches** |
| **Unlimited Pixel XL / Pixel 5 backup spoof** | ❌ | Single spoof | ✅ | ✅ **Auto + per-mode Pixel XL / Pixel 5** |
| **Stock-first opt-in guarantee** | — | ❌ Forced flags | Mostly | ✅ **All 6 Ultimate engines OFF until toggled** |
| **Background Full-Speed Network v2** | ❌ Doze-throttled | ❌ | ❌ | ✅ **DataSync FGS + 1h/3h Timed Boost + Window + Thermal Guard** |
| **Backup Health &amp; SQLite Pipeline Ledger** | ❌ | ❌ | ❌ | ✅ **Error classifier + SQLite/spoof/GmsCore/Doze self-check** |
| **Storage Rescue v1 (dry-run audit)** | ❌ | ❌ | ❌ | ✅ **Zero-mutation quota &amp; space planner + keep-days/RAW skip** |
| **Library Power v1 (views, drift &amp; export)** | ❌ | ❌ | ❌ | ✅ **Smart Views, &gt;24h date-drift check, `manifest_version: 1` JSON** |
| **Comfort Declutter &amp; Flag Snapshots** | ❌ Forced upsells | ❌ | Raw flags | ✅ **7 declutter cards + JSON diff/import/export rollback** |
| **Dual-APK real emulator E2E proof** | First-party | ❌ Rare | Build-only CI | ✅ **48/48 Android 10 E2E (`8.0.0` + `8.3.0`) · 0 crashes** |

### Three non-negotiable commitments

| Commitment | What it means in practice |
|---|---|
| **Stock-first** | Install it and Google Photos behaves like stock. Only the invisible backup plumbing is default-on; every Ultimate engine ships **OFF**. |
| **Live &amp; reversible** | Toggle any engine or setting live inside **Photos → Settings → Morphe Settings** — zero re-patching, zero data migration. |
| **Honest telemetry** | Every counter shown on screen comes from real device state (kernel `TrafficStats`, read-only Photos SQLite, `PowerManager`, `PackageManager`). Zero synthetic metrics. |

---

<a id="ultimate-engines"></a>
## ⚡ The 6 Opt-In Ultimate Engines (+ Full 16 MGP Core)

| Engine / Feature Set | What It Delivers | Default |
|---|---|---:|
| **Full-Speed Background Network v2** | Non-exported `FOREGROUND_SERVICE_TYPE_DATA_SYNC` service (`FullSpeedNetworkService`), `WIFI_MODE_FULL_LOW_LATENCY` / `HIGH_PERF` + bounded `PARTIAL_WAKE_LOCK`, **1h / 3h Timed Boost**, interactive **"Stop Boost"** notification action, overnight schedule window, Wi-Fi/charging guards, `ThermalGovernor` thermal cut-out (`≥46 °C` pause / `&lt;42 °C` resume), Android 15–16 `onTimeout` graceful standby, and real `TrafficStats` metering. | `OFF` |
| **Backup Health &amp; Pipeline Ledger** | Classified backup-error console (`Identity · Account · Quota · Permission · Network · Server`) backed by `MORPHE_BACKUP` logs, plus read-only self-check verifying active spoof profile, GmsCore binding, Toolkit bindings, Doze status, and SQLite (`gphotos*.db`) local vs. cloud counts. | `OFF` |
| **Storage Rescue Planner v1** | Strictly read-only dry-run quota &amp; verified space planner over `MediaStore` + read-only `gphotos*.db`: estimates Storage Saver savings, protects `RAW / HEIC / Motion Photos` and optional videos, enforces a fail-closed `Keep recent originals` (`7d` / `30d` / `90d` / `Forever`) floor, and copies a structured report with zero mutations. | `OFF` |
| **Library Power v1** | On-demand local library audit: Smart Library Views (Screenshots, Messaging Media, Large Videos, Local-Only Unbacked-Up), `&gt;24h` capture-date drift preview across camera/WhatsApp filenames and cached Takeout `.json` sidecars, and atomic `manifest_version: 1` Immich/PhotoPrism JSON export. | `OFF` |
| **Comfort &amp; Cleanup** | Seven independent, reversible Phenotype declutter switches (Memories Explore lane, Photo Puzzle card, Create hero banner, suggestion chips, Made-For-You promo shelf, Google One avatar ring, Gemini blue aura ring) with 1-tap reset. | `OFF` |
| **Flag Snapshots &amp; Diff** | Timestamped JSON backups of Phenotype overrides, live risk-tiered diffs (`Safe UI` · `Feature Gate` · `High Impact`), validated clipboard JSON import/export, and 1-tap experiment rollback. | `OFF` |
| **Full 16 MGP Core (`8.0.0–8.4.0`)** | Live-switchable Pixel XL / Pixel 5 / Original Device spoofing + Exynos encoder fix, decoupled DCIM &amp; upload-photos-only toggle, timeline folder filter, local Creation exporter, Native Media Toolkit v3.3.0, USB/SAF `&gt;200 MB` media scanner, share link &amp; lossless EXIF/GPS scrubber, telemetry stripping, AMOLED black theme, AI model seeding, and GmsCore support. | Stock MGP |

---

<a id="extreme-optimization-proof"></a>
## 📉 Extreme Optimization Proof (`&gt;50%` Code Reduction, Zero Lost Features)

The entire repository underwent systemic consolidation (`SharedExtensionPatch`, `BindingHelpers.kt`, `MorpheUiPrimitives.java`, `LocalLibraryIndex.java`, `ToolkitAligner.java`, unified `scripts/e2e/colab_e2e.py`, and streamlined static site/CI) while preserving every single one of the **22 patches**, option keys, Material 3 dialogs, and E2E assertions:

| Metric | Baseline (`c68bdb0`) | Final Optimized | Reduction |
|---|---:|---:|---:|
| **Source code files** (`.java,.kt,.kts,.py,.sh,.html,.js,.css`) | `230` | **`168`** | **`-27.0%` files** |
| **Source code total lines** | `87,855 L` | **`39,606 L`** | **`-54.92%`** |
| **Source code non-blank/non-comment SLOC** | `73,158 S` | **`34,711 S`** | **`-52.55%`** |
| **Source + XML total lines** | `93,040 L` | **`42,211 L`** | **`-54.63%`** |
| **Source + XML SLOC** | `78,335 S` | **`37,308 S`** | **`-52.37%`** |
| **Colab E2E harnesses** | `3` scripts (`2,636 L`) | **`1` unified script (`402 L`)** | **`-84.7%`** |

---

<a id="verified-live-on-android-10"></a>
## 📱 Live Android 10 Emulator Screenshots (`48 / 48` Verified)

Captured automatically from patched Google Photos APKs running alongside MicroG-RE `7.5.0` on Android 10 (`API 29`, real seeded `MediaStore` media):

| Morphe Settings Hub | Speed Schedule &amp; Guards | Full-Speed Boost Active | Pipeline &amp; Storage Ledger |
| :---: | :---: | :---: | :---: |
| <img src="docs/assets/screenshots/emu-02-settings-top.png" width="210" alt="Morphe Settings Hub" /> | <img src="docs/assets/screenshots/emu-03-schedule-dialog.png" width="210" alt="Speed Schedule Dialog" /> | <img src="docs/assets/screenshots/emu-04-settings-active.png" width="210" alt="Full-Speed Active" /> | <img src="docs/assets/screenshots/emu-05-pipeline-ledger.png" width="210" alt="Pipeline Ledger" /> |
| **Comfort &amp; Cleanup (7 Filters)** | **Flag Snapshots &amp; Diff** | **Storage Rescue v1 Planner** | **Library Power v1 + Manifest** |
| <img src="docs/assets/screenshots/emu-06-comfort.png" width="210" alt="Comfort & Cleanup" /> | <img src="docs/assets/screenshots/emu-07-flag-snapshots.png" width="210" alt="Flag Snapshots" /> | <img src="docs/assets/screenshots/emu-08-storage-rescue.png" width="210" alt="Storage Rescue v1" /> | <img src="docs/assets/screenshots/emu-09-library-power.png" width="210" alt="Library Power v1" /> |

<p align="center">
  <img src="docs/assets/brand/poster.png" alt="Google Photos Morphe V2 Three-Layer Architecture & Verification Poster" width="100%" />
</p>

---

<a id="all-22-patches"></a>
## 🧩 All 22 Modular Patches

<!-- PATCHES_START -->
Currently **`22` patches** across **1 package** — full details and options in [**`PATCHES.md`**](PATCHES.md). · **v1.2.2** (`main`)

| # | App | Patches | Versions | Package |
|---:|---|---:|---|---|
| 1 | [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 22 | `8.3.0.1032258758`, `8.0.0.1011730683` (stable)<br><sub>+ 9 experimental (`8.1`–`8.4`)</sub> | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
<!-- PATCHES_END -->

---

## 🧪 End-to-End Verification Ledger

| Gate | Command / Harness | Latest Result |
|---|---|---|
| **Offline regression suites** | `sh tests/security/run.sh && sh tests/fixes/run.sh && sh tests/ultimate/run.sh` | **499 / 499 passed** (`193` security, `122` fix + `5` SQLite timeline assertions, `179` Ultimate checks) |
| **Gradle JUnit + R8 + AnimalSniffer** | `./gradlew :patches:check :extensions:shared:library:testDebugUnitTest :patches:buildAndroid generatePatchesList` | **BUILD SUCCESSFUL** (`17 / 17` JUnit tests across `PonytailGPhotosAuditTest` + `BytecodeAndGmsTests`, `minApiLevel 26`, `patches-1.2.1.mpp` = `4,050,524 B`) |
| **Real stock APK bindings** | `MORPHE_CLI=... bash scripts/verify-bindings.sh patches-*.mpp stock_apks/*.apk` | **100% bound, 0 warnings/errors** on both `8.0.0.1011730683` and `8.3.0.1032258758` |
| **Android 10 Dual-Build Live E2E** | `colab exec -s gphotos-e2e -f scripts/e2e/colab_e2e.py` | **48 / 48 passed** (`24 / 24` on `8.0.0.1011730683`, `24 / 24` on `8.3.0.1032258758`, **0 crashes**) |

---

## 🗂 Lineage &amp; Documentation

| Project | Scope | Latest | Link |
|---|---|---|---|
| **Google Photos Morphe V2** *(this repo)* | Modular **22-patch** bundle for Google Photos (`8.0.0–8.4.0`) | [latest](https://github.com/likhsout/google-photos-morphe-v2/releases/latest) | [`likhsout/google-photos-morphe-v2`](https://github.com/likhsout/google-photos-morphe-v2) |
| **GPhotos Ultimate** *(direct source)* | The bundle this repository continues: Ultimate features, tests, docs and release tooling | `v1.2.2` | [`mjyoke1111/gphotos-ultimate`](https://github.com/mjyoke1111/gphotos-ultimate) |
| **Morphe Google Photos (MGP)** | The 16-patch base, Morphe Settings and Toolkit | `v1.20.0` (archived) | [`Akash-Sriram/morphe-google-photos`](https://github.com/Akash-Sriram/morphe-google-photos) |
| **De-Vanced** | Original patching foundation | — | [`RookieEnough/De-Vanced`](https://github.com/RookieEnough/De-Vanced) |

- **[Interactive Showcase &amp; Full-Speed Simulator](https://likhsout.github.io/google-photos-morphe-v2/)** — Live Morphe setup, filterable 22-patch index, simulator &amp; lightbox.
- **[ARCHITECTURE.md](ARCHITECTURE.md)** — Three-layer Kotlin/Java/Toolkit architecture, fingerprint risk map &amp; invariants.
- **[docs/TESTING.md](docs/TESTING.md)** · **[docs/STATUS.md](docs/STATUS.md)** · **[COMMANDS.md](COMMANDS.md)** — Verification ledger, reproducible Colab E2E guide, and commands runbook.
- **[docs/RELEASING.md](docs/RELEASING.md)** · **[SECURITY.md](SECURITY.md)** · **[CONTRIBUTING.md](CONTRIBUTING.md)** · **[CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)** · **[NOTICE.md](NOTICE.md)** — Dual-channel `semantic-release`, trust boundaries, and upstream attributions.

## Support the original authors

Most of this bundle is the work of the upstream projects. If it saves you time, support them:
[mjyoke1111 (GPhotos Ultimate)](https://buymeacoffee.com/mjyoke1111) · [Akash Sriram (Morphe Google Photos)](https://github.com/Akash-Sriram) · [Morphe](https://github.com/MorpheApp).
