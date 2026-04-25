-- Table: sensor_data
-- Stores every sensor reading sent by ESP32 boards
CREATE TABLE IF NOT EXISTS sensor_data (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    conveyor_id TEXT NOT NULL,
    item_count INTEGER DEFAULT 0,
    vibration_level REAL DEFAULT 0.0,
    current_draw REAL DEFAULT 0.0,
    timestamp DATETIME DEFAULT (datetime('now'))
);

-- Table: worker_events
-- Records NFC scan-in / scan-out events per worker
CREATE TABLE IF NOT EXISTS worker_events (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    worker_id TEXT NOT NULL,
    worker_name TEXT,
    conveyor_id TEXT,
    event_type TEXT NOT NULL,
    timestamp DATETIME DEFAULT (datetime('now'))
);

-- Table: alerts
-- Generated when thresholds are crossed
CREATE TABLE IF NOT EXISTS alerts (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    conveyor_id TEXT,
    alert_type TEXT NOT NULL,
    message TEXT NOT NULL,
    severity TEXT DEFAULT 'WARNING',
    resolved INTEGER DEFAULT 0,
    timestamp DATETIME DEFAULT (datetime('now'))
);
