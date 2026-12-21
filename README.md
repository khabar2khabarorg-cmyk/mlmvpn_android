# MOHSEN VPN

Independent Android VPN client built around the official [Aether](https://github.com/CluvexStudio/Aether) WARP/MASQUE engine.

## Design

- Android `VpnService` creates the device TUN.
- The official Aether v2.5.0 Android binary provides the local SOCKS5 endpoint at `127.0.0.1:1819`.
- `hev-socks5-tunnel` bridges the Android TUN file descriptor to Aether's SOCKS5 endpoint.
- Aether's `--turbo` mode performs gateway selection based on real traffic reachability; the service restarts the core if it exits.
- No MLM configuration feeds, proxy subscriptions, or legacy MLM code are part of this source tree.

## Device support

Build targets: `arm64-v8a` and `armeabi-v7a` (including Samsung Galaxy A20s variants).

## Build

Pushes to `main` run the Android CI workflow. It downloads the pinned Aether release, verifies its published SHA-256 files, builds the TUN bridge from the upstream source, then assembles a debug APK.

## Third-party components

- Aether: AGPL-3.0, copyright CluvexStudio. Source and license: https://github.com/CluvexStudio/Aether
- hev-socks5-tunnel: MIT, copyright hev. Source and license: https://github.com/heiher/hev-socks5-tunnel

This repository contains the MOHSEN VPN Android client and build integration. It does not claim ownership of those upstream engines.

## Current development status

The Android app scaffold and native integration contract are being established first. A successful CI build is not proof of a working VPN: the APK must still pass device-level tunnel, DNS, IPv4/IPv6, reconnect, and leak tests before it is called release-ready.
