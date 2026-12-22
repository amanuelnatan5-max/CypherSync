# Architecture

## Components

- Android AccessibilityService: observes only Samsung Camera UI events and extracts a conservative recording-state signal.
- Android bridge: TCP server on port 8765, newline-delimited JSON messages.
- Windows controller: connects to the phone bridge and OBS WebSocket v5 (port 4455).
- State coordinator: applies desired state and suppresses echo commands.

## Protocol draft

Phone → PC:
```json
{"type":"camera_state","state":"recording","sequence":1}
{"type":"camera_state","state":"idle","sequence":2}
```

PC → phone:
```json
{"command":"camera_start","origin":"windows","operation_id":"..."}
{"command":"camera_stop","origin":"windows","operation_id":"..."}
```

The phone must acknowledge commands and report the resulting observed state. A command acknowledgement is not proof that the camera actually started or stopped.

## Safety rules

- Treat ambiguous accessibility UI as unknown; never infer idle from a missing timer alone.
- Ignore state echoes associated with the same operation ID.
- On disconnect, do not issue blind start/stop commands; reconnect and reconcile actual state.
- Keep the existing phone orientation and ADB/scrcpy settings unchanged.
