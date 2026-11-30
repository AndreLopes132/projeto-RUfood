package br.ufjf.rufood.persistence;

import com.google.gson.*;
import java.lang.reflect.Type;

public class PolimorfismoAdapter<T> implements JsonSerializer<T>, JsonDeserializer<T> {
    private static final String CAMPO_TIPO = "tipoClasse";

    @Override
    public JsonElement serialize(T src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject jsonObject = context.serialize(src, src.getClass()).getAsJsonObject();
        jsonObject.addProperty(CAMPO_TIPO, src.getClass().getName());
        return jsonObject;
    }

    @Override
    public T deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
            throws JsonParseException {
        JsonObject jsonObject = json.getAsJsonObject();
        JsonElement tipoElement = jsonObject.get(CAMPO_TIPO);

        if (tipoElement == null) {
            throw new JsonParseException("Campo '" + CAMPO_TIPO + "' ausente no JSON.");
        }

        try {
            Class<?> clazz = Class.forName(tipoElement.getAsString());
            return context.deserialize(jsonObject, clazz);
        } catch (ClassNotFoundException e) {
            throw new JsonParseException("Subclasse não encontrada: " + tipoElement.getAsString(), e);
        }
    }
}