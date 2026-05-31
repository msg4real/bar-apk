# Bar Inventory — Android App

Native Android app for the Bar Inventory self-hosted server.

## Requirements
- Android Studio Hedgehog or newer
- Android SDK 26+
- A running Bar Inventory server (v1.5+)

## Setup
1. Clone this repo
2. Copy `local.properties.template` to `local.properties` and set your SDK path
3. Open in Android Studio
4. Build and run

## First Launch
1. Enter your server URL (e.g. `https://bar.msg4real.duckdns.org`)
2. The app connects and checks if login is required
3. Sign in with your admin credentials

## Features
- View, add, edit, delete bottles
- Native camera barcode scanning with ML Kit
- Recipe browser with ingredient stock status
- Full admin panel — users, roles, guest access settings
- Granular guest access (viewer/editor/admin without login)
- Encrypted local session storage
- Works with self-signed SSL certs (home server friendly)

## Server Requirements
Your Bar Inventory server must be v1.5+ for the API endpoints:
- `GET  /api/health`
- `POST /api/auth/login`
- `POST /api/auth/logout`
- `GET  /api/bottles`
- `GET  /api/recipes`
- `GET  /api/admin/users` (admin only)
