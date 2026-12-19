# Codebase Map & Symbol Catalog 🗺️

> **AUTO-GENERATED & VERIFIED BY `aikit update-kb`**
> This document catalogues source modules, types, and exported functions. See Map Coverage for any stack it does not index.
<!-- codebase-map-format: 1 -->

---

## 📊 Codebase Metrics
- **Total Python Modules**: `1`
- **Total Classes**: `2`
- **Total Top-Level Functions**: `27`
- **Total Class Methods**: `9`
- **Total Source Lines**: `482`

## 🧭 Map Coverage
- **Indexed**: python (`1` module(s))
- **Not indexed by this map**: kotlin (`573` file(s))

> Only the languages listed under Indexed are catalogued. A language above is reported as not indexed, never as verified by this map.

---

## 📦 Modules & Exported Symbols

### [`testing/device-benchmark/mobly/remote_control_subscribe_test.py`](testing/device-benchmark/mobly/remote_control_subscribe_test.py)
**Size**: `482` lines

**Classes:**
- `class RemoteControlSubscribeTest`
  - Method `.setup_class()`
  - Method `.test_remote_control_subscribe_to_tv()`
  - Method `.teardown_class()`
  - Method `._install_and_reset_apps()`
  - Method `._configure_direct_endpoint()`
  - Method `._launch_apps()`
  - Method `._enable_remote_control_on_phone()`
  - Method `._pair_phone_to_tv(tv_code)`
  - Method `._subscribe_for_tv()`
- `class Labels`

**Functions:**
- `def first_matching_device(devices, is_tv)`
- `def tap_any_text(serial, texts, timeout_seconds, package)`
- `def tap_remote_control_fab(serial, timeout_seconds)`
- `def tap_pin_code(serial, code)`
- `def tap_keypad_digit(serial, digit, timeout_seconds)`
- `def tap_button_by_text(serial, texts, timeout_seconds)`
- `def parent_map(root)`
- `def nearest_clickable_parent(node, parents)`
- `def wait_for_any_text(serial, texts, timeout_seconds, package)`
- `def wait_for_text(serial, text, timeout_seconds, package)`
- `def wait_for_text_prefix(serial, text_prefix, timeout_seconds, package)`
- `def wait_for_checked_text(serial, texts, timeout_seconds)`
- `def go_to_settings(serial)`
- `def find_any_text(serial, texts, package)`
- `def wait_for_six_digit_code(serial, timeout_seconds)`
- `def type_text(serial, value)`
- `def dump_window(serial)`
- `def find_node(root, text, package, content_desc_only)`
- `def wait_for_foreground_package(serial, package, timeout_seconds)`
- `def foreground_package(serial)`
- `def node_bounds(node)`
- `def adb_text(value)`
- `def shell(serial, *args, check)`
- `def adb(serial, *args, check, device_scoped)`
- `def repo_file(repo_root, path)`
- `def configured_apk(repo_root, configured_path, apk_dir)`
- `def find_repo_root()`

---
