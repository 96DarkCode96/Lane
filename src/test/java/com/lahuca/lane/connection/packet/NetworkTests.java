package com.lahuca.lane.connection.packet;

import com.lahuca.lane.connection.Connection;
import com.lahuca.lane.connection.Packet;
import com.lahuca.lane.connection.PacketFrame;
import com.lahuca.lane.connection.auth.AuthenticationService;
import com.lahuca.lane.connection.auth.SecretAuthService;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.netty.FrameCodec;
import com.lahuca.lane.connection.netty.PacketListener;
import com.lahuca.lane.connection.netty.client.FrameDiscarder;
import com.lahuca.lane.connection.netty.client.HandshakeIssuer;
import com.lahuca.lane.connection.netty.client.KeepAliveHandler;
import com.lahuca.lane.connection.netty.client.LaneClient;
import com.lahuca.lane.connection.netty.server.FrameForwarder;
import com.lahuca.lane.connection.netty.server.HandshakeHandler;
import com.lahuca.lane.connection.netty.server.LaneServer;
import com.lahuca.lane.connection.netty.server.ServerConnection;
import com.lahuca.lane.connection.packet.connection.ConnectionHandshakePacket;
import com.lahuca.lane.connection.packet.connection.KeepAliveRequestPacket;
import com.lahuca.lane.connection.packet.connection.KeepAliveResponsePacket;
import com.lahuca.lane.connection.request.RequestHelper;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.timeout.IdleStateEvent;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * @author _dark_code_
 * @date 27.04.2026
 **/
class NetworkTests {
    @Test
    void frameCodec() {
        EmbeddedChannel channel = new EmbeddedChannel(new FrameCodec());
        PacketFrame original = new PacketFrame(new KeepAliveResponsePacket(123456789), null, "Lobby-1");
        assertTrue(channel.writeOutbound(original));
        ByteBuf encoded = channel.readOutbound();
        assertNotNull(encoded);
        assertTrue(channel.writeInbound(encoded));
        PacketFrame decoded = channel.readInbound();
        assertNotNull(decoded);
        assertEquals(original.from(), decoded.from());
        assertEquals(original.to(), decoded.to());
        assertEquals(original.sentAt(), decoded.sentAt());
        assertEquals(original.packet(), decoded.packet());
    }

    @Test
    void frameDiscarder_pass() {
        String clientId = "Lobby-1";
        EmbeddedChannel channel = new EmbeddedChannel(new FrameDiscarder(clientId));

        ByteBuf buf = Unpooled.buffer();
        Codecs.NULL_STRING.encode(buf, clientId);
        buf.writeBytes(new byte[]{1, 2, 3});

        assertTrue(channel.writeInbound(buf));

        ByteBuf forwarded = channel.readInbound();
        assertNotNull(forwarded);

        String to = Codecs.NULL_STRING.decode(forwarded);
        assertEquals(clientId, to);

        forwarded.release();
    }

    @Test
    void frameDiscarder_discard() {
        String clientId = "Lobby-1";
        EmbeddedChannel channel = new EmbeddedChannel(new FrameDiscarder(clientId));
        ByteBuf buf = Unpooled.buffer();
        Codecs.NULL_STRING.encode(buf, "Lobby-2");
        assertFalse(channel.writeInbound(buf));
        assertNull(channel.readInbound());
        assertEquals(0, buf.refCnt());
    }

    @Test
    void handshakeIssuer() {
        LaneClient laneClient = new LaneClient("Test-1", "localhost", 0, false, null) {
            @Override
            public void onClose(boolean finalClose) {
                // ignored
            }
        };
        AtomicBoolean onConnect = new AtomicBoolean(false);
        laneClient.setListener(new PacketListener() {
            @Override
            public void onConnect() {
                // ignored
                onConnect.set(true);
            }

            @Override
            public void handleGenericPacket(@NotNull Packet packet, @Nullable String from) {
                // ignored
            }

            @Override
            public void handleRequest(@NotNull RequestHelper helper) {
                // ignored
            }

            @Override
            public @NotNull Connection getConnection() {
                return null; // ignored
            }
        });
        HandshakeIssuer handler = new HandshakeIssuer(laneClient, null);
        EmbeddedChannel channel = new EmbeddedChannel(handler);
        channel.pipeline().fireChannelActive();

        Object outbound = channel.readOutbound();
        assertNotNull(outbound);
        assertInstanceOf(PacketFrame.class, outbound);

        PacketFrame frame = (PacketFrame) outbound;
        assertEquals("Test-1", frame.from());
        assertNull(frame.to());
        assertInstanceOf(ConnectionHandshakePacket.class, frame.packet());
        ConnectionHandshakePacket packet = (ConnectionHandshakePacket) frame.packet();
        assertEquals("Test-1", packet.clientId());
        assertNull(packet.challenge());

        assertNull(channel.pipeline().get(HandshakeIssuer.class));
        assertTrue(onConnect.get());
    }

    @Test
    void clientKeepAlive_valid() {
        EmbeddedChannel channel = new EmbeddedChannel(new KeepAliveHandler("Lobby-1"));
        PacketFrame original = new PacketFrame(new KeepAliveRequestPacket(123456789), null, "Lobby-1");
        channel.writeInbound(original);
        Object outbound = channel.readOutbound();
        assertNotNull(outbound);
        assertInstanceOf(PacketFrame.class, outbound);
        PacketFrame frame = (PacketFrame) outbound;
        assertEquals("Lobby-1", frame.from());
        assertNull(frame.to());
        assertInstanceOf(KeepAliveResponsePacket.class, frame.packet());
        KeepAliveResponsePacket packet = (KeepAliveResponsePacket) frame.packet();
        assertEquals(123456789, packet.challenge());
    }

    @Test
    void clientKeepAlive_invalid() {
        EmbeddedChannel channel = new EmbeddedChannel(new KeepAliveHandler("Lobby-1"));
        PacketFrame original = new PacketFrame(new KeepAliveResponsePacket(123456789), null, "Lobby-1");
        channel.writeInbound(original);
        assertFalse(channel.isActive());
        Object outbound = channel.readOutbound();
        assertNull(outbound);
    }

    @Test
    void clientKeepAlive_idle() {
        EmbeddedChannel channel = new EmbeddedChannel(new KeepAliveHandler("Lobby-1"));
        channel.pipeline().fireUserEventTriggered(IdleStateEvent.ALL_IDLE_STATE_EVENT);

        Object request = channel.readOutbound();
        assertNotNull(request);
        assertInstanceOf(PacketFrame.class, request);
        PacketFrame frame = (PacketFrame) request;
        assertEquals("Lobby-1", frame.from());
        assertNull(frame.to());
        assertInstanceOf(KeepAliveRequestPacket.class, frame.packet());
        KeepAliveRequestPacket packet = (KeepAliveRequestPacket) frame.packet();
        int challenge = packet.challenge();
        PacketFrame original = new PacketFrame(new KeepAliveResponsePacket(challenge), null, "Lobby-1");
        channel.writeInbound(original);
    }

    @Test
    void serverKeepAlive() {
        EmbeddedChannel channel = new EmbeddedChannel(new com.lahuca.lane.connection.netty.server.KeepAliveHandler());
        PacketFrame original = new PacketFrame(new KeepAliveRequestPacket(123456789), "Lobby-2", null);
        channel.writeInbound(original);
        Object outbound = channel.readOutbound();
        assertNotNull(outbound);
        assertInstanceOf(PacketFrame.class, outbound);
        PacketFrame frame = (PacketFrame) outbound;
        assertNull(frame.from());
        assertEquals("Lobby-2", frame.to());
        assertInstanceOf(KeepAliveResponsePacket.class, frame.packet());
        KeepAliveResponsePacket packet = (KeepAliveResponsePacket) frame.packet();
        assertEquals(123456789, packet.challenge());
    }

    @Test
    void serverKeepAlive_invalid() {
        EmbeddedChannel channel = new EmbeddedChannel(new com.lahuca.lane.connection.netty.server.KeepAliveHandler());
        PacketFrame original = new PacketFrame(new KeepAliveResponsePacket(123456789), null, "Lobby-1");
        channel.writeInbound(original);
        assertFalse(channel.isActive());
        Object outbound = channel.readOutbound();
        assertNull(outbound);
    }

    @Test
    void serverKeepAlive_idleNoClient() {
        EmbeddedChannel channel = new EmbeddedChannel(new com.lahuca.lane.connection.netty.server.KeepAliveHandler());
        channel.pipeline().fireUserEventTriggered(IdleStateEvent.ALL_IDLE_STATE_EVENT);
        Object request = channel.readOutbound();
        assertNull(request);
        assertFalse(channel.isActive());
    }

    @Test
    void serverKeepAlive_idle() {
        EmbeddedChannel channel = new EmbeddedChannel(new com.lahuca.lane.connection.netty.server.KeepAliveHandler());
        channel.attr(ServerConnection.CLIENT_ID).set("Lobby-1");
        channel.pipeline().fireUserEventTriggered(IdleStateEvent.ALL_IDLE_STATE_EVENT);

        Object request = channel.readOutbound();
        assertNotNull(request);
        assertInstanceOf(PacketFrame.class, request);
        PacketFrame frame = (PacketFrame) request;
        assertNull(frame.from());
        assertEquals("Lobby-1", frame.to());
        assertInstanceOf(KeepAliveRequestPacket.class, frame.packet());
        KeepAliveRequestPacket packet = (KeepAliveRequestPacket) frame.packet();
        int challenge = packet.challenge();
        PacketFrame original = new PacketFrame(new KeepAliveResponsePacket(challenge), "Lobby-1", null);
        channel.writeInbound(original);
    }

    @Test
    void frameForwarder_pass() {
        LaneServer server = mock(LaneServer.class);
        EmbeddedChannel channel = new EmbeddedChannel(new FrameForwarder(server));

        ByteBuf buf = Unpooled.buffer();
        Codecs.NULL_STRING.encode(buf, null);
        buf.writeByte(1); // payload

        assertTrue(channel.writeInbound(buf));

        ByteBuf forwarded = channel.readInbound();
        assertNotNull(forwarded);

        // Ensure server was NOT called
        verify(server, never()).sendRawPacket(any(), any());

        forwarded.release();
    }

    @Test
    void frameForwarder_forward() {
        LaneServer server = mock(LaneServer.class);
        when(server.sendRawPacket(eq("target"), any())).thenReturn(false);

        EmbeddedChannel channel = new EmbeddedChannel(new FrameForwarder(server));

        ByteBuf buf = Unpooled.buffer();
        Codecs.NULL_STRING.encode(buf, "target");

        channel.writeInbound(buf);

        assertNull(channel.readInbound());

        verify(server).sendRawPacket(eq("target"), any());

        assertEquals(0, buf.refCnt());
    }

    @Test
    void testServerHandshakeHandler_1() {
        EmbeddedChannel channel = new EmbeddedChannel(new HandshakeHandler(AuthenticationService.NO_AUTH) {
            @Override
            public boolean register(@NotNull String clientId) {
                return true;
            }
        });

        channel.attr(ServerConnection.CLIENT_ID).set("Lobby-1");
        channel.writeInbound(new PacketFrame(new KeepAliveRequestPacket(123456789), "Lobby-2", null));
        assertFalse(channel.isActive());
    }

    @Test
    void testServerHandshakeHandler_2() {
        EmbeddedChannel channel = new EmbeddedChannel(new HandshakeHandler(AuthenticationService.NO_AUTH) {
            @Override
            public boolean register(@NotNull String clientId) {
                return true;
            }
        });

        channel.writeInbound(new PacketFrame(new ConnectionHandshakePacket("Lobby-2", System.currentTimeMillis(), null), "Lobby-1", null));
        assertFalse(channel.isActive());
    }

    @Test
    void testServerHandshakeHandler_3() {
        EmbeddedChannel channel = new EmbeddedChannel(new HandshakeHandler(AuthenticationService.NO_AUTH) {
            @Override
            public boolean register(@NotNull String clientId) {
                return true;
            }
        });

        channel.writeInbound(new PacketFrame(new ConnectionHandshakePacket("Lobby-2", System.currentTimeMillis(), null), "Lobby-2", null));
        assertTrue(channel.isActive());
    }

    @Test
    void testServerHandshakeHandler_4() {
        EmbeddedChannel channel = new EmbeddedChannel(new HandshakeHandler(AuthenticationService.NO_AUTH) {
            @Override
            public boolean register(@NotNull String clientId) {
                return false;
            }
        });

        channel.writeInbound(new PacketFrame(new ConnectionHandshakePacket("Lobby-2", System.currentTimeMillis(), null), "Lobby-2", null));
        assertFalse(channel.isActive());
    }

    @Test
    void testServerHandshakeHandler_5() {
        EmbeddedChannel channel = new EmbeddedChannel(new HandshakeHandler(AuthenticationService.NO_AUTH) {
            @Override
            public boolean register(@NotNull String clientId) {
                return false;
            }
        });

        channel.writeInbound(new PacketFrame(new SendMessagePacket(UUID.randomUUID(), Component.empty()), "Lobby-2", null));
        assertFalse(channel.isActive());
    }

    @Test
    void testServerHandshakeHandler_6() {
        EmbeddedChannel channel = new EmbeddedChannel(new HandshakeHandler(AuthenticationService.NO_AUTH) {
            @Override
            public boolean register(@NotNull String clientId) {
                return true;
            }
        });

        channel.writeInbound(new PacketFrame(new ConnectionHandshakePacket("Lobby-2", 0, null), "Lobby-2", null));
        assertFalse(channel.isActive());
    }

    @Test
    void testServerHandshakeHandler_7() {
        EmbeddedChannel channel = new EmbeddedChannel(new HandshakeHandler(new SecretAuthService(Map.of())) {
            @Override
            public boolean register(@NotNull String clientId) {
                return true;
            }
        });

        assertDoesNotThrow(() -> channel.writeInbound(new PacketFrame(ConnectionHandshakePacket.of("Lobby-2", null), "Lobby-2", null)));
        assertFalse(channel.isActive());
    }

    @Test
    void testServerHandshakeHandler_8() {
        EmbeddedChannel channel = new EmbeddedChannel(new HandshakeHandler(new SecretAuthService(Map.of(
                "Lobby-2", "mySecret"
        ))) {
            @Override
            public boolean register(@NotNull String clientId) {
                return true;
            }
        });

        assertDoesNotThrow(() -> channel.writeInbound(new PacketFrame(ConnectionHandshakePacket.of("Lobby-2", "mySecret"), "Lobby-2", null)));
        assertTrue(channel.isActive());
    }

    @Test
    void testServerHandshakeHandler_9() {
        EmbeddedChannel channel = new EmbeddedChannel(new HandshakeHandler(new SecretAuthService(Map.of(
                "Lobby-2", "mySecret"
        ))) {
            @Override
            public boolean register(@NotNull String clientId) {
                return true;
            }
        });

        assertDoesNotThrow(() -> channel.writeInbound(new PacketFrame(ConnectionHandshakePacket.of("Lobby-2", "otherSecret"), "Lobby-2", null)));
        assertFalse(channel.isActive());
    }

    @Test
    void testServerHandshakeHandler_10() {
        EmbeddedChannel channel = new EmbeddedChannel(new HandshakeHandler(new SecretAuthService(Map.of(
                "Lobby-2", "mySecret"
        ))) {
            @Override
            public boolean register(@NotNull String clientId) {
                return true;
            }
        });

        assertDoesNotThrow(() -> channel.writeInbound(new PacketFrame(ConnectionHandshakePacket.of("Lobby-1", "mySecret"), "Lobby-1", null)));
        assertFalse(channel.isActive());
    }
}
