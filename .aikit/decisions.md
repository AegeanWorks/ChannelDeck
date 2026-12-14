# Decisions

Why this project is built the way it is, oldest first. One entry per decision that changes a
contract, a dependency, a data format or the architecture; IDs are consecutive and never reused.

<!-- Entry format:
### ADR-NNN: <decision in one line>
- **Date**: YYYY-MM-DD
- **Status**: Accepted
- **Context**: <what forced the decision>
- **Decision**: <what was decided>
- **Consequences**: <what follows, including what it costs>
-->

### ADR-001: ChannelDeck is a GPL-3.0 fork of M3UAndroid
- **Date**: 2026-12-13
- **Status**: Accepted
- **Context**: M3UAndroid (oxyroid/M3UAndroid, commit 32f3658d) is archived and GPL-3.0. ChannelDeck modifies it to add manual channel ordering, remote channel up/down, and list editing.
- **Decision**: Keep the upstream GPL-3.0 LICENSE and copyright notices, mark modifications, license all ChannelDeck code under GPL-3.0, and publish complete corresponding source whenever an APK or repository is distributed. Never relicense under AIKit AL-1.1 or another tier.
- **Consequences**: Public distribution carries GPL source and Installation Information duties (GPLv3 section 6 for User Products). AIKit license tiers do not apply; the upstream LICENSE is authoritative.

### ADR-002: Skip the Windows host test for DataStore double writes
- **Date**: 2026-12-14
- **Status**: Accepted
- **Context**: androidx DataStore 1.1.7 FileStorage renames its scratch file with java.io.File.renameTo, which cannot replace an existing file on Windows, so the two-write ThemePreferences test fails on Windows hosts though it passes on Linux CI and real Android devices.
- **Decision**: Guard only the two-write theme snapshot test with a Windows-only JUnit assumption and keep every assertion unchanged everywhere else.
- **Consequences**: Windows developers see the test skipped instead of a false failure; Linux CI and device runs still enforce the full snapshot behavior.
