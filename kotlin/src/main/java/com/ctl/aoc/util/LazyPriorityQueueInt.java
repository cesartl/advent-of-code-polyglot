package com.ctl.aoc.util;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.function.ToIntFunction;

/**
 * An integer min-priority queue that defers removal of outdated heap entries.
 *
 * <p>Use this queue for searches with a large frontier and frequent membership
 * checks or priority changes, such as Dijkstra or A*. The default
 * {@link JavaPriorityQueueInt} scans its heap for membership checks and
 * removals. This queue tracks the current entry for each element in a hash map,
 * so membership checks and logical deletions take expected constant time.
 * Insertion and priority changes push an entry in logarithmic time in the
 * number of heap entries.
 *
 * <p>The map adds overhead, and outdated entries occupy heap space until they
 * reach the front. A single minimum lookup or extraction may have to discard
 * several outdated entries first. For small queues or workloads with few
 * membership checks or priority changes, the default queue can be simpler
 * and use less memory.
 *
 * <p>Elements must keep stable equality and hash codes while queued. Inserting
 * an equal element replaces its current entry.
 *
 * @param <T> the element type
 */
public class LazyPriorityQueueInt<T> implements MinPriorityQueueInt<T> {

    private static class Entry<T> {
        final T element;
        final int priority;
        Integer tieBreakerValue;

        Entry(T element, int priority) {
            this.element = element;
            this.priority = priority;
        }

        int tieBreakerValue(ToIntFunction<? super T> tieBreaker) {
            if (tieBreakerValue == null) {
                tieBreakerValue = tieBreaker.applyAsInt(element);
            }
            return tieBreakerValue;
        }
    }

    private final Map<T, Entry<T>> currentEntries = new HashMap<>();
    private final PriorityQueue<Entry<T>> heap;

    /** Creates a queue ordered by priority alone. */
    public LazyPriorityQueueInt() {
        this(element -> 0);
    }

    /**
     * Creates a queue ordered by priority, then by ascending tie-break score.
     * The score is computed on the first tied comparison for each entry.
     *
     * @param tieBreaker a function whose score stays stable while an element is queued
     */
    public LazyPriorityQueueInt(ToIntFunction<? super T> tieBreaker) {
        heap = new PriorityQueue<>((left, right) -> {
            int byPriority = Integer.compare(left.priority, right.priority);
            if (byPriority != 0) {
                return byPriority;
            }
            return Integer.compare(left.tieBreakerValue(tieBreaker), right.tieBreakerValue(tieBreaker));
        });
    }

    @Override
    public T findMinimum() {
        return minimumEntry().element;
    }

    @Override
    public T extractMinimum() {
        Entry<T> entry = minimumEntry();
        heap.remove();
        currentEntries.remove(entry.element);
        return entry.element;
    }

    private Entry<T> minimumEntry() {
        while (true) {
            Entry<T> entry = heap.element();
            if (currentEntries.get(entry.element) == entry) {
                return entry;
            }
            heap.remove();
        }
    }

    @Override
    public void insert(T element, int priority) {
        Entry<T> entry = new Entry<>(element, priority);
        heap.add(entry);
        currentEntries.put(element, entry);
    }

    @Override
    public void decreasePriority(T element, int priority) {
        insert(element, priority);
    }

    @Override
    public void delete(T element) {
        currentEntries.remove(element);
    }

    @Override
    public boolean isEmpty() {
        return currentEntries.isEmpty();
    }

    @Override
    public boolean contains(T element) {
        return currentEntries.containsKey(element);
    }

    @Override
    public void merge(MinPriorityQueueInt<? extends T> queue) {
        throw new UnsupportedOperationException("Queue merging is not supported");
    }
}
