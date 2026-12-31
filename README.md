# Sallu Movie Mela

A CloudStream-based Android project for discovering movies, anime, and series.

## Project goals
- Use TMDB for title metadata, posters, and descriptions (metadata only).
- Organize supported, authorized watch sources through a repository.
- Show a Watch action when a valid supported watch source is available.
- Show a Download action only when the source explicitly supports lawful downloads.
- Keep app branding and repository identity as Sallu Movie Mela.

## Important
TMDB provides metadata; it does not provide movie files or streaming/download rights. This project is intended for official, licensed, public-domain, or user-owned media sources only.

## Build status
- CloudStream plugin scaffold builds successfully in GitHub Actions.
- Published repository manifest: `https://raw.githubusercontent.com/salmanifti37-sys/Sallu-Movie-Mela-App/builds/repo.json`
- Current plugin is a starter catalog only. Search metadata, title details, watch links, and downloads are not connected yet.

## Third-party repository reference
- Phisher CloudStream Extensions: https://github.com/phisher98/cloudstream-extensions-phisher
- This is an external third-party project, not owned or maintained by Sallu Movie Mela. It is documented here as a reference only; its extensions are not bundled into this repository. Check each extension's source, permissions, and content rights before using it.

## Planned next steps
1. Connect TMDB metadata through a protected backend (do not expose API secrets in the plugin).
2. Add title details and search.
3. Add Watch and Download actions only for verified, authorized sources.
