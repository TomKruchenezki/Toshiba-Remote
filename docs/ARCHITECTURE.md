# Architecture

```text
┌─────────────────────────────┐
│ Samsung / Android phone     │
│ Jetpack Compose UI          │
│  ├─ Black Remote skin      │
│  └─ CT-95003 skin          │
└──────────────┬──────────────┘
               │ Local Wi-Fi
      ┌────────┴────────┐
      │                 │
 mDNS discovery     TLS + protobuf
 _androidtvremote2  6467 pairing
                    6466 control
      │                 │
      └────────┬────────┘
               ▼
┌─────────────────────────────┐
│ Toshiba 65\" Android TV     │
│ Android TV Remote Service   │
└─────────────────────────────┘
```
