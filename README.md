# Nova Remote Desktop

Java remote desktop application for controlling a machine over a trusted local network.

Version 2.0 introduces a redesigned Host and Client interface plus session PIN authentication during connection handshake.

## Features

- Host or connect to a remote session on the same network.
- Session PIN authentication for connection approval.
- Live screen streaming with remote mouse and keyboard control.
- Adjustable compression quality for performance tuning.
- Cross-platform scripts for Windows, Linux, and macOS.

## Requirements

- JDK 8 or higher (`javac` required).
- Trusted network connectivity between host and client.

## Quick Start

### Windows

```powershell
.\\build.bat
.\\run.bat
```

### Linux / macOS

```bash
chmod +x build.sh run.sh
./build.sh
./run.sh
```

The build creates `out/` with compiled classes. It is generated output and should not be committed.

## Usage

### Host a session

1. Launch the app and click Host a session.
2. Share Host IP and Session PIN with the remote user.
3. Keep the Host Control Deck open while connected.
4. Adjust quality slider when needed.

### Connect to a host

1. Launch the app and click Connect to a host.
2. Enter the host IP and the 6-digit Session PIN.
3. After connection, click the viewer to capture input.
4. Press Esc to release focus.

### Local testing

1. Open terminal 1 and start Host a session.
2. Open terminal 2 and connect to `127.0.0.1` with the host PIN.

## Screenshots

Add screenshots under `docs/screenshots/` and use this section to showcase the new v2.0 UI:

```markdown
![Host Control Deck v2.0](docs/screenshots/host-v2.png)
![Client Viewport v2.0](docs/screenshots/client-v2.png)
```

## Project Structure

```text
.
|-- build.bat
|-- build.sh
|-- run.bat
|-- run.sh
`-- src/main/java/remotedesktop/
    |-- Main.java
    |-- common/
    |   |-- Config.java
    |   |-- InputData.java
    |   |-- Message.java
    |   |-- MessageListener.java
    |   |-- MessageType.java
    |   `-- NetworkHandler.java
    |-- client/
    |   |-- Client.java
    |   |-- ClientConnection.java
    |   |-- ImageDecoder.java
    |   |-- InputCapture.java
    |   |-- InputSender.java
    |   `-- ScreenViewer.java
    |-- host/
    |   |-- Host.java
    |   |-- HostServer.java
    |   |-- ImageCompressor.java
    |   |-- InputSimulator.java
    |   `-- ScreenCapture.java
    `-- ui/
        |-- ClientPanel.java
        |-- HostPanel.java
        |-- MainMenu.java
        `-- UiTheme.java
```

## Troubleshooting

- Cannot connect: verify the host is listening before the client attempts to connect.
- Invalid PIN: confirm you entered the current 6-digit Session PIN shown on host.
- Version mismatch: both sides must run the same app version.
- Firewall issue: allow Java through firewall for local-network testing.
- High latency: lower stream quality or reduce `FRAME_RATE` in `Config.java`.

## License

MIT License. See [LICENSE](LICENSE).

## Contributing

Pull requests are welcome. Keep changes focused and avoid committing generated files.
