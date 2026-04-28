package com.lahuca.lane.connection.netty.server;

import com.lahuca.lane.connection.auth.AuthenticationService;
import com.lahuca.lane.connection.PacketFrame;
import com.lahuca.lane.connection.packet.connection.ConnectionHandshakePacket;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.Attribute;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author _dark_code_
 * @date 26.04.2026
 **/
public abstract class HandshakeHandler extends SimpleChannelInboundHandler<PacketFrame> {

    private final @NotNull AuthenticationService authService;

    public HandshakeHandler(@NotNull AuthenticationService authService) {
        super(false);
        this.authService = authService;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, PacketFrame msg) throws Exception {
        Attribute<String> clientIdAttribute = ctx.channel().attr(ServerConnection.CLIENT_ID);

        if (clientIdAttribute.get() == null && msg.packet() instanceof ConnectionHandshakePacket(
                @NotNull String id, long timestamp, @Nullable String challenge
        ) && id.equals(msg.from())) {

            // Replay attack prevention
            long timeDiff = Math.abs(System.currentTimeMillis() - timestamp);
            if (timeDiff > 5000) {
                ctx.close();
                return;
            }

            if(!authService.authenticate(id, timestamp, challenge)){
                ctx.close();
                return;
            }

            clientIdAttribute.set(id);
            if (!register(id)) {
                ctx.close();
                return;
            }
            ctx.pipeline().remove(this);
            return;
        }

        ctx.close();
    }

    public abstract boolean register(@NotNull String clientId);
}
