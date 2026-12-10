package dev.pixelsuite.network;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** The system owns this tile. Privileged behavior is installed by SystemUiHook. */
public final class NetworkTileService extends TileService {
    @Override public void onStartListening() {
        Tile tile = getQsTile();
        if (tile != null) {
            tile.setLabel("网络模式");
            tile.setSubtitle("请启用模块并重启系统界面");
            tile.setState(Tile.STATE_INACTIVE);
            tile.updateTile();
        }
    }

    @Override public void onClick() {
        // This fallback is reached only when the SystemUI hook has not loaded.
        android.widget.Toast.makeText(this, "请在 LSPosed 启用模块，勾选系统界面后重启手机", android.widget.Toast.LENGTH_LONG).show();
    }
}
