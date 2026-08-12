# Release Policy

## Support policy

The plugin major version identifies an officially supported CT compatibility line.

| Plugin line | Officially supported CT version | Status |
| --- | --- | --- |
| 2.x | 2026.06 or later | Current development line |
| 1.x | 2025.12 or earlier | Maintenance only |

Runtime feature gates do not change this support policy. `CTVersionValidator` checks whether a specific feature can run with an installed CT version; for example, source synchronization requires CT 2024.12 or later, and AI features require CT 2025.12 or later.

## Versioning rules

- Use a minor or patch release for additive changes that preserve existing CT CLI arguments and result formats.
- Start a new major line when a change breaks compatibility with previous CT CLI arguments, paths, or result formats.
- Keep compatibility checks in `CTVersionValidator` when a feature has a CT version requirement.

## Release steps

1. Verify the target CT compatibility line.
2. Update the plugin version in `pom.xml`.
3. Run the test suite and build the HPI artifact with `mvn clean package`.
4. Tag the release and publish the HPI through the approved distribution channel.

## Legacy maintenance

Create a `release/v<major>` branch only when a maintenance fix is required for a legacy major line. Do not add new features to a legacy line.
