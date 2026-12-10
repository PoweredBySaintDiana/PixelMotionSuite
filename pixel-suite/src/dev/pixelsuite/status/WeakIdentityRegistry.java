package dev.pixelsuite.status;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;

/** Associations must survive mutable content hashes without retaining either side. */
final class WeakIdentityRegistry<K,V> {
    private final ArrayList<Entry<K,V>> entries = new ArrayList<>();

    synchronized V get(K key) {
        V found = null;
        for (Iterator<Entry<K,V>> it = entries.iterator(); it.hasNext();) {
            Entry<K,V> entry = it.next();
            K owner = entry.key.get();
            V value = entry.value.get();
            if (owner == null || value == null) it.remove();
            else if (owner == key) found = value;
        }
        return found;
    }

    synchronized void put(K key, V value) {
        if (key == null || value == null) throw new NullPointerException();
        for (Iterator<Entry<K,V>> it = entries.iterator(); it.hasNext();) {
            Entry<K,V> entry = it.next();
            K owner = entry.key.get();
            if (owner == null || owner == key || entry.value.get() == null) it.remove();
        }
        entries.add(new Entry<>(key, value));
    }

    private static final class Entry<K,V> {
        final WeakReference<K> key;
        final WeakReference<V> value;
        Entry(K key, V value) {
            this.key = new WeakReference<>(key);
            this.value = new WeakReference<>(value);
        }
    }
}
