package dev.anvilcraft.deerplus.network;

import dev.anvilcraft.deerplus.AnvilCraftDeerPlus;
import dev.anvilcraft.deerplus.util.TrueSweepHelper;
import dev.anvilcraft.lib.v2.network.packet.IPacket;
import dev.anvilcraft.lib.v2.network.packet.IServerboundPacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

/**
 * 客户端攻击挥空（点空气/方块）时通知服务端直接执行横扫的包，携带出手时的攻击蓄力。
 */
public record AutumniumSwingPacket(float attackStrengthScale) implements IServerboundPacket {
    public static final Type<AutumniumSwingPacket> TYPE =
        IPacket.type(AnvilCraftDeerPlus.of("autumnium_swing"));
    public static final StreamCodec<ByteBuf, AutumniumSwingPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.FLOAT, AutumniumSwingPacket::attackStrengthScale,
        AutumniumSwingPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public void handleOnServer(Player player) {
        TrueSweepHelper.sweepOnMiss(player, this.attackStrengthScale);
    }
}
