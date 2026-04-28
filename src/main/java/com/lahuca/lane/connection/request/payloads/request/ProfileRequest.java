package com.lahuca.lane.connection.request.payloads.request;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.connection.request.payloads.response.BooleanResult;
import com.lahuca.lane.connection.request.payloads.response.ProfileResponse;
import com.lahuca.lane.connection.request.payloads.response.VoidResult;
import com.lahuca.lane.data.profile.ProfileType;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public interface ProfileRequest<T extends Payload.Response<?>> extends Payload.Request<T> {

    record GetProfileData(@NotNull UUID uuid) implements ProfileRequest<ProfileResponse> {

        public static final @NotNull Codec<ByteBuf, GetProfileData> CODEC = Codec.composite(
                Codecs.UUID, GetProfileData::uuid,
                GetProfileData::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.GET_PROFILE_DATA;
        }
    }

    record CreateNew(@NotNull ProfileType profileType) implements ProfileRequest<ProfileResponse> {

        public static final @NotNull Codec<ByteBuf, CreateNew> CODEC = Codec.composite(
                Codecs.enumeration(ProfileType.class), CreateNew::profileType,
                CreateNew::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.CREATE_PROFILE;
        }
    }

    record CreateSubProfile(@NotNull UUID current, @NotNull ProfileType profileType, @NotNull String name,
                            boolean active) implements ProfileRequest<ProfileResponse> {

        public static final @NotNull Codec<ByteBuf, CreateSubProfile> CODEC = Codec.composite(
                Codecs.UUID, CreateSubProfile::current,
                Codecs.enumeration(ProfileType.class), CreateSubProfile::profileType,
                Codecs.STRING, CreateSubProfile::name,
                Codecs.BOOL, CreateSubProfile::active,
                CreateSubProfile::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.CREATE_SUB_PROFILE;
        }
    }

    record AddSubProfile(@NotNull UUID current, @NotNull UUID subProfile,
                         @NotNull String name, boolean active) implements ProfileRequest<BooleanResult> {

        public static final @NotNull Codec<ByteBuf, AddSubProfile> CODEC = Codec.composite(
                Codecs.UUID, AddSubProfile::current,
                Codecs.UUID, AddSubProfile::subProfile,
                Codecs.STRING, AddSubProfile::name,
                Codecs.BOOL, AddSubProfile::active,
                AddSubProfile::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.ADD_SUB_PROFILE;
        }
    }

    record RemoveSubProfile(@NotNull UUID current, @NotNull UUID subProfile,
                            @Nullable String name) implements ProfileRequest<BooleanResult> {

        public static final @NotNull Codec<ByteBuf, RemoveSubProfile> CODEC = Codec.composite(
                Codecs.UUID, RemoveSubProfile::current,
                Codecs.UUID, RemoveSubProfile::subProfile,
                Codecs.NULL_STRING, RemoveSubProfile::name,
                RemoveSubProfile::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.REMOVE_SUB_PROFILE;
        }
    }

    record ResetDelete(@NotNull UUID current, boolean delete) implements ProfileRequest<VoidResult> {

        public static final @NotNull Codec<ByteBuf, ResetDelete> CODEC = Codec.composite(
                Codecs.UUID, ResetDelete::current,
                Codecs.BOOL, ResetDelete::delete,
                ResetDelete::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.RESET_DELETE_PROFILE;
        }
    }

    record Copy(@NotNull UUID current, @NotNull UUID from) implements ProfileRequest<VoidResult> {

        public static final @NotNull Codec<ByteBuf, Copy> CODEC = Codec.composite(
                Codecs.UUID, Copy::current,
                Codecs.UUID, Copy::from,
                Copy::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.COPY_PROFILE;
        }
    }

    record SetNetworkProfile(@NotNull UUID player, @NotNull UUID profile) implements ProfileRequest<VoidResult> {

        public static final @NotNull Codec<ByteBuf, SetNetworkProfile> CODEC = Codec.composite(
                Codecs.UUID, SetNetworkProfile::player,
                Codecs.UUID, SetNetworkProfile::profile,
                SetNetworkProfile::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.SET_PLAYER_NETWORK_PROFILE;
        }
    }

    record GetNetworkProfile(@NotNull UUID player) implements ProfileRequest<ProfileResponse> {

        public static final @NotNull Codec<ByteBuf, GetNetworkProfile> CODEC = Codec.composite(
                Codecs.UUID, GetNetworkProfile::player,
                GetNetworkProfile::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.GET_PLAYER_NETWORK_PROFILE;
        }

    }
}
