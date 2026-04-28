package com.lahuca.lane.connection.request.payloads.request;

import com.lahuca.lane.connection.codec.Codec;
import com.lahuca.lane.connection.codec.Codecs;
import com.lahuca.lane.connection.request.Payload;
import com.lahuca.lane.connection.request.PayloadType;
import com.lahuca.lane.connection.request.PayloadTypes;
import com.lahuca.lane.connection.request.payloads.response.DataObjectIdsResult;
import com.lahuca.lane.connection.request.payloads.response.DataObjectResult;
import com.lahuca.lane.connection.request.payloads.response.DataObjectsResult;
import com.lahuca.lane.connection.request.payloads.response.VoidResult;
import com.lahuca.lane.data.DataObject;
import com.lahuca.lane.data.DataObjectId;
import com.lahuca.lane.data.PermissionKey;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * @author _dark_code_
 * @date 25.04.2026
 **/
public interface DataObjectRequest<T extends Payload.Response<?>> extends Payload.Request<T> {
    /**
     * A payload to tell the controller to copy a data object from one place to another.
     * This completely copies the data object, but replaces the ID.
     *
     * @param permissionKey the permission key to use while reading and writing
     * @param sourceId      the source data object ID
     * @param targetId      the target data object ID
     * @return a {@link CompletableFuture} with the void type to signify success: it has been copied
     */
    record Copy(@NotNull PermissionKey permissionKey, @NotNull DataObjectId sourceId,
                @NotNull DataObjectId targetId) implements DataObjectRequest<VoidResult> {

        public static final @NotNull Codec<ByteBuf, Copy> CODEC = Codec.composite(
                PermissionKey.CODEC, Copy::permissionKey,
                DataObjectId.CODEC, Copy::sourceId,
                DataObjectId.CODEC, Copy::targetId,
                Copy::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.DATA_OBJECT_COPY;
        }
    }

    /**
     * A packet that tells the controller to read a data object.
     *
     * @param id            the id of the requested data object
     * @param permissionKey the individual permission key
     */
    record Read(@NotNull DataObjectId id,
                @NotNull PermissionKey permissionKey) implements DataObjectRequest<DataObjectResult> {

        public static final @NotNull Codec<ByteBuf, Read> CODEC = Codec.composite(
                DataObjectId.CODEC, Read::id,
                PermissionKey.CODEC, Read::permissionKey,
                Read::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.DATA_OBJECT_READ;
        }
    }

    /**
     * A packet that tells the controller to write a data object.
     *
     * @param object        the data object to write
     * @param permissionKey the permission key
     */
    record Write(@NotNull DataObject object,
                 @NotNull PermissionKey permissionKey) implements DataObjectRequest<VoidResult> {

        public static final @NotNull Codec<ByteBuf, Write> CODEC = Codec.composite(
                DataObject.CODEC, Write::object,
                PermissionKey.CODEC, Write::permissionKey,
                Write::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.DATA_OBJECT_WRITE;
        }
    }

    /**
     * A packet that tells the controller to remove a data object.
     *
     * @param id            the id of the data object to be removed
     * @param permissionKey the permission key
     */
    record Remove(@NotNull DataObjectId id,
                  @NotNull PermissionKey permissionKey) implements DataObjectRequest<VoidResult> {

        public static final @NotNull Codec<ByteBuf, Remove> CODEC = Codec.composite(
                DataObjectId.CODEC, Remove::id,
                PermissionKey.CODEC, Remove::permissionKey,
                Remove::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.DATA_OBJECT_REMOVE;
        }
    }

    /**
     * A packet to tell the controller to retrieve a list of data object IDs whose key has the same prefix from the provided ID (case sensitive).
     * Example for the input with id = "myPrefix" with relationalId = ("players", "Laurenshup"), it will return:
     *  <ul>
     *      <li>players.Laurenshup.myPrefix.value1</li>
     *      <li>players.Laurenshup.myPrefix.value2.subKey</li>
     *     <li>players.Laurenshup.myPrefixSuffix</li>
     * </ul>
     *
     * @param prefix the prefix ID. This cannot be null, its values can be null.
     */
    record ListIds(@NotNull DataObjectId prefix) implements DataObjectRequest<DataObjectIdsResult> {

        public static final @NotNull Codec<ByteBuf, ListIds> CODEC = Codec.composite(
                DataObjectId.CODEC, ListIds::prefix,
                ListIds::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.DATA_OBJECT_LIST_IDS;
        }
    }

    /**
     * Retrieves a list of DataObjects from the given table that match the version.
     *
     * @param prefix        the prefix ID. This cannot be null, its values can be null.
     * @param permissionKey the permission key
     * @param version       the version to match, null if no version is required
     */
    record ListAll(@NotNull DataObjectId prefix, @NotNull PermissionKey permissionKey,
                   @Nullable Integer version) implements DataObjectRequest<DataObjectsResult> {

        public static final @NotNull Codec<ByteBuf, ListAll> CODEC = Codec.composite(
                DataObjectId.CODEC, ListAll::prefix,
                PermissionKey.CODEC, ListAll::permissionKey,
                Codecs.NULL_INT, ListAll::version,
                ListAll::new
        );

        @Override
        public @NotNull PayloadType<? extends Payload> type() {
            return PayloadTypes.Request.DATA_OBJECT_LIST_ALL;
        }
    }
}
