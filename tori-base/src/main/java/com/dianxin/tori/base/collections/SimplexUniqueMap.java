package com.dianxin.tori.base.collections;

import com.dianxin.tori.base.annotations.ReleasedSince;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

/**
 * A bidirectional {@link UniqueMap} where both keys and values share the same type {@code K}.
 * Ideal for mappings such as {@code String <-> String} or {@code Long <-> Long}.
 *
 * @param <K> the shared type of keys and values
 */
@NullMarked
@ReleasedSince("26.11.0")
@SuppressWarnings("unused")
public class SimplexUniqueMap<K> implements UniqueMap<K, K> {

    private final BiUniqueMap<K, K> delegate;

    public SimplexUniqueMap() {
        this.delegate = new BiUniqueMap<>();
    }

    public SimplexUniqueMap(@Nullable Map<? extends K, ? extends K> map) {
        this.delegate = new BiUniqueMap<>();
        if (map != null) {
            for (Map.Entry<? extends K, ? extends K> entry : map.entrySet()) {
                putUnique(entry.getKey(), entry.getValue());
            }
        }
    }

    public SimplexUniqueMap(Entry<K, K> entry) {
        this.delegate = new BiUniqueMap<>(entry);
    }

    @Override
    public void putUnique(K key, K value) {
        delegate.putUnique(key, value);
    }

    @Override
    public @Nullable K get(K key) {
        return delegate.get(key);
    }

    @Override
    public @Nullable K getKeyByValue(K value) {
        return delegate.getKeyByValue(value);
    }

    @Override
    public boolean containsKey(K key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(K value) {
        return delegate.containsValue(value);
    }

    @Override
    public void removeByKey(K key) {
        delegate.removeByKey(key);
    }

    @Override
    public void removeByValue(K value) {
        delegate.removeByValue(value);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public @Unmodifiable Map<K, K> getAll() {
        return delegate.getAll();
    }

    @Override
    public Iterator<Entry<K, K>> iterator() {
        return delegate.iterator();
    }

    /**
     * Tra cứu hai chiều trên cùng một tập giá trị cùng kiểu:
     * tìm phần tử tương ứng dù đầu vào là key hay value.
     */
    public @Nullable K findPeer(K item) {
        Objects.requireNonNull(item, "Item must not be null");
        K forward = delegate.get(item);
        return forward != null ? forward : delegate.getKeyByValue(item);
    }
}