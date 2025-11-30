package com.thegoweb.archapi.shared.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JacksonUtil {

    private static final boolean FAIL_ON_UNKNOWN_PROPERTIES = true;
    private static final boolean FAIL_ON_EMPTY_BEANS = true;

    public static final ObjectMapper instance = _createObjectMapper();

    private static ObjectMapper _createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, FAIL_ON_UNKNOWN_PROPERTIES);
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, FAIL_ON_EMPTY_BEANS);
        mapper.registerModule(new JavaTimeModule()); // object mapper don't have default support for date
        return mapper;
    }

    public static String objectToJSONString(Object json) {

        if (json == null) return null; // fix for "null" being returned when json is null

        try {
            return instance.writeValueAsString(json);
        } catch (Exception ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    public static Object stringToJsonObject(String jsonStr) {
        if (StringUtil.isEmpty(jsonStr)) return null;

        try {
            return instance.readValue(jsonStr, Object.class);
        } catch (JsonProcessingException ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    public static <T> T stringToJsonObject(String jsonStr, Class<T> tClass) {
        if (StringUtil.isEmpty(jsonStr)) return null;

        try {
            return instance.readValue(jsonStr, tClass);
        } catch (JsonProcessingException ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    public static <T> T stringToJsonObject(String jsonStr, TypeReference<T> typeReference) {
        if (StringUtil.isEmpty(jsonStr)) return null;

        try {
            return instance.readValue(jsonStr, typeReference);
        } catch (JsonProcessingException ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    public static <T> List<T> stringToJsonArray(String jsonStr, Class<T> tClass) {

        if (StringUtil.isEmpty(jsonStr)) return Collections.emptyList();

        try {
            CollectionType typeReference = TypeFactory.defaultInstance().constructCollectionType(List.class, tClass);
            return instance.readValue(jsonStr, typeReference);
        } catch (JsonProcessingException ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    public static <T> T mapToClass(Object object, Class<T> returnType) {
        try {
            String objectJson = instance.writeValueAsString(object);
            return instance.readValue(objectJson, returnType);
        } catch (Exception ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    // extract String data in a JSON object
    public static String getText(JsonNode node, String key) {

        if (StringUtil.isEmpty(key) || node == null || node.get(key) == null) {
            return null;
        }

        return node.get(key).asText(null);
    }

    // extract Integer data in a JSON object
    public static int getInt(JsonNode node, String key) {

        if (StringUtil.isEmpty(key) || node == null || node.get(key) == null) {
            return 0;
        }

        return node.get(key).asInt(0);
    }

    // extract Boolean data in a JSON object
    public static boolean getBoolean(JsonNode node, String key) {

        if (StringUtil.isEmpty(key) || node == null || node.get(key) == null) {
            return false;
        }

        return node.get(key).asBoolean(false);
    }

    // extract Double data in a JSON object
    public static double getDouble(JsonNode node, String key) {

        if (StringUtil.isEmpty(key) || node == null || node.get(key) == null) {
            return 0;
        }

        return node.get(key).asDouble(0);
    }

    // extract JSONArray data in a JSON object
    public static List<JsonNode> getArray(JsonNode node, String key) {

        List<JsonNode> jsonNodeList = new ArrayList<>();

        if (StringUtil.isEmpty(key) || node == null || node.get(key) == null || !node.get(key).isArray()) {
            return jsonNodeList;
        }

        for (JsonNode jsonNode : node.get(key)) {
            jsonNodeList.add(jsonNode);
        }

        return jsonNodeList;
    }

    public static <T> String serializeListToJson(List<T> lists) {
        try {
            return instance.writeValueAsString(lists);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize", e);
        }
    }

    public static <T> List<T> deserializeListFromJson(String json) {
        try {
            return instance.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize", e);
        }
    }
}
