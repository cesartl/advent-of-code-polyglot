package com.ctl.aoc.util;

import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.function.Function;

public class JavaPriorityQueueIntTieBreaker<T> implements MinPriorityQueueInt<T> {

    public JavaPriorityQueueIntTieBreaker(Function<T, Integer> heuristic) {
        this.heuristic = heuristic;
    }

    private static class Node<T> implements Comparable<Node<T>> {
        final T element;
        final int priority;

        public Node(T element, int priority) {
            this.element = element;
            this.priority = priority;
        }

        @Override
        public int compareTo(@NotNull Node<T> o) {
            return (int) (priority - o.priority);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Node<?> node = (Node<?>) o;
            return Objects.equals(element, node.element);
        }

        @Override
        public int hashCode() {
            return Objects.hash(element);
        }
    }

    private final PriorityQueue<Node<T>> queue = new PriorityQueue<>(new Comparator<Node<T>>() {
        @Override
        public int compare(Node<T> o1, Node<T> o2) {
            int byPriority = Integer.compare(o1.priority, o2.priority);
            if (byPriority != 0) {
                return byPriority;
            }
            return Integer.compare(heuristic.apply(o1.element), heuristic.apply(o2.element));
        }
    });

    private final Function<T, Integer> heuristic;

    private Node<T> findNode(T element) {
        return queue.stream().filter(e -> e.element == element).findFirst().orElse(null);
    }

    @Override
    public T findMinimum() {
        return queue.peek().element;
    }

    @Override
    public T extractMinimum() {
        return queue.poll().element;
    }

    @Override
    public void merge(MinPriorityQueueInt<? extends T> queue) {
        throw new IllegalStateException("Not implemented");
    }

    @Override
    public void insert(T element, int priority) {
        queue.add(new Node<>(element, priority));
    }

    @Override
    public void decreasePriority(T element, int priority) {
        delete(element);
        this.insert(element, priority);
    }

    @Override
    public void delete(T element) {
        queue.removeIf(n -> Objects.equals(n.element, element));
    }

    @Override
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    @Override
    public boolean contains(T element) {
        return queue.contains(new Node<>(element, 0));
    }
}

