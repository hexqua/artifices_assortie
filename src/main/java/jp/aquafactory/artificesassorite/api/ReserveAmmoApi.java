package jp.aquafactory.artificesassorite.api;

import jp.aquafactory.artificesassorite.item.modifier.enchantedmagazine.EnchantedMagazine;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 他 MOD が銃のエンチャントマガジンにある予備弾を扱うための API。 */
public final class ReserveAmmoApi {
    private ReserveAmmoApi() {}

    /** 有効な予備弾スロットをたどる順序。 */
    public enum ConsumptionOrder {
        FRONT_TO_BACK,
        BACK_TO_FRONT
    }

    /**
     * 銃の予備弾のうち、プレイヤー側で有効なスロットにある弾の合計を返す。
     * サーバーでは現在の設定、クライアントでは同期済みの設定を使う。銃以外は 0 を返す。
     * 予備弾は通常弾として扱い、選択中の弾種にかかわらず計数する。
     */
    public static long count(Player player, ItemStack gun) {
        return EnchantedMagazine.reserveDisplay(player, gun).rounds();
    }

    /**
     * サーバースレッド上で、渡された銃の有効な予備弾スロットを指定順に消費する。
     * 残弾が要求数より少なければ有効な予備弾をすべて消費し、実際に消費した弾数を返す。
     * 0 以下の要求や銃以外は 0 を返す。通常弾倉や所持弾には触れず、射撃イベントも発行しない。
     * 選択中の弾種にかかわらず、通常弾として扱う予備弾を消費する。
     *
     * @param player 銃を使用するサーバー側のプレイヤー。同じ銃の改造メニューを開いていれば同期する
     * @param gun 更新対象の銃の実スタック
     * @param rounds 消費する予備弾数の上限
     * @param order 消費するスロットの順序
     * @return 実際に消費した予備弾数
     * @throws NullPointerException 消費順が null の場合
     */
    public static long consume(ServerPlayer player, ItemStack gun, long rounds, ConsumptionOrder order) {
        return EnchantedMagazine.consumeReserve(player, gun, rounds, order);
    }
}
