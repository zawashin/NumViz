package numviz;

/**
 * ライブ表示の操作部から計算側へ伝える制御。
 *
 * <p>ソルバー固有の制御型をNumVizへ持ち込まないため、
 * 一時停止・再開・停止・速度変更だけをこのインターフェースで受ける。
 * 対応しない操作は既定の空実装のままでよい。</p>
 */
public interface NvLiveControl {

    /** 一時停止する。 */
    default void pause() {
    }

    /** 一時停止を解除する。 */
    default void resume() {
    }

    /** 計算の停止を要求する。 */
    default void stop() {
    }

    /**
     * 再生速度を設定する。1.0が実時間、0.0は最大速度を表す。
     *
     * @param speed 速度倍率
     */
    default void setSpeed(double speed) {
    }
}
