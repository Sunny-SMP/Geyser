/*
 * Copyright (c) 2026 GeyserMC. http://geysermc.org
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 * @author GeyserMC
 * @link https://github.com/GeyserMC/Geyser
 */
package org.geysermc.geyser.network.bedrock.nethernet.codec;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import org.cloudburstmc.protocol.bedrock.netty.BedrockPacketWrapper;
import org.geysermc.geyser.GeyserImpl;

/**
 * Logs every packet sent over NetherNet with its first bytes, to see which one a client drops the connection on.
 * Only installed with -DGeyser.LogNetherNetPackets=true, as it logs every resource pack chunk too.
 */
@ChannelHandler.Sharable
public class NetherNetPacketLogger extends ChannelOutboundHandlerAdapter {
    public static final String NAME = "nethernet-packet-logger";
    public static final NetherNetPacketLogger INSTANCE = new NetherNetPacketLogger();
    public static final boolean ENABLED = Boolean.getBoolean("Geyser.LogNetherNetPackets");

    private static final int LOGGED_BYTES = 512;
    private static final int LOGGED_CHARS = 400;

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        if (msg instanceof BedrockPacketWrapper packet && packet.getPacketBuffer() != null) {
            try {
                log(packet, packet.getPacketBuffer());
            } catch (RuntimeException ignored) {
                // Logging must never stop a packet
            }
        }
        super.write(ctx, msg, promise);
    }

    private static void log(BedrockPacketWrapper packet, ByteBuf message) {
        String described = String.valueOf(packet.getPacket());
        if (described.length() > LOGGED_CHARS) {
            described = described.substring(0, LOGGED_CHARS) + "...";
        }
        int size = message.readableBytes();
        int shown = Math.min(LOGGED_BYTES, size);
        GeyserImpl.getInstance().getLogger().info("[NetherNet out] id=" + packet.getPacketId() + " size=" + size + " " + described
            + " hex=" + ByteBufUtil.hexDump(message, message.readerIndex(), shown) + (shown < size ? "..." : ""));
    }
}
