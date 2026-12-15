# Shared price catalog: implementation and release checks

Status: **IN DEVELOPMENT**. This branch is not approved for distribution.

## Confirmed
- Android forms use IndexedDB and work offline.
- Branch adds `prices` object store, remembers rates per normalized description, prompts before updating an existing rate, and includes catalog in backup/restore.
- Supabase table `public.onnsite_shared_prices` exists with RLS. Authenticated team can read; authorized owners can write.

## Still required before merging
1. Add a proper authenticated session in the Android application; do not embed service-role keys, passwords, or access tokens in source.
2. Add an explicit opt-in shared-catalog sync control, with a visible last-sync/error status. A local-only rate must not be labeled synced.
3. Use the authenticated user's token to fetch `onnsite_shared_prices`. Respect owner-only write permissions; Warren's actual access role must be verified.
4. Resolve offline edits deterministically; do not silently overwrite newer shared prices. Keep original line-item rates in historical invoices and sent snapshots.
5. Test upgrade from existing IndexedDB v1 to v2 with real backed-up data; confirm forms, customers, settings, sent snapshots, PDFs, and signatures survive.
6. Test first entry, description normalization, auto-fill only when rate is zero, update confirmation, cancel-as-job-only, and backup/restore.
7. Run Android GitHub Actions build and verify installed APK on both devices; test offline-to-online sync and permission denial.
8. Check RLS under distinct owner, employee, unauthenticated users. No anonymous access to price data.

## Release policy
Keep PR as draft until all checks pass. Do not merge, publish, or replace installed APK based on source edits alone.
