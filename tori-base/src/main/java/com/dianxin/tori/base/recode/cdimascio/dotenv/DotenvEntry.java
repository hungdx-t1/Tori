package com.dianxin.tori.base.recode.cdimascio.dotenv;

import org.jspecify.annotations.NonNull;

/**
 * A key value pair representing an environment variable and its value
 */
@SuppressWarnings("unused")
public record DotenvEntry(String key, String value) {

    /**
     * Creates a new dotenv entry using the provided key and value
     *
     * @param key   the dotenv entry name
     * @param value the dotenv entry value
     */
    public DotenvEntry { }

    /**
     * @return the key for the {@link DotenvEntry}
     */
    @Override
    public String key() {
        return key;
    }

    /**
     * @return the value for the {@link DotenvEntry}
     */
    @Override
    public String value() {
        return value;
    }

    @Override
    public @NonNull String toString() {
        return key + "=" + value;
    }
}
