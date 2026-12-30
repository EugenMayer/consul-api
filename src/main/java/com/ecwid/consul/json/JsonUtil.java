/*********************************************************************
* Copyright (c) 2024 Jon Huang
*
* This program and the accompanying materials are made
* available under the terms of the Eclipse Public License 2.0
* which is available at https://www.eclipse.org/legal/epl-2.0/
*
* SPDX-License-Identifier: EPL-2.0
**********************************************************************/

package com.ecwid.consul.json;

import java.io.InputStream;
import java.util.Objects;

import org.checkerframework.checker.nullness.qual.NonNull;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectWriter;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Provides utilities for serializing a POJO (Plain old Java Object) to JSON.
 * 
 * @author Jon Huang (jon5477)
 *
 */
public final class JsonUtil {
	private static final String NODE_NOT_NULL_MSG = "node cannot be null";
	private static final String OBJ_NOT_NULL_MSG = "object cannot be null";
	private static final String CONTENT_NOT_NULL_MSG = "content cannot be null";
	private static final String SERIALIZE_ERROR = "Unable to serialize object to JSON";
	private static final String DESERIALIZE_ERROR = "Unable to deserialize JSON into object";
	private static final ObjectMapper OBJ_MAPPER = JsonMapper.builder()
			// do not fail if the property does not exist
			.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			// Consul may send null for a number or boolean, keep the field's default then
			.disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
			// serialize properties in declaration order
			.disable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
			// do not include null fields in the serialized output
			.changeDefaultPropertyInclusion(inclusion -> inclusion.withValueInclusion(Include.NON_NULL))
			.build();

	private JsonUtil() {
		// static utility class
	}

	/**
	 * Serializes the given POJO into JSON as a {@code byte[]}.
	 * 
	 * @param src The POJO to serialize.
	 * @return The serialized POJO as a JSON {@code byte[]}.
	 * @throws JsonException If an error occurs while serializing to JSON.
	 */
	public static byte[] toBytes(@NonNull Object src) {
		Objects.requireNonNull(src, OBJ_NOT_NULL_MSG);
		try {
			return OBJ_MAPPER.writeValueAsBytes(src);
		} catch (JacksonException e) {
			throw new JsonException(SERIALIZE_ERROR, e);
		}
	}

	/**
	 * Serializes the given {@link JsonNode} into JSON as a {@code byte[]}.
	 * 
	 * @param node The {@link JsonNode} to serialize.
	 * @return The serialized {@link JsonNode} as a JSON {@code byte[]}.
	 * @throws JsonException If an error occurs while serializing to JSON.
	 */
	public static byte[] toBytes(@NonNull JsonNode node) {
		Objects.requireNonNull(node, NODE_NOT_NULL_MSG);
		try {
			ObjectWriter writer = OBJ_MAPPER.writer();
			return writer.writeValueAsBytes(node);
		} catch (JacksonException e) {
			throw new JsonException(SERIALIZE_ERROR, e);
		}
	}

	/**
	 * Serializes the given POJO a JSON {@link String}.
	 * 
	 * @param src The POJO to serialize.
	 * @return The serialized POJO as a JSON {@link String}.
	 * @throws JsonException If an error occurs while serializing to JSON.
	 */
	public static String toJsonString(@NonNull Object src) {
		Objects.requireNonNull(src, OBJ_NOT_NULL_MSG);
		try {
			return OBJ_MAPPER.writeValueAsString(src);
		} catch (JacksonException e) {
			throw new JsonException(SERIALIZE_ERROR, e);
		}
	}

	/**
	 * Reads a {@link JsonNode} from the given {@link String}.
	 * 
	 * @param content The {@link String} to read.
	 * @return The parsed {@link JsonNode}.
	 * @throws JsonException If an error occurs while deserializing the JSON.
	 */
	public static JsonNode toJsonNode(@NonNull String content) {
		Objects.requireNonNull(content, CONTENT_NOT_NULL_MSG);
		try {
			return OBJ_MAPPER.readTree(content);
		} catch (JacksonException e) {
			throw new JsonException(DESERIALIZE_ERROR, e);
		}
	}

	/**
	 * Reads a {@link JsonNode} from the given {@code byte[]}.
	 * 
	 * @param content The {@code byte[]} to read.
	 * @return The parsed {@link JsonNode}.
	 * @throws JsonException If an error occurs while deserializing the JSON.
	 */
	public static JsonNode toJsonNode(byte[] content) {
		try {
			return OBJ_MAPPER.readTree(content);
		} catch (JacksonException e) {
			throw new JsonException(DESERIALIZE_ERROR, e);
		}
	}

	/**
	 * Reads a {@link JsonNode} from the given {@link InputStream}.
	 * 
	 * @param in The {@link InputStream} to read from.
	 * @return The parsed {@link JsonNode}.
	 * @throws JsonException If an error occurs while deserializing the JSON.
	 */
	@SuppressWarnings("resource")
	public static JsonNode toJsonNode(@NonNull InputStream in) {
		Objects.requireNonNull(in, "input stream cannot be null");
		try {
			return OBJ_MAPPER.readTree(in);
		} catch (JacksonException e) {
			throw new JsonException(DESERIALIZE_ERROR, e);
		}
	}

	/**
	 * Converts the given {@link JsonNode} into a POJO type using the provided
	 * {@link TypeReference}.
	 * 
	 * @param <T>  The POJO type.
	 * @param node The {@link JsonNode} to convert.
	 * @param type The {@link TypeReference} to use.
	 * @throws JsonException If an error occurs while deserializing the JSON.
	 */
	public static <T> T toPOJO(@NonNull JsonNode node, @NonNull TypeReference<T> type) {
		Objects.requireNonNull(node, NODE_NOT_NULL_MSG);
		try {
			return OBJ_MAPPER.treeToValue(node, type);
		} catch (JacksonException e) {
			throw new JsonException(DESERIALIZE_ERROR, e);
		}
	}

	/**
	 * Converts the given {@link JsonNode} into a POJO type using the provided
	 * {@link Class} type.
	 * 
	 * @param <T>  The POJO type.
	 * @param node The {@link JsonNode} to convert.
	 * @param type The {@link Class} type to use.
	 * @throws JsonException If an error occurs while deserializing the JSON.
	 */
	public static <T> T toPOJO(@NonNull JsonNode node, @NonNull Class<T> type) {
		Objects.requireNonNull(node, NODE_NOT_NULL_MSG);
		try {
			return OBJ_MAPPER.treeToValue(node, type);
		} catch (JacksonException e) {
			throw new JsonException(DESERIALIZE_ERROR, e);
		}
	}

	/**
	 * Converts the given JSON {@link String} into a POJO type using the provided
	 * {@link TypeReference}.
	 * 
	 * @param <T>     The POJO type.
	 * @param content The JSON {@link String} to parse.
	 * @param type    The {@link TypeReference} to use.
	 * @throws JsonException If an error occurs while deserializing the JSON.
	 */
	public static <T> T toPOJO(@NonNull String content, @NonNull TypeReference<T> type) {
		Objects.requireNonNull(content, CONTENT_NOT_NULL_MSG);
		try {
			return OBJ_MAPPER.readValue(content, type);
		} catch (JacksonException e) {
			throw new JsonException(DESERIALIZE_ERROR, e);
		}
	}

	/**
	 * Converts the given {@link JsonNode} into a POJO type using the provided
	 * {@link Class} type.
	 * 
	 * @param <T>     The POJO type.
	 * @param content The JSON {@link String} to parse.
	 * @param type    The {@link Class} type to use.
	 * @throws JsonException If an error occurs while deserializing the JSON.
	 */
	public static <T> T toPOJO(@NonNull String content, @NonNull Class<T> type) {
		Objects.requireNonNull(content, CONTENT_NOT_NULL_MSG);
		try {
			return OBJ_MAPPER.readValue(content, type);
		} catch (JacksonException e) {
			throw new JsonException(DESERIALIZE_ERROR, e);
		}
	}
}