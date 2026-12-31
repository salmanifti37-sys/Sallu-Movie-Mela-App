# Sallu Movie Mela

A CloudStream-based Android project for discovering movies, anime, and series.

## Current features
- TMDB-powered title search through a Supabase Edge Function.
- Movie and TV title details, release year, description, genres, posters, and backdrops.
- Adult titles are filtered from search results and adult-marked details are rejected.
- Bangladesh watch-provider metadata is available from the backend endpoint; provider metadata is not a playable stream.
- The plugin does not extract, host, or download video files.

## Add the repository to CloudStream

Use this repository manifest URL in CloudStream's repository manager:

`https://raw.githubusercontent.com/salmanifti37-sys/Sallu-Movie-Mela-App/builds/repo.json`

The published repository index is:

`https://raw.githubusercontent.com/salmanifti37-sys/Sallu-Movie-Mela-App/builds/plugins.json`

## Important
TMDB provides metadata; it does not provide movie files or streaming/download rights. Watch-provider data identifies services and availability only. Actual playback or downloads must come from official, licensed, public-domain, or user-owned sources that explicitly permit them. This plugin currently has no playback or download links.

## Build status
- GitHub Actions build succeeded for commit `dc422ec699901c94117be36af8580e6b7d7239ce`.
- Plugin source is in `main`; the installable repository files are published on the `builds` branch.
- Plugin version 2 is being prepared in the current build.

## Third-party repository reference
The project does not bundle third-party extensions. Any external extension should be reviewed independently for its source, permissions, and content rights.
